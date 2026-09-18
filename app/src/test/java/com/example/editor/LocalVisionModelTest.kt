package com.example.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalVisionModelTest {

    @Test
    fun `face detection bounds landmarks and creates a safe portrait guide`() {
        val face = LocalFaceDetection(
            bounds = NormalizedVisionRect(left = -0.3f, top = 0.1f, right = 1.4f, bottom = 0.96f),
            leftEye = NormalizedVisionPoint(-2f, 0.3f),
            rightEye = NormalizedVisionPoint(0.72f, 0.31f),
            mouth = NormalizedVisionPoint(0.53f, 4f),
            confidence = 3f
        ).sanitized()

        assertEquals(0f, face.bounds.left, 0.001f)
        assertEquals(1f, face.bounds.right, 0.001f)
        assertEquals(0f, face.leftEye?.x ?: -1f, 0.001f)
        assertEquals(1f, face.mouth?.y ?: -1f, 0.001f)
        assertEquals(1f, face.confidence, 0.001f)

        val guide = face.toPortraitFrame()
        assertTrue(guide.centerX - guide.width / 2f >= 0f)
        assertTrue(guide.centerX + guide.width / 2f <= 1f)
        assertTrue(guide.centerY - guide.height / 2f >= 0f)
        assertTrue(guide.centerY + guide.height / 2f <= 1f)
        assertTrue(guide.height >= face.bounds.height)
    }

    @Test
    fun `primary face selection favors visible area and confidence`() {
        val small = LocalFaceDetection(
            bounds = NormalizedVisionRect(0.1f, 0.1f, 0.3f, 0.3f),
            confidence = 1f
        )
        val large = LocalFaceDetection(
            bounds = NormalizedVisionRect(0.25f, 0.12f, 0.78f, 0.82f),
            confidence = 0.8f
        )

        assertEquals(large.sanitized(), selectPrimaryFace(listOf(small, large)))
        assertEquals(null, selectPrimaryFace(emptyList()))
    }
}
