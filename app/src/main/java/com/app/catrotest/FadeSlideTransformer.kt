package com.app.catrotest

import android.view.View
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs

class FadeSlideTransformer : ViewPager2.PageTransformer {

    override fun transformPage(page: View, position: Float) {

        page.translationX = -position * page.width

        val alpha = 1 - abs(position)
        page.alpha = alpha

        page.scaleX = 0.85f + alpha * 0.15f
        page.scaleY = 0.85f + alpha * 0.15f
    }
}
