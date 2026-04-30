package com.iostheme.launcher.utils

import android.animation.*
import android.view.View
import android.view.animation.*

object IOSAnimator {

    // iOS icon press: scale down on press, scale up on release
    fun applyIconPressAnimation(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.88f).scaleY(0.88f).setDuration(120)
                        .setInterpolator(DecelerateInterpolator()).start()
                    false
                }
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(200)
                        .setInterpolator(OvershootInterpolator(1.5f)).start()
                    false
                }
                else -> false
            }
        }
    }

    // iOS-style wiggle animation for edit mode
    fun startWiggle(view: View) {
        val wiggle = ObjectAnimator.ofFloat(view, "rotation", -1.5f, 1.5f).apply {
            duration = 120
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        view.tag = wiggle
        wiggle.start()
    }

    fun stopWiggle(view: View) {
        (view.tag as? ObjectAnimator)?.cancel()
        view.animate().rotation(0f).setDuration(150).start()
        view.tag = null
    }

    // Spring bounce animation for launching apps
    fun bounceIn(view: View) {
        view.scaleX = 0f
        view.scaleY = 0f
        view.alpha = 0f
        view.animate()
            .scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(400)
            .setInterpolator(OvershootInterpolator(1.2f))
            .start()
    }

    // Staggered icon appearance on first launch
    fun staggerIcons(views: List<View>) {
        views.forEachIndexed { i, view ->
            view.alpha = 0f
            view.translationY = 30f
            view.animate()
                .alpha(1f).translationY(0f)
                .setStartDelay((i * 30).toLong())
                .setDuration(300)
                .setInterpolator(DecelerateInterpolator(1.5f))
                .start()
        }
    }

    // iOS parallax-like fade for page transitions
    fun applyParallaxTransformer(viewPager: androidx.viewpager2.widget.ViewPager2) {
        viewPager.setPageTransformer { page, position ->
            page.translationX = -position * page.width * 0.1f
            page.alpha = 1 - Math.abs(position) * 0.4f
        }
    }
}
