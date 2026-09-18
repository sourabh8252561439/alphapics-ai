package com.example.ads

import android.view.View
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.BaseAdView
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.annotation.Resetter
import org.robolectric.shadows.ShadowViewGroup
import org.robolectric.util.reflector.ForType
import org.robolectric.util.reflector.Reflector.reflector

/**
 * External SDK boundary for host UI tests, not an implementation of ad delivery. Screenshot
 * fixtures select an empty slot; lifecycle tests also exercise a nonzero reserved slot.
 * Real SDK startup, fill, adaptive sizing and ad interaction require an Android device.
 */
@Implements(value = BaseAdView::class, isInAndroidSdk = false)
class ShadowHostBannerAdView : ShadowViewGroup() {
    @RealObject private lateinit var adView: BaseAdView

    @Implementation protected fun loadAd(request: AdRequest) {
        requests += adView to request
    }

    @Implementation protected fun destroy() {
        destroyed += adView
    }

    @Implementation protected fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        reflector(MeasuredView::class.java, adView).setMeasuredDimension(
            View.MeasureSpec.getSize(widthMeasureSpec), slotHeightPx
        )
    }

    @ForType(View::class)
    interface MeasuredView {
        fun setMeasuredDimension(width: Int, height: Int)
    }

    companion object {
        val requests = mutableListOf<Pair<BaseAdView, AdRequest>>()
        val destroyed = mutableListOf<BaseAdView>()
        var slotHeightPx = 0

        @JvmStatic @Resetter fun resetBannerState() {
            requests.clear()
            destroyed.clear()
            slotHeightPx = 0
        }
    }
}
