package com.example.editor

import android.graphics.Bitmap
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.ByteOrder
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.min

data class NormalizedVisionPoint(
    val x: Float,
    val y: Float
) {
    fun sanitized(): NormalizedVisionPoint = copy(
        x = x.finiteOr(0.5f).coerceIn(0f, 1f),
        y = y.finiteOr(0.5f).coerceIn(0f, 1f)
    )
}

data class NormalizedVisionRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    val area: Float get() = width * height

    fun sanitized(): NormalizedVisionRect {
        val firstX = left.finiteOr(0f).coerceIn(0f, 1f)
        val secondX = right.finiteOr(1f).coerceIn(0f, 1f)
        val firstY = top.finiteOr(0f).coerceIn(0f, 1f)
        val secondY = bottom.finiteOr(1f).coerceIn(0f, 1f)
        return NormalizedVisionRect(
            left = min(firstX, secondX),
            top = min(firstY, secondY),
            right = max(firstX, secondX),
            bottom = max(firstY, secondY)
        )
    }
}

data class LocalFaceDetection(
    val bounds: NormalizedVisionRect,
    val leftEye: NormalizedVisionPoint? = null,
    val rightEye: NormalizedVisionPoint? = null,
    val mouth: NormalizedVisionPoint? = null,
    val nose: NormalizedVisionPoint? = null,
    val confidence: Float = 1f
) {
    fun sanitized(): LocalFaceDetection = copy(
        bounds = bounds.sanitized(),
        leftEye = leftEye?.sanitized(),
        rightEye = rightEye?.sanitized(),
        mouth = mouth?.sanitized(),
        nose = nose?.sanitized(),
        confidence = confidence.finiteOr(0f).coerceIn(0f, 1f)
    )

    fun toPortraitFrame(): PortraitFrame {
        val safe = sanitized().bounds
        val centerX = (safe.left + safe.right) / 2f
        val centerY = (safe.top + safe.bottom) / 2f - safe.height * 0.015f
        return PortraitFrame(
            centerX = centerX,
            centerY = centerY,
            width = (safe.width * 1.12f).coerceAtLeast(PortraitFrame.MIN_WIDTH),
            height = (safe.height * 1.18f).coerceAtLeast(PortraitFrame.MIN_HEIGHT)
        ).sanitized()
    }
}

fun selectPrimaryFace(faces: List<LocalFaceDetection>): LocalFaceDetection? =
    faces.asSequence()
        .map(LocalFaceDetection::sanitized)
        .filter { it.bounds.area > 0.0025f }
        .maxByOrNull { it.bounds.area * (0.5f + it.confidence * 0.5f) }

class PersonSegmentationMask(
    val width: Int,
    val height: Int,
    confidences: FloatArray
) {
    private val values: FloatArray

    init {
        require(width in 1..MAX_MASK_EDGE && height in 1..MAX_MASK_EDGE) {
            "Person mask dimensions are outside the safe processing limit"
        }
        require(confidences.size == width * height) { "Person mask storage does not match dimensions" }
        require(confidences.all(Float::isFinite)) { "Person mask contains a non-finite confidence" }
        values = FloatArray(confidences.size) { index -> confidences[index].coerceIn(0f, 1f) }
    }

    fun confidenceAt(x: Int, y: Int): Float =
        if (x !in 0 until width || y !in 0 until height) 0f else values[y * width + x]

    fun coverage(threshold: Float = DEFAULT_PERSON_THRESHOLD): Float {
        val safeThreshold = threshold.coerceIn(0f, 1f)
        return values.count { it >= safeThreshold } / values.size.toFloat()
    }

    companion object {
        const val MAX_MASK_EDGE = 512
        const val DEFAULT_PERSON_THRESHOLD = 0.5f
        const val MIN_PERSON_COVERAGE = 0.005f
    }
}

interface LocalVisionProcessor {
    suspend fun detectFaces(bitmap: Bitmap): List<LocalFaceDetection>
    suspend fun segmentPerson(bitmap: Bitmap): PersonSegmentationMask
}

object MlKitLocalVisionProcessor : LocalVisionProcessor {
    override suspend fun detectFaces(bitmap: Bitmap): List<LocalFaceDetection> {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setMinFaceSize(0.08f)
            .build()
        val detector = FaceDetection.getClient(options)
        return try {
            detector.process(InputImage.fromBitmap(bitmap, 0)).awaitResult().map { face ->
                face.toLocalDetection(bitmap.width, bitmap.height)
            }
        } finally {
            detector.close()
        }
    }

    override suspend fun segmentPerson(bitmap: Bitmap): PersonSegmentationMask {
        val options = SelfieSegmenterOptions.Builder()
            .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
            .enableRawSizeMask()
            .build()
        val segmenter = Segmentation.getClient(options)
        return try {
            val result = segmenter.process(InputImage.fromBitmap(bitmap, 0)).awaitResult()
            val size = result.width * result.height
            require(size in 1..PersonSegmentationMask.MAX_MASK_EDGE * PersonSegmentationMask.MAX_MASK_EDGE) {
                "Bundled segmenter returned an invalid mask"
            }
            val buffer = result.buffer.duplicate().order(ByteOrder.nativeOrder()).apply { rewind() }
            require(buffer.remaining() >= size * Float.SIZE_BYTES) {
                "Bundled segmenter returned incomplete mask storage"
            }
            PersonSegmentationMask(
                width = result.width,
                height = result.height,
                confidences = FloatArray(size) { buffer.float }
            )
        } finally {
            segmenter.close()
        }
    }
}

private fun Face.toLocalDetection(imageWidth: Int, imageHeight: Int): LocalFaceDetection {
    fun point(type: Int): NormalizedVisionPoint? = getLandmark(type)?.position?.let {
        NormalizedVisionPoint(it.x / imageWidth.toFloat(), it.y / imageHeight.toFloat())
    }
    return LocalFaceDetection(
        bounds = NormalizedVisionRect(
            left = boundingBox.left / imageWidth.toFloat(),
            top = boundingBox.top / imageHeight.toFloat(),
            right = boundingBox.right / imageWidth.toFloat(),
            bottom = boundingBox.bottom / imageHeight.toFloat()
        ),
        leftEye = point(FaceLandmark.LEFT_EYE),
        rightEye = point(FaceLandmark.RIGHT_EYE),
        mouth = point(FaceLandmark.MOUTH_BOTTOM),
        nose = point(FaceLandmark.NOSE_BASE)
    ).sanitized()
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        if (continuation.isActive) continuation.resume(result)
    }
    addOnFailureListener { error ->
        if (continuation.isActive) continuation.resumeWithException(error)
    }
    addOnCanceledListener { continuation.cancel() }
}

private fun Float.finiteOr(fallback: Float): Float = if (isFinite()) this else fallback
