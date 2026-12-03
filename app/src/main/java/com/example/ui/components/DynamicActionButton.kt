package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.WorldEntityKind
import com.example.domain.WorldEntitySpec
import com.example.ui.theme.CreamCard
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldBright
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaOutline
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dynamic Animated RPG Action Medallion for bottom-right HUD.
 * Features spring scale-up when near an interactable object, an animated pulsing/rotating
 * outer light ring halo, and a large custom animated icon matched to the exact upcoming action!
 */
@Composable
fun DynamicWorldActionButton(
    nearestEntity: WorldEntitySpec?,
    cooldownSec: Int,
    isNextPortalUnlocked: Boolean,
    animTime: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBossUnlocked: Boolean = true
) {
    val isReady = nearestEntity != null && cooldownSec == 0
    val canInteract = nearestEntity != null
    val scale by animateFloatAsState(
        targetValue = if (isReady) 1.07f else if (canInteract) 0.96f else 0.88f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "action_btn_scale"
    )

    val primaryColor = when {
        !isReady -> Color(0xFF9C8D7E)
        nearestEntity.kind == WorldEntityKind.MONSTER_KABUT -> KairoCoral
        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO && isBossUnlocked -> KairoGold
        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO -> Color(0xFF6B7C8C)
        nearestEntity.kind == WorldEntityKind.NPC_QUEST -> KairoTeal
        nearestEntity.kind == WorldEntityKind.PLAY_BREAK -> KairoLavender
        nearestEntity.kind == WorldEntityKind.PORTAL && isNextPortalUnlocked -> KairoSky
        else -> Color(0xFF6B7C8C)
    }

    val ringGlowColor = when {
        !isReady -> Color.Transparent
        nearestEntity.kind == WorldEntityKind.MONSTER_KABUT -> Color(0xFFFFB74D)
        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO && isBossUnlocked -> KairoGoldBright
        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO -> KairoGold
        nearestEntity.kind == WorldEntityKind.NPC_QUEST -> Color(0xFF7BE8D0)
        nearestEntity.kind == WorldEntityKind.PLAY_BREAK -> Color(0xFFF6A8C4)
        nearestEntity.kind == WorldEntityKind.PORTAL && isNextPortalUnlocked -> Color(0xFFA8F5FF)
        else -> KairoGold
    }

    val labelText = when {
        nearestEntity == null -> "DEKATI"
        cooldownSec > 0 -> "⏱ ${cooldownSec}d"
        nearestEntity.kind == WorldEntityKind.MONSTER_KABUT -> "LAWAN!"
        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO && isBossUnlocked -> "TANTANG!"
        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO -> "🔒 CEK SEGEL"
        nearestEntity.kind == WorldEntityKind.NPC_QUEST -> "BICARA"
        nearestEntity.kind == WorldEntityKind.PLAY_BREAK -> "MAIN!"
        isNextPortalUnlocked -> "PORTAL!"
        else -> "CEK PORTAL"
    }

    Box(
        modifier = modifier
            .size(134.dp)
            .scale(scale)
            .testTag("world_action_button")
            .clip(CircleShape)
            .clickable(enabled = canInteract, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // 1. Animated Outer Light Ring Halo & Orbiting Sparkles (60 FPS)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            if (isReady) {
                val pulse = 0.88f + 0.12f * sin(animTime * 4.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ringGlowColor.copy(alpha = 0.52f * pulse), Color.Transparent),
                        center = c,
                        radius = size.minDimension * 0.50f
                    ),
                    radius = size.minDimension * 0.50f,
                    center = c
                )
                // Rotating glowing arc ring
                val arcR = size.minDimension * 0.43f
                val startDeg = (animTime * 95f) % 360f
                drawArc(
                    color = ringGlowColor.copy(alpha = 0.92f),
                    startAngle = startDeg,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(c.x - arcR, c.y - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.78f),
                    startAngle = startDeg + 180f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(c.x - arcR, c.y - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
                // 3 Orbiting light sparks
                for (i in 0..2) {
                    val ang = animTime * 2.6f + i * 2.094f
                    val sx = c.x + cos(ang) * arcR
                    val sy = c.y + sin(ang) * arcR
                    drawCircle(Color.White, 4.5f, Offset(sx, sy))
                }
            }
        }

        // 2. Main Tactile Circular Action Medallion
        Surface(
            modifier = Modifier
                .size(104.dp),
            shape = CircleShape,
            color = primaryColor.copy(alpha = if (isReady) 0.96f else 0.76f),
            border = BorderStroke(3.dp, SepiaOutline),
            shadowElevation = if (isReady) 8.dp else 3.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.25f), Color.Transparent, SepiaOutline.copy(alpha = 0.20f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Large Custom Animated Action Icon Canvas
                Canvas(
                    modifier = Modifier
                        .size(62.dp)
                        .padding(bottom = 12.dp)
                ) {
                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                    val bob = sin(animTime * 4.5f) * 3.5f

                    when {
                        nearestEntity == null -> {
                            // Calm compass diamond for idle state
                            drawCircle(Color.White.copy(alpha = 0.75f), size.minDimension * 0.34f, c, style = Stroke(3f))
                            drawCircle(Color.White.copy(alpha = 0.9f), 5f, c)
                        }
                        cooldownSec > 0 -> {
                            // Resting clock icon
                            drawCircle(Color.White.copy(alpha = 0.85f), size.minDimension * 0.34f, c, style = Stroke(3.5f))
                            drawLine(Color.White, c, Offset(c.x, c.y - 12f), 3.5f, StrokeCap.Round)
                            drawLine(Color.White, c, Offset(c.x + 9f, c.y + 4f), 3.5f, StrokeCap.Round)
                        }
                        nearestEntity.kind == WorldEntityKind.MONSTER_KABUT -> {
                            // Animated clashing crossed energy swords!
                            val slash = sin(animTime * 6.5f) * 3f
                            drawLine(Color.White, Offset(c.x - 16f, c.y + 15f), Offset(c.x + 15f + slash, c.y - 16f), 5.5f, StrokeCap.Round)
                            drawLine(KairoGoldBright, Offset(c.x - 14f, c.y + 5f), Offset(c.x - 4f, c.y + 15f), 4.5f, StrokeCap.Round)
                            drawLine(Color.White, Offset(c.x + 16f, c.y + 15f), Offset(c.x - 15f - slash, c.y - 16f), 5.5f, StrokeCap.Round)
                            drawLine(KairoGoldBright, Offset(c.x + 14f, c.y + 5f), Offset(c.x + 4f, c.y + 15f), 4.5f, StrokeCap.Round)
                            drawCircle(KairoGoldBright, 5.5f, Offset(c.x, c.y - 2f))
                        }
                        nearestEntity.kind == WorldEntityKind.BOSS_SAKAMOTO && isBossUnlocked -> {
                            // Bobbing radiant golden royal crown!
                            val cy = c.y + bob
                            drawRect(SepiaOutline, Offset(c.x - 18f, cy - 6f), Size(36f, 20f))
                            drawRect(Color.White, Offset(c.x - 16f, cy - 4f), Size(32f, 16f))
                            drawRect(KairoGoldBright, Offset(c.x - 18f, cy - 15f), Size(8f, 14f))
                            drawRect(KairoGoldBright, Offset(c.x - 4f, cy - 19f), Size(8f, 18f))
                            drawRect(KairoGoldBright, Offset(c.x + 10f, cy - 15f), Size(8f, 14f))
                            drawCircle(KairoCoral, 4f, Offset(c.x, cy + 4f))
                        }
                        nearestEntity.kind == WorldEntityKind.NPC_QUEST -> {
                            // Bouncing RPG speech bubble with animated dots!
                            val cy = c.y + bob * 0.8f
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(c.x - 20f, cy - 15f),
                                size = Size(40f, 28f),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            drawRoundRect(
                                color = SepiaOutline,
                                topLeft = Offset(c.x - 20f, cy - 15f),
                                size = Size(40f, 28f),
                                cornerRadius = CornerRadius(10f, 10f),
                                style = Stroke(3f)
                            )
                            for (d in 0..2) {
                                val dotJump = sin(animTime * 6f - d * 1.1f) * 3f
                                drawCircle(KairoTeal, 3.8f, Offset(c.x - 10f + d * 10f, cy - 1f + dotJump))
                            }
                        }
                        nearestEntity.kind == WorldEntityKind.PLAY_BREAK -> {
                            // Floating colorful balloons & garden sparkle!
                            val f1 = sin(animTime * 4f) * 3.5f
                            val f2 = cos(animTime * 4f) * 3.5f
                            drawCircle(Color(0xFFFFD063), 11f, Offset(c.x - 9f, c.y - 5f + f1))
                            drawCircle(SepiaOutline, 11f, Offset(c.x - 9f, c.y - 5f + f1), style = Stroke(2.2f))
                            drawCircle(Color(0xFFF78CA2), 11f, Offset(c.x + 9f, c.y - 8f + f2))
                            drawCircle(SepiaOutline, 11f, Offset(c.x + 9f, c.y - 8f + f2), style = Stroke(2.2f))
                            drawLine(Color.White, Offset(c.x - 9f, c.y + 6f + f1), Offset(c.x - 2f, c.y + 18f), 2.5f)
                            drawLine(Color.White, Offset(c.x + 9f, c.y + 3f + f2), Offset(c.x + 2f, c.y + 18f), 2.5f)
                        }
                        nearestEntity.kind == WorldEntityKind.PORTAL && isNextPortalUnlocked -> {
                            // Spinning radiant portal vortex!
                            val spin = (animTime * 140f) % 360f
                            drawCircle(Color(0xFF1E5F8A), 19f, c)
                            drawArc(KairoGoldBright, spin, 140f, false, Offset(c.x - 15f, c.y - 15f), Size(30f, 30f), style = Stroke(4.5f, cap = StrokeCap.Round))
                            drawArc(Color.White, spin + 180f, 120f, false, Offset(c.x - 11f, c.y - 11f), Size(22f, 22f), style = Stroke(3.5f, cap = StrokeCap.Round))
                            drawCircle(Color.White, 5f, c)
                        }
                        else -> {
                            // Locked Portal golden padlock!
                            drawArc(Color.White, 180f, 180f, false, Offset(c.x - 9f, c.y - 18f), Size(18f, 18f), style = Stroke(4f))
                            drawRoundRect(KairoGoldBright, Offset(c.x - 13f, c.y - 5f), Size(26f, 20f), CornerRadius(5f, 5f))
                            drawRoundRect(SepiaOutline, Offset(c.x - 13f, c.y - 5f), Size(26f, 20f), CornerRadius(5f, 5f), style = Stroke(2.5f))
                            drawCircle(SepiaOutline, 3.5f, Offset(c.x, c.y + 4f))
                        }
                    }
                }
            }
        }

        // 3. Crisp High-Contrast Action Label Ribbon anchored at bottom of medallion
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isReady) CreamCard else Color(0xFFEDE4D4).copy(alpha = 0.85f))
                .border(2.dp, SepiaOutline, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                color = SepiaInk,
                textAlign = TextAlign.Center
            )
        }
    }
}
