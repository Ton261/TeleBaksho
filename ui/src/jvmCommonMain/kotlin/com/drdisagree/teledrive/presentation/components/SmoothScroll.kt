package com.drdisagree.teledrive.presentation.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.math.abs

/**
 * Responsive, low-friction fling behavior tuned for silky Telegram-like scroll momentum
 * with crisp deceleration and immediate interruption on touch.
 */
@Composable
fun rememberSmoothFlingBehavior(): FlingBehavior {
    val decaySpec = remember {
        exponentialDecay<Float>(
            frictionMultiplier = 1.28f,
            absVelocityThreshold = 0.5f
        )
    }
    return remember(decaySpec) { SmoothFlingBehavior(decaySpec) }
}

private class SmoothFlingBehavior(
    private val flingDecay: DecayAnimationSpec<Float>
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        if (abs(initialVelocity) <= 1f) return initialVelocity
        var velocityLeft = initialVelocity
        var lastValue = 0f
        val animationState = AnimationState(
            initialValue = 0f,
            initialVelocity = initialVelocity
        )
        try {
            animationState.animateDecay(flingDecay) {
                val delta = value - lastValue
                val consumed = scrollBy(delta)
                lastValue = value
                velocityLeft = this.velocity
                if (abs(delta - consumed) > 0.5f) {
                    cancelAnimation()
                }
            }
        } catch (_: kotlinx.coroutines.CancellationException) {
            velocityLeft = animationState.velocity
        }
        return velocityLeft
    }
}
