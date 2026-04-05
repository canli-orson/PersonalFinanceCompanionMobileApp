package com.example.personalfinancecompanionmobileapp.ui.animations

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import kotlin.random.Random

// Animation durations
object AnimationDurations {
    const val FAST = 150
    const val MEDIUM = 300
    const val SLOW = 500
    const val EXTRA_SLOW = 800
}

// Animation specs
object AnimationSpecs {
    val standardEasing = FastOutSlowInEasing
    val bounceEasing = EaseOutBounce
    val elasticEasing = EaseOutElastic
    
    val standardTween = tween<Float>(
        durationMillis = AnimationDurations.MEDIUM,
        easing = standardEasing
    )
    
    val fastTween = tween<Float>(
        durationMillis = AnimationDurations.FAST,
        easing = standardEasing
    )
    
    val slowTween = tween<Float>(
        durationMillis = AnimationDurations.SLOW,
        easing = standardEasing
    )
    
    val springSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
}

// Composable animation modifiers
@Composable
fun Modifier.fadeInAnimation(
    visible: Boolean,
    duration: Int = AnimationDurations.MEDIUM
): Modifier {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = duration)
    )
    
    return this.then(Modifier.alpha(alpha))
}

@Composable
fun Modifier.slideInAnimation(
    visible: Boolean,
    direction: SlideDirection = SlideDirection.Up,
    duration: Int = AnimationDurations.MEDIUM
): Modifier {
    val slideOffset by animateFloatAsState(
        targetValue = if (visible) 0f else when (direction) {
            SlideDirection.Up -> 300f
            SlideDirection.Down -> -300f
            SlideDirection.Left -> 300f
            SlideDirection.Right -> -300f
        },
        animationSpec = tween(durationMillis = duration)
    )
    
    return this.then(Modifier.offset(y = slideOffset.dp))
}

@Composable
fun Modifier.scaleInAnimation(
    visible: Boolean,
    duration: Int = AnimationDurations.MEDIUM
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = tween(durationMillis = duration)
    )
    
    return this.then(Modifier.scale(scale))
}

@Composable
fun Modifier.rotateInAnimation(
    visible: Boolean,
    duration: Int = AnimationDurations.MEDIUM
): Modifier {
    val rotation by animateFloatAsState(
        targetValue = if (visible) 0f else 180f,
        animationSpec = tween(durationMillis = duration)
    )
    
    return this.then(Modifier.rotate(rotation))
}

// Slide direction enum
enum class SlideDirection {
    Up, Down, Left, Right
}

// Animated visibility composable
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    animationType: AnimationType = AnimationType.Fade,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val transition = updateTransition(visible, label = "visibility")
    
    when (animationType) {
        AnimationType.Fade -> {
            transition.AnimatedVisibility(
                visible = { it },
                enter = fadeIn(
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                exit = fadeOut(
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                modifier = modifier,
                content = content
            )
        }
        
        AnimationType.Slide -> {
            transition.AnimatedVisibility(
                visible = { it },
                enter = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                exit = slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                modifier = modifier,
                content = content
            )
        }
        
        AnimationType.Scale -> {
            transition.AnimatedVisibility(
                visible = { it },
                enter = scaleIn(
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                exit = scaleOut(
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                modifier = modifier,
                content = content
            )
        }
        
        AnimationType.SlideAndFade -> {
            transition.AnimatedVisibility(
                visible = { it },
                enter = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ) + fadeIn(
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                exit = slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ) + fadeOut(
                    animationSpec = tween(AnimationDurations.MEDIUM)
                ),
                modifier = modifier,
                content = content
            )
        }
    }
}

// Animation type enum
enum class AnimationType {
    Fade, Slide, Scale, SlideAndFade
}

// Animated content switcher
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun <T> AnimatedContentSwitcher(
    currentContent: T,
    modifier: Modifier = Modifier,
    animationType: AnimationType = AnimationType.Fade,
    contentKey: (T) -> Any = { @Suppress("USELESS_CAST") it as Any },
    content: @Composable (T) -> Unit
) {
    Crossfade(
        targetState = currentContent,
        animationSpec = tween(AnimationDurations.MEDIUM),
        label = "content_switcher"
    ) { state ->
        content(state)
    }
}

// Staggered list animation
@Composable
fun Modifier.staggeredListItemAnimation(
    index: Int,
    isVisible: Boolean
): Modifier {
    val delay = index * 50 // Stagger animation by 50ms per item
    
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = AnimationDurations.MEDIUM,
            delayMillis = delay
        )
    )
    
    val slideOffset by animateFloatAsState(
        targetValue = if (isVisible) 0f else 50f,
        animationSpec = tween(
            durationMillis = AnimationDurations.MEDIUM,
            delayMillis = delay
        )
    )
    
    return this.then(Modifier.alpha(alpha).offset(y = slideOffset.dp))
}

// Pulse animation for important elements
@Composable
fun Modifier.pulseAnimation(
    isActive: Boolean
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    return this.then(Modifier.scale(scale))
}

// Shake animation for errors
@Composable
fun Modifier.shakeAnimation(
    trigger: Boolean
): Modifier {
    val shakeOffset by animateFloatAsState(
        targetValue = if (trigger) 10f else 0f,
        animationSpec = tween(100, easing = LinearEasing)
    )
    
    return this.then(Modifier.offset(x = shakeOffset.dp))
}

// Loading animation
@Composable
fun LoadingAnimation(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    
    androidx.compose.foundation.Canvas(
        modifier = modifier.size(24.dp)
    ) {
        drawArc(
            color = androidx.compose.ui.graphics.Color.Blue,
            startAngle = rotation,
            sweepAngle = 270f,
            useCenter = true,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}

// Progress animation
@Composable
fun ProgressAnimation(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(AnimationDurations.MEDIUM)
    )
    
    androidx.compose.material3.LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = modifier,
        color = androidx.compose.ui.graphics.Color.Blue,
        trackColor = androidx.compose.ui.graphics.Color.LightGray
    )
}

// Card flip animation
@Composable
fun CardFlipAnimation(
    isFlipped: Boolean,
    frontContent: @Composable () -> Unit,
    backContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(AnimationDurations.MEDIUM)
    )
    
    Box(modifier = modifier) {
        if (rotation < 90f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = -rotation
                        alpha = 1f
                    }
            ) {
                frontContent()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = -(rotation - 180f)
                        alpha = 1f
                    }
            ) {
                backContent()
            }
        }
    }
}
