package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.HijabOption
import com.example.domain.PetGrowthStage
import com.example.domain.PetKind
import com.example.domain.PetOption
import com.example.domain.RpgEmoticon
import com.example.domain.WorldEntityKind
import com.example.domain.WorldEntitySpec
import com.example.ui.theme.CreamCard
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldBright
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.LeatherWarm
import com.example.ui.theme.SepiaOutline
import com.example.ui.theme.SepiaShadow
import com.example.ui.theme.SkinWarmPeach
import com.example.ui.theme.SkinWarmShadow
import com.example.ui.theme.TunicIvory
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws Syaafi (high-detail 24x24 faceless chibi hijabi adventurer) into any Canvas DrawScope.
 * STRICT RULE: Zero facial features (no eyes, no nose, no mouth) + warm sepia outline #422E24.
 * Supports left/right facing direction, layered draped hijab + ciput, golden-trimmed tunic,
 * swinging sleeves, walking dust puffs, and crisp 24x24 live Accessories!
 */
fun DrawScope.drawNaraPixelSprite(
    center: Offset,
    spriteSize: Float,
    hijab: HijabOption,
    accessoryId: String,
    walkPhase: Float,
    isMoving: Boolean,
    facingRight: Boolean = true
) {
    val grid = 24
    val cell = spriteSize / grid.toFloat()
    val bobY = if (isMoving) -abs(sin(walkPhase)) * cell * 1.35f else sin(walkPhase * 0.5f) * cell * 0.45f
    val ox = center.x - spriteSize * 0.5f
    val oy = center.y - spriteSize * 0.66f + bobY

    fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, c: Color) {
        val drawX = if (facingRight) x else (grid - x - w)
        drawRect(
            color = c,
            topLeft = Offset(ox + drawX * cell, oy + y * cell),
            size = Size(w * cell + 0.55f, h * cell + 0.55f)
        )
    }

    // Soft Kairosoft floor drop shadow + walking dust puffs
    drawOval(
        color = SepiaShadow,
        topLeft = Offset(center.x - spriteSize * 0.36f, center.y + spriteSize * 0.24f),
        size = Size(spriteSize * 0.72f, spriteSize * 0.18f)
    )
    if (isMoving) {
        val dustAlpha = (0.38f + 0.25f * abs(sin(walkPhase))).coerceIn(0f, 0.62f)
        val dustDir = if (facingRight) -1f else 1f
        val dustShift = sin(walkPhase * 1.3f) * cell * 1.6f
        drawCircle(
            color = Color(0xFFFFF7E4).copy(alpha = dustAlpha),
            radius = cell * 1.45f,
            center = Offset(center.x + dustDir * cell * 4.2f + dustShift, center.y + spriteSize * 0.28f)
        )
        drawCircle(
            color = Color(0xFFFFF7E4).copy(alpha = dustAlpha * 0.72f),
            radius = cell * 1.0f,
            center = Offset(center.x + dustDir * cell * 6.4f - dustShift, center.y + spriteSize * 0.31f)
        )
    }

    // 1. Sculpted 24x24 Hijab Dome & Warm Sepia Outline (#422E24)
    px(7, 1, 10, 1, SepiaOutline)
    px(5, 2, 2, 1, SepiaOutline)
    px(17, 2, 2, 1, SepiaOutline)
    px(4, 3, 1, 2, SepiaOutline)
    px(19, 3, 1, 2, SepiaOutline)
    px(3, 5, 1, 8, SepiaOutline)
    px(20, 5, 1, 8, SepiaOutline)

    // Hijab base dome fill + soft crown specular highlight + side drapery folds
    px(7, 2, 10, 1, hijab.mainColor)
    px(5, 3, 14, 2, hijab.mainColor)
    px(4, 5, 16, 8, hijab.mainColor)
    px(8, 2, 5, 1, Color.White.copy(alpha = 0.34f))
    px(7, 3, 4, 1, Color.White.copy(alpha = 0.20f))
    // Layered hijab side shading folds
    px(4, 5, 2, 7, hijab.shadeColor)
    px(18, 5, 2, 7, hijab.shadeColor)
    px(5, 11, 2, 2, hijab.shadeColor)
    px(17, 11, 2, 2, hijab.shadeColor)

    // 2. Inner Ciput Band + Crisp Cream Hijab Trim Framing the Face
    px(7, 4, 10, 1, hijab.trimColor)
    px(6, 5, 1, 6, hijab.trimColor)
    px(17, 5, 1, 6, hijab.trimColor)
    px(7, 5, 10, 1, hijab.shadeColor.copy(alpha = 0.75f)) // neat ciput edge

    // 3. STRICTLY FACELESS Warm-Peach Chibi Face (ZERO eyes, ZERO nose, ZERO mouth!)
    px(7, 6, 10, 5, SkinWarmPeach)
    px(8, 11, 8, 1, SkinWarmPeach)
    px(7, 6, 10, 1, SkinWarmShadow) // gentle upper hijab brim shadow
    px(8, 11, 8, 1, SkinWarmShadow.copy(alpha = 0.45f)) // soft chin contour

    // 4. Layered Flowing Hijab Shawl Draping over Shoulders (sways slightly when walking)
    val shawlSway = if (isMoving && sin(walkPhase) > 0f) 1 else 0
    px(3, 12, 18, 3, hijab.mainColor)
    px(4, 14, 16, 1, hijab.shadeColor)
    px(5, 15, 14, 1, hijab.trimColor) // golden-cream lace shawl hem
    px(2, 12, 1, 3, SepiaOutline)
    px(21, 12, 1, 3, SepiaOutline)
    // Flowing hijab tail drape on left shoulder
    px(4 - shawlSway, 15, 3, 2, hijab.shadeColor)
    px(5 - shawlSway, 16, 2, 1, hijab.trimColor)

    // 5. Adventurer Tunic, Golden Waist Sash & Pleated Skirt Hem
    px(5, 16, 14, 5, hijab.tunicColor)
    px(7, 16, 10, 3, TunicIvory) // layered ivory tunic vest front
    px(6, 18, 12, 1, KairoGold) // golden adventurer waist belt
    px(11, 18, 2, 1, KairoGoldBright) // brass belt buckle
    // Pleated skirt shadow details
    px(8, 19, 1, 2, hijab.shadeColor)
    px(15, 19, 1, 2, hijab.shadeColor)
    px(6, 20, 12, 1, hijab.trimColor) // neat skirt border trim
    // Side tunic outlines & swinging tiny sleeves
    val armSwing = if (isMoving) (if (sin(walkPhase) > 0f) 1 else -1) else 0
    px(4, 16, 1, 5, SepiaOutline)
    px(19, 16, 1, 5, SepiaOutline)
    px(3, 16 + armSwing.coerceAtLeast(0), 2, 3, hijab.tunicColor)
    px(19, 16 + (-armSwing).coerceAtLeast(0), 2, 3, hijab.tunicColor)
    px(3, 18 + armSwing.coerceAtLeast(0), 1, 1, SkinWarmPeach)
    px(20, 18 + (-armSwing).coerceAtLeast(0), 1, 1, SkinWarmPeach)

    // 6. Crisp 24x24 Accessories Rendered Live on Syaafi!
    when (accessoryId) {
        "jepit_melati" -> {
            // Detailed jasmine blossom hairpin on hijab crown-right
            px(15, 3, 3, 3, Color(0xFFFFFBF0))
            px(16, 2, 1, 1, Color(0xFFFFFBF0))
            px(16, 4, 1, 1, KairoGoldBright)
            px(18, 4, 1, 1, Color(0xFF53A867)) // tiny jasmine leaf
        }
        "pita_bintang" -> {
            // Golden star ribbon bow on top-left hijab
            px(5, 2, 3, 2, KairoGoldBright)
            px(8, 3, 2, 1, KairoGold)
            px(6, 1, 1, 1, Color.White)
            px(4, 4, 2, 2, KairoGold)
        }
        "tas_petualang" -> {
            // Crossbody adventurer leather satchel strap + brass-buckled pouch
            px(7, 15, 2, 1, LeatherWarm)
            px(9, 16, 2, 1, LeatherWarm)
            px(11, 17, 2, 1, LeatherWarm)
            px(14, 17, 5, 4, LeatherWarm)
            px(15, 18, 3, 1, KairoGoldBright)
            px(14, 20, 5, 1, SepiaOutline)
        }
        "lencana_pelaut" -> {
            // Sailor sapphire compass badge on chest
            px(10, 16, 4, 3, KairoSky)
            px(11, 16, 2, 2, KairoGoldBright)
            px(11, 17, 1, 1, Color.White)
        }
        "bros_zamrud" -> {
            // Ornate emerald brooch centered on draped hijab shawl
            px(10, 13, 4, 3, KairoGold)
            px(11, 13, 2, 2, KairoTeal)
            px(11, 13, 1, 1, Color(0xFFA8F5DC))
        }
    }

    // 7. 4-Frame Little Explorer Boots
    val leftLift = if (isMoving && sin(walkPhase) > 0.25f) 1 else 0
    val rightLift = if (isMoving && sin(walkPhase) < -0.25f) 1 else 0
    px(7, 21 - leftLift, 3, 2, LeatherWarm)
    px(7, 22 - leftLift, 3, 1, SepiaOutline)
    px(14, 21 - rightLift, 3, 2, LeatherWarm)
    px(14, 22 - rightLift, 3, 1, SepiaOutline)
}

/**
 * Draws any of the 6 Pet Companions scaled & crowned according to its Life Cycle Stage!
 * Stages: BAYI (cute baby sparkle), KECIL (lively), REMAJA (glow aura), DEWASA (royal gold crown!).
 */
fun DrawScope.drawPetPixelSprite(
    center: Offset,
    spriteSize: Float,
    pet: PetOption,
    animPhase: Float,
    growthStage: PetGrowthStage = PetGrowthStage.KECIL
) {
    val scaledSize = spriteSize * growthStage.spriteScale
    val cell = scaledSize / 12f
    val hop = -abs(sin(animPhase * 1.4f)) * cell * 0.9f
    val ox = center.x - scaledSize * 0.5f
    val oy = center.y - scaledSize * 0.55f + hop

    fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, c: Color) {
        drawRect(c, Offset(ox + x * cell, oy + y * cell), Size(w * cell + 0.5f, h * cell + 0.5f))
    }

    // Soft aura halo for REMAJA & DEWASA Pet Companions
    if (growthStage == PetGrowthStage.REMAJA || growthStage == PetGrowthStage.DEWASA) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (growthStage == PetGrowthStage.DEWASA) KairoGoldBright else KairoTeal).copy(alpha = 0.34f),
                    Color.Transparent
                ),
                center = center,
                radius = scaledSize * 0.62f
            ),
            radius = scaledSize * 0.62f,
            center = center
        )
    }

    drawOval(
        color = SepiaShadow,
        topLeft = Offset(center.x - scaledSize * 0.32f, center.y + scaledSize * 0.25f),
        size = Size(scaledSize * 0.64f, scaledSize * 0.16f)
    )

    when (pet.kind) {
        PetKind.KUCING_OREN -> {
            px(3, 2, 1, 2, pet.primaryColor)
            px(8, 2, 1, 2, pet.primaryColor)
            px(3, 4, 6, 4, pet.primaryColor)
            px(4, 6, 4, 2, pet.secondaryColor)
            px(2, 7, 8, 3, pet.primaryColor)
            px(10, 6, 1, 3, pet.primaryColor)
            px(4, 5, 1, 1, SepiaOutline)
            px(7, 5, 1, 1, SepiaOutline)
            px(3, 10, 2, 1, SepiaOutline)
            px(7, 10, 2, 1, SepiaOutline)
        }
        PetKind.KELINCI_PUTIH -> {
            px(4, 1, 1, 3, pet.primaryColor)
            px(7, 1, 1, 3, pet.primaryColor)
            px(4, 2, 1, 2, pet.secondaryColor)
            px(7, 2, 1, 2, pet.secondaryColor)
            px(3, 4, 6, 6, pet.primaryColor)
            px(4, 5, 1, 1, SepiaOutline)
            px(7, 5, 1, 1, SepiaOutline)
            px(9, 7, 2, 2, pet.primaryColor)
            px(3, 10, 2, 1, pet.secondaryColor)
            px(7, 10, 2, 1, pet.secondaryColor)
        }
        PetKind.BURUNG_HANTU -> {
            px(3, 2, 6, 1, SepiaOutline)
            px(3, 3, 6, 7, pet.primaryColor)
            px(4, 4, 2, 2, pet.secondaryColor)
            px(6, 4, 2, 2, pet.secondaryColor)
            px(4, 5, 1, 1, SepiaOutline)
            px(7, 5, 1, 1, SepiaOutline)
            px(5, 6, 2, 1, KairoGold)
            px(4, 7, 4, 3, pet.secondaryColor)
            px(4, 10, 1, 1, KairoGold)
            px(7, 10, 1, 1, KairoGold)
        }
        PetKind.UNICORN_MINI -> {
            px(6, 1, 1, 2, KairoGoldBright)
            px(4, 3, 5, 3, pet.primaryColor)
            px(3, 3, 1, 4, pet.secondaryColor)
            px(2, 6, 8, 3, pet.primaryColor)
            px(1, 7, 1, 2, pet.secondaryColor)
            px(7, 4, 1, 1, SepiaOutline)
            px(3, 9, 1, 2, SepiaOutline)
            px(8, 9, 1, 2, SepiaOutline)
        }
        PetKind.PHOENIX_CILIK -> {
            px(5, 1, 2, 2, pet.secondaryColor)
            px(4, 3, 4, 5, pet.primaryColor)
            px(1, 4, 3, 3, pet.primaryColor)
            px(8, 4, 3, 3, pet.primaryColor)
            px(2, 5, 2, 2, pet.secondaryColor)
            px(8, 5, 2, 2, pet.secondaryColor)
            px(5, 4, 1, 1, SepiaOutline)
            px(7, 4, 1, 1, SepiaOutline)
            px(4, 8, 4, 2, pet.secondaryColor)
        }
        PetKind.NAGA_HIJAU -> {
            px(4, 1, 1, 2, pet.secondaryColor)
            px(7, 1, 1, 2, pet.secondaryColor)
            px(3, 3, 6, 6, pet.primaryColor)
            px(1, 5, 2, 2, pet.secondaryColor)
            px(9, 5, 2, 2, pet.secondaryColor)
            px(4, 6, 4, 3, pet.secondaryColor)
            px(4, 4, 1, 1, SepiaOutline)
            px(7, 4, 1, 1, SepiaOutline)
            px(3, 9, 2, 1, SepiaOutline)
            px(7, 9, 2, 1, SepiaOutline)
        }
    }

    // Growth-stage visual crowning badges!
    when (growthStage) {
        PetGrowthStage.BAYI -> {
            // Adorable tiny pastel baby bow sparkle
            px(5, 0, 2, 1, Color(0xFFFFD6DF))
        }
        PetGrowthStage.DEWASA -> {
            // Sparkling royal golden mini-crown!
            px(4, -1, 1, 2, KairoGoldBright)
            px(6, -1, 1, 2, KairoGoldBright)
            px(8, -1, 1, 2, KairoGoldBright)
            px(4, 0, 5, 1, KairoGold)
        }
        else -> Unit
    }
}

/**
 * Draws World Entities:
 * - High-detail 24x24 Quest NPCs (STRICTLY FACELESS for hijabi female NPCs!)
 * - 18 Unique Thematic Monster Kabut
 * - 6 Unique Boss Sakamoto (with mystical golden padlock seal if locked!)
 * - Nusantara Candi Archway Portal & Cozy Play/Garden Booth
 */
fun DrawScope.drawWorldEntitySprite(
    entity: WorldEntitySpec,
    screenCenter: Offset,
    baseSize: Float,
    animPhase: Float,
    isOnCooldown: Boolean,
    isPortalUnlocked: Boolean = true,
    isBossUnlocked: Boolean = true
) {
    val alpha = if (isOnCooldown) 0.45f else 1f
    val bob = sin(animPhase + entity.x * 0.01f) * (baseSize * 0.04f)
    val c = Offset(screenCenter.x, screenCenter.y + bob)

    drawOval(
        color = SepiaShadow,
        topLeft = Offset(screenCenter.x - baseSize * 0.38f, screenCenter.y + baseSize * 0.28f),
        size = Size(baseSize * 0.76f, baseSize * 0.19f)
    )

    when (entity.kind) {
        WorldEntityKind.NPC_QUEST -> {
            drawDetailed24NpcSprite(entity, c, baseSize, animPhase, alpha, isOnCooldown)
        }
        WorldEntityKind.MONSTER_KABUT -> {
            // Swirling thematic mist aura + 18 unique organic monster silhouettes!
            if (!isOnCooldown) {
                val puffAngle = animPhase * 1.4f
                drawCircle(
                    color = entity.hijabTint.copy(alpha = 0.22f),
                    radius = baseSize * 0.14f,
                    center = Offset(c.x + cos(puffAngle) * baseSize * 0.42f, c.y + sin(puffAngle) * baseSize * 0.18f)
                )
            }
            drawThematicMonsterSprite(entity, c, baseSize, animPhase, alpha)
        }
        WorldEntityKind.BOSS_SAKAMOTO -> {
            drawThematicBossSprite(entity, c, baseSize, animPhase)
            if (!isBossUnlocked) {
                // Pulsing mystical seal barrier + crisp golden padlock over locked Boss!
                val sealPulse = 0.65f + 0.25f * sin(animPhase * 2.4f)
                drawCircle(
                    color = Color(0xFF4F5D6B).copy(alpha = 0.38f),
                    radius = baseSize * 0.64f,
                    center = c
                )
                drawCircle(
                    color = KairoGold.copy(alpha = sealPulse),
                    radius = baseSize * 0.64f,
                    center = c,
                    style = Stroke(4.5f)
                )
                // Crisp padlock emblem hovering in front of sealed Boss
                val lockCenter = Offset(c.x, c.y + baseSize * 0.06f)
                drawArc(
                    color = Color.White,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(lockCenter.x - 13f, lockCenter.y - 24f),
                    size = Size(26f, 24f),
                    style = Stroke(5f)
                )
                drawRoundRect(
                    color = KairoGoldBright,
                    topLeft = Offset(lockCenter.x - 18f, lockCenter.y - 8f),
                    size = Size(36f, 26f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = SepiaOutline,
                    topLeft = Offset(lockCenter.x - 18f, lockCenter.y - 8f),
                    size = Size(36f, 26f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(3f)
                )
                drawCircle(SepiaOutline, 4.5f, Offset(lockCenter.x, lockCenter.y + 4f))
            }
        }
        WorldEntityKind.PORTAL -> {
            val gateSize = baseSize * 1.24f
            val cell = gateSize / 16f
            val ox = screenCenter.x - gateSize * 0.5f
            val oy = screenCenter.y - gateSize * 0.64f
            fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, col: Color) {
                drawRect(col, Offset(ox + x * cell, oy + y * cell), Size(w * cell + 0.6f, h * cell + 0.6f))
            }

            if (isPortalUnlocked) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(KairoSky.copy(alpha = 0.52f), KairoGoldBright.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(screenCenter.x, screenCenter.y + gateSize * 0.28f),
                        radius = gateSize * 0.68f
                    ),
                    topLeft = Offset(screenCenter.x - gateSize * 0.68f, screenCenter.y + gateSize * 0.06f),
                    size = Size(gateSize * 1.36f, gateSize * 0.44f)
                )
            }

            val stoneMain = if (isPortalUnlocked) Color(0xFFD9C7A7) else Color(0xFF9E9994)
            val stoneDark = if (isPortalUnlocked) Color(0xFFB39B78) else Color(0xFF78736E)
            val goldAccent = if (isPortalUnlocked) KairoGoldBright else Color(0xFFBCA882)

            px(3, 0, 10, 1, SepiaOutline)
            px(4, 1, 8, 1, goldAccent)
            px(2, 2, 12, 2, stoneMain)
            px(1, 2, 1, 2, SepiaOutline)
            px(14, 2, 1, 2, SepiaOutline)
            px(2, 4, 3, 10, stoneMain)
            px(11, 4, 3, 10, stoneMain)
            px(2, 4, 1, 10, stoneDark)
            px(13, 4, 1, 10, stoneDark)
            px(1, 4, 1, 10, SepiaOutline)
            px(14, 4, 1, 10, SepiaOutline)
            val runeCol = if (isPortalUnlocked) KairoSky else Color(0xFF6B7785)
            px(3, 6, 1, 2, runeCol)
            px(3, 10, 1, 2, runeCol)
            px(12, 6, 1, 2, runeCol)
            px(12, 10, 1, 2, runeCol)
            px(1, 14, 14, 2, stoneDark)
            px(2, 14, 12, 1, goldAccent)
            px(0, 14, 1, 2, SepiaOutline)
            px(15, 14, 1, 2, SepiaOutline)

            val vortexCenter = Offset(screenCenter.x, oy + 9f * cell)
            val vortexRx = 3.2f * cell
            val vortexRy = 4.6f * cell

            if (isPortalUnlocked) {
                drawOval(Color(0xFF1E5F8A), Offset(vortexCenter.x - vortexRx, vortexCenter.y - vortexRy), Size(vortexRx * 2f, vortexRy * 2f))
                val pulse = 0.84f + 0.14f * sin(animPhase * 2.4f)
                drawOval(KairoSky.copy(alpha = 0.88f), Offset(vortexCenter.x - vortexRx * pulse, vortexCenter.y - vortexRy * pulse), Size(vortexRx * 2f * pulse, vortexRy * 2f * pulse))
                val innerPulse = 0.54f + 0.14f * cos(animPhase * 3.1f)
                drawOval(KairoGoldBright.copy(alpha = 0.85f), Offset(vortexCenter.x - vortexRx * innerPulse, vortexCenter.y - vortexRy * innerPulse), Size(vortexRx * 2f * innerPulse, vortexRy * 2f * innerPulse))
                drawCircle(Color.White.copy(alpha = 0.92f), cell * (1.0f + 0.25f * sin(animPhase * 4f)), vortexCenter)
                for (m in 0 until 6) {
                    val ang = animPhase * 2.0f + m * 1.047f
                    val mx = vortexCenter.x + cos(ang) * (vortexRx * 1.35f)
                    val my = vortexCenter.y + sin(ang) * (vortexRy * 1.05f)
                    val moteCol = if (m % 2 == 0) KairoGoldBright else Color(0xFFA8F5FF)
                    drawCircle(moteCol, cell * 0.55f, Offset(mx, my))
                }
            } else {
                drawOval(Color(0xFF4F5D6B).copy(alpha = 0.86f), Offset(vortexCenter.x - vortexRx, vortexCenter.y - vortexRy), Size(vortexRx * 2f, vortexRy * 2f))
                drawLine(KairoGold.copy(alpha = 0.72f), Offset(ox + 5f * cell, oy + 5.2f * cell), Offset(ox + 11f * cell, oy + 12.6f * cell), 3.5f)
                drawLine(KairoGold.copy(alpha = 0.72f), Offset(ox + 11f * cell, oy + 5.2f * cell), Offset(ox + 5f * cell, oy + 12.6f * cell), 3.5f)
                px(7, 7, 2, 2, SepiaOutline)
                px(7, 8, 2, 1, Color(0xFF4F5D6B))
                px(6, 9, 4, 3, KairoGold)
                px(7, 10, 2, 1, SepiaOutline)
                drawRect(SepiaOutline, Offset(ox + 6f * cell, oy + 9f * cell), Size(4f * cell, 3f * cell), style = Stroke(2.2f))
            }
        }
        WorldEntityKind.PLAY_BREAK -> {
            val cell = baseSize / 16f
            val ox = c.x - baseSize * 0.5f
            val oy = c.y - baseSize * 0.62f
            fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, col: Color) {
                drawRect(col, Offset(ox + x * cell, oy + y * cell), Size(w * cell + 0.6f, h * cell + 0.6f))
            }
            px(2, 4, 12, 3, Color(0xFFE06D53))
            px(4, 4, 3, 3, KairoGoldBright)
            px(10, 4, 3, 3, KairoGoldBright)
            px(1, 4, 1, 3, SepiaOutline)
            px(14, 4, 1, 3, SepiaOutline)
            px(2, 3, 12, 1, SepiaOutline)
            px(3, 7, 2, 7, LeatherWarm)
            px(11, 7, 2, 7, LeatherWarm)
            px(3, 10, 10, 4, TunicIvory)
            px(3, 10, 10, 1, SepiaOutline)
            // Tiny sunflower planter & balloons showing Garden + Pet Play Hub!
            px(5, 8, 2, 2, Color(0xFF53A867))
            px(6, 7, 2, 2, KairoGoldBright)
            val balloonFloat = (sin(animPhase * 1.4f) * 1.1f).toInt()
            px(3, 1 + balloonFloat, 2, 2, Color(0xFFDE7A92))
            px(7, 0 - balloonFloat, 2, 2, KairoGoldBright)
            px(11, 1 + balloonFloat, 2, 2, KairoTeal)
        }
    }
}

/**
 * High-detail 24x24 Nusantara Role NPC renderer.
 * STRICT RULE: Hijabi female NPCs (Bu Ani, Bu Sari, Kak Rani, Prof. Tara) are 100% FACELESS!
 */
private fun DrawScope.drawDetailed24NpcSprite(
    entity: WorldEntitySpec,
    c: Offset,
    baseSize: Float,
    animPhase: Float,
    alpha: Float,
    isOnCooldown: Boolean
) {
    val cell = baseSize / 24f
    val ox = c.x - baseSize * 0.5f
    val oy = c.y - baseSize * 0.64f
    fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, col: Color) {
        drawRect(col.copy(alpha = col.alpha * alpha), Offset(ox + x * cell, oy + y * cell), Size(w * cell + 0.5f, h * cell + 0.5f))
    }

    if (entity.isHijabFacelessNpc) {
        // 24x24 Strictly FACELESS Layered Hijabi Mentor NPC
        px(7, 1, 10, 1, SepiaOutline)
        px(5, 2, 14, 11, entity.hijabTint)
        px(8, 2, 5, 1, Color.White.copy(alpha = 0.28f))
        px(4, 4, 1, 9, SepiaOutline)
        px(19, 4, 1, 9, SepiaOutline)
        // Inner trim & STRICTLY FACELESS warm peach oval (zero eyes/nose/mouth!)
        px(7, 4, 10, 1, TunicIvory)
        px(6, 5, 1, 6, TunicIvory)
        px(17, 5, 1, 6, TunicIvory)
        px(7, 5, 10, 6, SkinWarmPeach)
        px(7, 5, 10, 1, SkinWarmShadow)
        // Flowing shawl + Nusantara kebaya/robe
        px(4, 12, 16, 3, entity.hijabTint)
        px(6, 14, 12, 1, TunicIvory)
        px(5, 15, 14, 6, entity.outfitTint)
        px(8, 15, 8, 3, TunicIvory)
        px(7, 18, 10, 1, KairoGold)
        px(4, 15, 1, 6, SepiaOutline)
        px(19, 15, 1, 6, SepiaOutline)
        // Role prop on side (basket / kue tray / scroll / star-lens)
        when (entity.id) {
            "k1_npc2" -> { px(18, 16, 4, 3, LeatherWarm); px(19, 15, 2, 1, Color(0xFF53A867)) } // garden basket
            "k2_npc1" -> { px(18, 16, 4, 2, KairoGoldBright); px(19, 15, 2, 1, Color(0xFFDE7A92)) } // kue tray
            "k4_npc2" -> { px(18, 14, 3, 5, TunicIvory); px(18, 14, 3, 1, KairoGold) } // fraction scroll
            else -> { px(18, 14, 3, 3, KairoSky); px(19, 15, 1, 1, KairoGoldBright) } // astronomy lens
        }
        px(7, 21, 3, 2, SepiaOutline)
        px(14, 21, 3, 2, SepiaOutline)
    } else {
        // 24x24 Male Villager / Captain / Scholar NPC with role headgear!
        when (entity.id) {
            "k1_npc1" -> {
                // Pak Tani wearing wide conical woven Caping farmer hat!
                px(9, 0, 6, 1, SepiaOutline)
                px(6, 1, 12, 2, Color(0xFFE0BC7A))
                px(3, 3, 18, 2, Color(0xFFC9A05B))
                px(2, 4, 20, 1, SepiaOutline)
            }
            "k3_npc1" -> {
                // Kapten Bagas wearing Navy Captain Hat with gold anchor emblem!
                px(5, 1, 14, 3, Color(0xFF2B4366))
                px(10, 2, 4, 1, KairoGoldBright)
                px(4, 4, 16, 1, SepiaOutline)
            }
            "k2_npc2" -> {
                // Pak Pedagang wearing classic dark Nusantara Peci!
                px(6, 2, 12, 3, SepiaOutline)
                px(7, 2, 10, 1, Color(0xFF6B4F3B))
            }
            else -> {
                // Scholar / Sailor / Commander cap
                px(6, 2, 12, 3, entity.hijabTint)
                px(8, 2, 8, 1, KairoGoldBright)
                px(5, 4, 14, 1, SepiaOutline)
            }
        }
        // Face & friendly eyes
        px(7, 5, 10, 6, SkinWarmPeach)
        px(6, 5, 1, 6, SepiaOutline)
        px(17, 5, 1, 6, SepiaOutline)
        px(9, 7, 2, 2, SepiaOutline)
        px(13, 7, 2, 2, SepiaOutline)
        px(9, 7, 1, 1, Color.White)
        px(13, 7, 1, 1, Color.White)
        // Role outfit + golden sash
        px(5, 11, 14, 10, entity.outfitTint)
        px(8, 11, 8, 2, TunicIvory)
        px(6, 16, 12, 1, KairoGold)
        px(4, 11, 1, 10, SepiaOutline)
        px(19, 11, 1, 10, SepiaOutline)
        px(7, 21, 3, 2, SepiaOutline)
        px(14, 21, 3, 2, SepiaOutline)
    }

    // Floating Quest exclamation gem when ready
    if (!isOnCooldown) {
        val markBob = sin(animPhase * 1.8f) * cell * 1.1f
        drawCircle(KairoGoldBright, cell * 2.1f, Offset(c.x, oy - cell * 2.3f + markBob))
        drawCircle(SepiaOutline, cell * 2.1f, Offset(c.x, oy - cell * 2.3f + markBob), style = Stroke(2.2f))
        drawRect(SepiaOutline, Offset(c.x - cell * 0.42f, oy - cell * 3.4f + markBob), Size(cell * 0.84f, cell * 1.45f))
        drawRect(SepiaOutline, Offset(c.x - cell * 0.42f, oy - cell * 1.55f + markBob), Size(cell * 0.84f, cell * 0.65f))
    }
}

@Composable
fun NaraPortraitSprite(
    hijab: HijabOption,
    accessoryId: String,
    emoticon: RpgEmoticon = RpgEmoticon.NONE,
    size: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "syaafi_portrait")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "syaafi_phase"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            drawNaraPixelSprite(
                center = Offset(this.size.width * 0.5f, this.size.height * 0.62f),
                spriteSize = this.size.minDimension * 0.90f,
                hijab = hijab,
                accessoryId = accessoryId,
                walkPhase = phase,
                isMoving = false,
                facingRight = true
            )
        }
        if (emoticon != RpgEmoticon.NONE) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-4).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CreamCard)
                    .border(2.dp, SepiaOutline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(text = emoticon.symbol, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun PetPortraitSprite(
    pet: PetOption,
    size: Dp = 64.dp,
    growthStage: PetGrowthStage = PetGrowthStage.KECIL,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "pet_portrait")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "pet_phase"
    )
    Canvas(modifier = modifier.size(size)) {
        drawPetPixelSprite(
            center = Offset(this.size.width * 0.5f, this.size.height * 0.58f),
            spriteSize = this.size.minDimension * 0.80f,
            pet = pet,
            animPhase = phase,
            growthStage = growthStage
        )
    }
}

@Composable
fun KairoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CreamCard,
    borderColor: Color = SepiaOutline,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(2.5.dp, borderColor),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .drawBehind {
                    val bevelPx = 4.dp.toPx()
                    drawRect(
                        color = Color.White.copy(alpha = 0.45f),
                        topLeft = Offset.Zero,
                        size = Size(size.width, bevelPx)
                    )
                    drawRect(
                        color = SepiaOutline.copy(alpha = 0.12f),
                        topLeft = Offset(0f, size.height - bevelPx),
                        size = Size(size.width, bevelPx)
                    )
                }
                .padding(14.dp),
            content = content
        )
    }
}

@Composable
fun KairoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = KairoTeal,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val bg = if (enabled) containerColor else Color(0xFFC4B7A6)
    val mod = if (testTag.isNotEmpty()) modifier.testTag(testTag) else modifier
    Surface(
        modifier = mod
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = bg,
        border = BorderStroke(2.5.dp, SepiaOutline),
        shadowElevation = if (enabled) 4.dp else 0.dp
    ) {
        Box(
            modifier = Modifier
                .drawBehind {
                    if (enabled) {
                        val bevelPx = 4.dp.toPx()
                        drawRect(
                            color = Color.White.copy(alpha = 0.28f),
                            topLeft = Offset.Zero,
                            size = Size(size.width, bevelPx)
                        )
                        drawRect(
                            color = SepiaOutline.copy(alpha = 0.22f),
                            topLeft = Offset(0f, size.height - bevelPx),
                            size = Size(size.width, bevelPx)
                        )
                    }
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
