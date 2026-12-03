package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.WorldEntitySpec
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldBright
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.LeatherWarm
import com.example.ui.theme.SepiaOutline
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws all 18 unique thematic Monster Kabut sprites (k1_m1..k6_m3) with dramatically distinct
 * organic & fantasy silhouettes (wings, claws, tentacles, fins, antlers, floating parts, tails)
 * — NOT palette swaps! Shared across both World Map and Battle Duel Stage.
 */
fun DrawScope.drawThematicMonsterSprite(
    entity: WorldEntitySpec,
    center: Offset,
    baseSize: Float,
    animPhase: Float,
    alpha: Float
) {
    val cell = baseSize / 16f
    val ox = center.x - baseSize * 0.5f
    val oy = center.y - baseSize * 0.58f
    val dark = SepiaOutline.copy(alpha = alpha)

    fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, col: Color) {
        drawRect(
            color = col.copy(alpha = col.alpha * alpha),
            topLeft = Offset(ox + x * cell, oy + y * cell),
            size = Size(w * cell + 0.55f, h * cell + 0.55f)
        )
    }

    when (entity.id) {
        // K1_M1: Monster Kabut Biji — Round sprouting acorn spirit with tall bouncing twin leaves & tiny root legs!
        "k1_m1" -> {
            val wave = sin(animPhase * 3.0f) * cell * 0.9f
            // Tall twin curved sprout leaves
            drawOval(Color(0xFF53A867).copy(alpha = alpha), Offset(ox + 2.5f * cell, oy + 0.5f * cell + wave), Size(4.8f * cell, 2.6f * cell))
            drawOval(dark, Offset(ox + 2.5f * cell, oy + 0.5f * cell + wave), Size(4.8f * cell, 2.6f * cell), style = Stroke(2.2f))
            drawOval(Color(0xFF7AD66E).copy(alpha = alpha), Offset(ox + 8.7f * cell, oy + 0.5f * cell - wave), Size(4.8f * cell, 2.6f * cell))
            drawOval(dark, Offset(ox + 8.7f * cell, oy + 0.5f * cell - wave), Size(4.8f * cell, 2.6f * cell), style = Stroke(2.2f))
            // Acorn woven beret cap
            drawArc(LeatherWarm.copy(alpha = alpha), 180f, 180f, true, Offset(ox + 2.5f * cell, oy + 3f * cell), Size(11f * cell, 6.5f * cell))
            drawArc(dark, 180f, 180f, true, Offset(ox + 2.5f * cell, oy + 3f * cell), Size(11f * cell, 6.5f * cell), style = Stroke(2.5f))
            // Plump tapered acorn seed body
            val seedBody = Path().apply {
                moveTo(ox + 3.2f * cell, oy + 6.3f * cell)
                lineTo(ox + 12.8f * cell, oy + 6.3f * cell)
                quadraticTo(ox + 12.2f * cell, oy + 12.8f * cell, ox + 8f * cell, oy + 14.4f * cell)
                quadraticTo(ox + 3.8f * cell, oy + 12.8f * cell, ox + 3.2f * cell, oy + 6.3f * cell)
                close()
            }
            drawPath(seedBody, Color(0xFF9AC96B).copy(alpha = alpha))
            drawPath(seedBody, dark, style = Stroke(2.8f))
            // Big sparkly eyes + rosy blush
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.15f, Offset(ox + 6f * cell, oy + 9.2f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.15f, Offset(ox + 10f * cell, oy + 9.2f * cell))
            drawCircle(dark, cell * 0.6f, Offset(ox + 6.2f * cell, oy + 9.3f * cell))
            drawCircle(dark, cell * 0.6f, Offset(ox + 9.8f * cell, oy + 9.3f * cell))
            drawCircle(KairoCoral.copy(alpha = alpha * 0.7f), cell * 0.55f, Offset(ox + 4.4f * cell, oy + 10.6f * cell))
            drawCircle(KairoCoral.copy(alpha = alpha * 0.7f), cell * 0.55f, Offset(ox + 11.6f * cell, oy + 10.6f * cell))
        }

        // K1_M2: Monster Kabut Sepuluh — Floating Ten-Frame magic butterfly-golem with 10 glowing bead orbs!
        "k1_m2" -> {
            val flap = sin(animPhase * 4.5f) * cell * 1.1f
            // Wide pastel butterfly wings on sides
            drawOval(Color(0xFF7BE8D0).copy(alpha = alpha * 0.85f), Offset(ox - 0.5f * cell, oy + 4f * cell + flap), Size(4.2f * cell, 5.5f * cell))
            drawOval(dark, Offset(ox - 0.5f * cell, oy + 4f * cell + flap), Size(4.2f * cell, 5.5f * cell), style = Stroke(2.2f))
            drawOval(Color(0xFF7BE8D0).copy(alpha = alpha * 0.85f), Offset(ox + 12.3f * cell, oy + 4f * cell + flap), Size(4.2f * cell, 5.5f * cell))
            drawOval(dark, Offset(ox + 12.3f * cell, oy + 4f * cell + flap), Size(4.2f * cell, 5.5f * cell), style = Stroke(2.2f))
            // Rounded Ten-Frame tablet body
            drawRoundRect(Color(0xFF4CA88B).copy(alpha = alpha), Offset(ox + 2.8f * cell, oy + 2.8f * cell), Size(10.4f * cell, 10.2f * cell), CornerRadius(cell * 2f, cell * 2f))
            drawRoundRect(dark, Offset(ox + 2.8f * cell, oy + 2.8f * cell), Size(10.4f * cell, 10.2f * cell), CornerRadius(cell * 2f, cell * 2f), style = Stroke(2.8f))
            drawRoundRect(Color(0xFFFFF8E8).copy(alpha = alpha), Offset(ox + 3.8f * cell, oy + 3.8f * cell), Size(8.4f * cell, 8.2f * cell), CornerRadius(cell * 1.2f, cell * 1.2f))
            // 10 crisp colorful beads (2 rows of 5)
            for (c in 0 until 5) {
                drawCircle(KairoTeal.copy(alpha = alpha), cell * 0.55f, Offset(ox + (4.8f + c * 1.6f) * cell, oy + 5.2f * cell))
                drawCircle(KairoGold.copy(alpha = alpha), cell * 0.55f, Offset(ox + (4.8f + c * 1.6f) * cell, oy + 10.8f * cell))
            }
            // Cheerful eyes in center
            px(5, 7, 2, 2, dark)
            px(9, 7, 2, 2, dark)
            px(5, 7, 1, 1, Color.White)
            px(9, 7, 1, 1, Color.White)
        }

        // K1_M3: Monster Kabut Daun — Swirling green leaf-tornado djinn with orbiting leaves & pointed tail!
        "k1_m3" -> {
            val swirl = sin(animPhase * 3.5f) * cell * 1.1f
            // Tapered swirling tornado tail
            val cone = Path().apply {
                moveTo(ox + 2.5f * cell, oy + 4.5f * cell)
                lineTo(ox + 13.5f * cell, oy + 4.5f * cell)
                quadraticTo(ox + 11.5f * cell, oy + 10.5f * cell, ox + 8f * cell + swirl, oy + 15f * cell)
                quadraticTo(ox + 4.5f * cell, oy + 10.5f * cell, ox + 2.5f * cell, oy + 4.5f * cell)
                close()
            }
            drawPath(cone, Color(0xFF66B35B).copy(alpha = alpha))
            drawPath(cone, dark, style = Stroke(2.8f))
            // Leafy mohawk crest on head
            drawOval(Color(0xFF9AD97C).copy(alpha = alpha), Offset(ox + 4.2f * cell, oy + 1.2f * cell), Size(7.6f * cell, 3.8f * cell))
            drawOval(dark, Offset(ox + 4.2f * cell, oy + 1.2f * cell), Size(7.6f * cell, 3.8f * cell), style = Stroke(2.4f))
            // Orbiting crisp leaves
            val lx = center.x + cos(animPhase * 2.4f) * baseSize * 0.44f
            val ly = center.y + sin(animPhase * 2.4f) * baseSize * 0.18f
            drawOval(Color(0xFFC2ED9D).copy(alpha = alpha), Offset(lx - cell * 1.4f, ly - cell * 0.7f), Size(cell * 2.8f, cell * 1.4f))
            drawOval(dark, Offset(lx - cell * 1.4f, ly - cell * 0.7f), Size(cell * 2.8f, cell * 1.4f), style = Stroke(1.8f))
            // Mischievous gleaming eyes
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(ox + 6f * cell, oy + 6.8f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(ox + 10f * cell, oy + 6.8f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 6.2f * cell, oy + 6.9f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 9.8f * cell, oy + 6.9f * cell))
        }

        // K2_M1: Monster Kabut Koin — Winged Golden Coin Bat-Sprite with fluttering feathered wings & halo!
        "k2_m1" -> {
            val flap = sin(animPhase * 5.0f) * cell * 1.6f
            // Curved feathered wings
            val leftWing = Path().apply {
                moveTo(ox + 3.5f * cell, oy + 7.5f * cell)
                lineTo(ox - 1.2f * cell, oy + 3.8f * cell + flap)
                lineTo(ox + 0.4f * cell, oy + 9.8f * cell + flap * 0.5f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(ox + 12.5f * cell, oy + 7.5f * cell)
                lineTo(ox + 17.2f * cell, oy + 3.8f * cell + flap)
                lineTo(ox + 15.6f * cell, oy + 9.8f * cell + flap * 0.5f)
                close()
            }
            drawPath(leftWing, Color(0xFFFFF8E6).copy(alpha = alpha))
            drawPath(leftWing, dark, style = Stroke(2.4f))
            drawPath(rightWing, Color(0xFFFFF8E6).copy(alpha = alpha))
            drawPath(rightWing, dark, style = Stroke(2.4f))
            // Gleaming circular medallion coin body
            drawCircle(KairoGold.copy(alpha = alpha), cell * 5.0f, center)
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 3.9f, center)
            drawCircle(dark, cell * 5.0f, center, style = Stroke(2.8f))
            drawCircle(Color.White.copy(alpha = alpha * 0.55f), cell * 1.3f, Offset(center.x - cell * 1.8f, center.y - cell * 2.0f))
            // Eyes + cheeky grin
            px(5, 7, 2, 2, dark)
            px(9, 7, 2, 2, dark)
            px(5, 7, 1, 1, Color.White)
            px(9, 7, 1, 1, Color.White)
            drawArc(dark, 15f, 150f, false, Offset(ox + 6.2f * cell, oy + 9.2f * cell), Size(3.6f * cell, 2.2f * cell), style = Stroke(2.5f))
        }

        // K2_M2: Monster Kabut Gula — Swirled Pink Cupcake / Cotton-Candy Slime with cherry-on-top!
        "k2_m2" -> {
            // Fluffy layered cotton-candy cloud puffs
            drawCircle(Color(0xFFFFD6DF).copy(alpha = alpha), cell * 3.4f, Offset(ox + 8f * cell, oy + 5.2f * cell))
            drawCircle(Color(0xFFF7A8BA).copy(alpha = alpha), cell * 3.8f, Offset(ox + 5.2f * cell, oy + 8.5f * cell))
            drawCircle(Color(0xFFF7A8BA).copy(alpha = alpha), cell * 3.8f, Offset(ox + 10.8f * cell, oy + 8.5f * cell))
            drawRoundRect(Color(0xFFF7A8BA).copy(alpha = alpha), Offset(ox + 2.5f * cell, oy + 7.5f * cell), Size(11f * cell, 4.8f * cell), CornerRadius(cell * 2f, cell * 2f))
            // Striped golden cupcake wrapper base!
            val cup = Path().apply {
                moveTo(ox + 3.2f * cell, oy + 11.2f * cell)
                lineTo(ox + 12.8f * cell, oy + 11.2f * cell)
                lineTo(ox + 11.4f * cell, oy + 14.8f * cell)
                lineTo(ox + 4.6f * cell, oy + 14.8f * cell)
                close()
            }
            drawPath(cup, Color(0xFFE8A458).copy(alpha = alpha))
            drawPath(cup, dark, style = Stroke(2.6f))
            // Glossy cherry & sprinkle on top!
            drawCircle(KairoCoral.copy(alpha = alpha), cell * 1.5f, Offset(ox + 8f * cell, oy + 2.2f * cell))
            drawCircle(dark, cell * 1.5f, Offset(ox + 8f * cell, oy + 2.2f * cell), style = Stroke(2.2f))
            // Kawaii eyes
            drawCircle(dark, cell * 0.85f, Offset(ox + 6.2f * cell, oy + 8.4f * cell))
            drawCircle(dark, cell * 0.85f, Offset(ox + 9.8f * cell, oy + 8.4f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 0.35f, Offset(ox + 5.9f * cell, oy + 8.1f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 0.35f, Offset(ox + 9.5f * cell, oy + 8.1f * cell))
        }

        // K2_M3: Monster Kabut Keranjang — Living woven bamboo market basket mimic with snapping lid & stubby legs!
        "k2_m3" -> {
            val lidJump = sin(animPhase * 4f).coerceAtLeast(0f) * cell * 1.4f
            // Hopping woven bamboo dome lid
            drawArc(Color(0xFFD6A15C).copy(alpha = alpha), 180f, 180f, true, Offset(ox + 2f * cell, oy + 1.5f * cell - lidJump), Size(12f * cell, 6f * cell))
            drawArc(dark, 180f, 180f, true, Offset(ox + 2f * cell, oy + 1.5f * cell - lidJump), Size(12f * cell, 6f * cell), style = Stroke(2.6f))
            // Shadowy open mouth gap with gleaming amber eyes peeking out!
            drawRect(dark, Offset(ox + 2.6f * cell, oy + 4.8f * cell), Size(10.8f * cell, 3.4f * cell))
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.0f, Offset(ox + 5.8f * cell, oy + 6.5f * cell))
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.0f, Offset(ox + 10.2f * cell, oy + 6.5f * cell))
            // Tapered woven basket belly
            val basket = Path().apply {
                moveTo(ox + 2.2f * cell, oy + 8.0f * cell)
                lineTo(ox + 13.8f * cell, oy + 8.0f * cell)
                lineTo(ox + 12.2f * cell, oy + 13.8f * cell)
                lineTo(ox + 3.8f * cell, oy + 13.8f * cell)
                close()
            }
            drawPath(basket, Color(0xFFC98F47).copy(alpha = alpha))
            drawPath(basket, dark, style = Stroke(2.8f))
            // Woven criss-cross stripes + cute feet
            px(4, 9, 2, 1, Color(0xFFEED099))
            px(8, 9, 2, 1, Color(0xFFEED099))
            px(6, 11, 2, 1, Color(0xFFEED099))
            px(10, 11, 2, 1, Color(0xFFEED099))
            px(4, 14, 2, 2, dark)
            px(10, 14, 2, 2, dark)
        }

        // K3_M1: Monster Kabut Ombak — Curling Tsunami Shark-Wave Spirit with dorsal crest & foam tail!
        "k3_m1" -> {
            val surge = sin(animPhase * 3.5f) * cell * 0.7f
            val waveBody = Path().apply {
                moveTo(ox + 1.5f * cell, oy + 13.5f * cell)
                quadraticTo(ox + 1.2f * cell, oy + 3.2f * cell, ox + 9.2f * cell, oy + 1.5f * cell + surge)
                quadraticTo(ox + 6.8f * cell, oy + 4.4f * cell, ox + 11.8f * cell, oy + 5.2f * cell)
                quadraticTo(ox + 14.8f * cell, oy + 8.0f * cell, ox + 14.5f * cell, oy + 13.5f * cell)
                close()
            }
            drawPath(waveBody, KairoSky.copy(alpha = alpha))
            drawPath(waveBody, dark, style = Stroke(2.8f))
            // Foamy white curl highlight & bottom spray bubbles
            drawCircle(Color.White.copy(alpha = alpha * 0.92f), cell * 1.4f, Offset(ox + 3.5f * cell, oy + 13.2f * cell))
            drawCircle(Color.White.copy(alpha = alpha * 0.92f), cell * 1.6f, Offset(ox + 8.0f * cell, oy + 13.5f * cell))
            drawCircle(Color.White.copy(alpha = alpha * 0.92f), cell * 1.4f, Offset(ox + 12.5f * cell, oy + 13.2f * cell))
            drawCircle(Color.White.copy(alpha = alpha * 0.85f), cell * 1.2f, Offset(ox + 8.2f * cell, oy + 2.8f * cell + surge))
            // Sharp determined sea-spirit eyes
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.15f, Offset(ox + 6.4f * cell, oy + 8.4f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.15f, Offset(ox + 10.2f * cell, oy + 8.4f * cell))
            drawCircle(dark, cell * 0.6f, Offset(ox + 6.6f * cell, oy + 8.5f * cell))
            drawCircle(dark, cell * 0.6f, Offset(ox + 10.0f * cell, oy + 8.5f * cell))
        }

        // K3_M2: Monster Kabut Karang — Armored Reef Crab with tall snapping coral pincers & sideways legs!
        "k3_m2" -> {
            val pinch = sin(animPhase * 4.5f) * cell * 0.9f
            // Giant snapping coral pincers held high!
            drawCircle(KairoCoral.copy(alpha = alpha), cell * 2.2f, Offset(ox + 2.4f * cell, oy + 4.2f * cell + pinch))
            drawCircle(dark, cell * 2.2f, Offset(ox + 2.4f * cell, oy + 4.2f * cell + pinch), style = Stroke(2.5f))
            drawCircle(KairoCoral.copy(alpha = alpha), cell * 2.2f, Offset(ox + 13.6f * cell, oy + 4.2f * cell - pinch))
            drawCircle(dark, cell * 2.2f, Offset(ox + 13.6f * cell, oy + 4.2f * cell - pinch), style = Stroke(2.5f))
            // Spiky staghorn coral antlers on shell
            drawLine(Color(0xFFF28B7E).copy(alpha = alpha), Offset(ox + 6f * cell, oy + 5.5f * cell), Offset(ox + 5f * cell, oy + 2f * cell), 5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFF28B7E).copy(alpha = alpha), Offset(ox + 10f * cell, oy + 5.5f * cell), Offset(ox + 11f * cell, oy + 2f * cell), 5f, cap = StrokeCap.Round)
            // Wide oval turquoise-coral crab carapace
            drawOval(Color(0xFF3A9E9C).copy(alpha = alpha), Offset(ox + 2.4f * cell, oy + 5.2f * cell), Size(11.2f * cell, 7.6f * cell))
            drawOval(dark, Offset(ox + 2.4f * cell, oy + 5.2f * cell), Size(11.2f * cell, 7.6f * cell), style = Stroke(2.8f))
            // Stalk eyes + 6 scuttling legs
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(ox + 6.2f * cell, oy + 8.6f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(ox + 9.8f * cell, oy + 8.6f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 6.3f * cell, oy + 8.7f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 9.7f * cell, oy + 8.7f * cell))
            for (leg in listOf(3.2f, 5.5f, 10.5f, 12.8f)) {
                drawLine(dark, Offset(ox + leg * cell, oy + 12.2f * cell), Offset(ox + (leg + if (leg < 8f) -1f else 1f) * cell, oy + 15f * cell), 3.2f, cap = StrokeCap.Round)
            }
        }

        // K3_M3: Monster Kabut Buih — Iridescent Sea-Foam Jellyfish with translucent dome & swaying tentacles!
        "k3_m3" -> {
            // 4 swaying translucent jellyfish tentacles
            for (tIdx in 0..3) {
                val tx = ox + (4.2f + tIdx * 2.5f) * cell
                val sway = sin(animPhase * 3.5f + tIdx * 1.2f) * cell * 1.1f
                drawLine(Color(0xFF7FD9E3).copy(alpha = alpha * 0.9f), Offset(tx, oy + 9.2f * cell), Offset(tx + sway, oy + 15.2f * cell), 4.2f, cap = StrokeCap.Round)
            }
            // Luminous pearl jellyfish bell dome
            drawArc(Color(0xFFC8F7FF).copy(alpha = alpha * 0.95f), 180f, 180f, true, Offset(ox + 2f * cell, oy + 1.5f * cell), Size(12f * cell, 14f * cell))
            drawArc(dark, 180f, 180f, true, Offset(ox + 2f * cell, oy + 1.5f * cell), Size(12f * cell, 14f * cell), style = Stroke(2.6f))
            // Pearl shine & cute eyes
            drawCircle(Color.White.copy(alpha = alpha * 0.85f), cell * 1.3f, Offset(ox + 5.2f * cell, oy + 4.4f * cell))
            drawCircle(dark, cell * 0.8f, Offset(ox + 6.2f * cell, oy + 6.8f * cell))
            drawCircle(dark, cell * 0.8f, Offset(ox + 9.8f * cell, oy + 6.8f * cell))
        }

        // K4_M1: Monster Kabut Batu — Jagged Emerald Crystal-Spined Rock Golem with floating boulder fists!
        "k4_m1" -> {
            val punch = sin(animPhase * 3.2f) * cell * 0.9f
            // Sharp turquoise crystal spikes jutting from back/crown
            val spike1 = Path().apply {
                moveTo(ox + 6.5f * cell, oy + 4.5f * cell)
                lineTo(ox + 8.0f * cell, oy + 0.4f * cell)
                lineTo(ox + 9.8f * cell, oy + 4.5f * cell)
                close()
            }
            val spike2 = Path().apply {
                moveTo(ox + 9.6f * cell, oy + 5.2f * cell)
                lineTo(ox + 12.2f * cell, oy + 1.8f * cell)
                lineTo(ox + 12.6f * cell, oy + 5.8f * cell)
                close()
            }
            drawPath(spike1, KairoTeal.copy(alpha = alpha))
            drawPath(spike1, dark, style = Stroke(2.4f))
            drawPath(spike2, Color(0xFF66FFE0).copy(alpha = alpha))
            drawPath(spike2, dark, style = Stroke(2.2f))
            // Hexagonal faceted boulder torso
            val rock = Path().apply {
                moveTo(ox + 4.5f * cell, oy + 4.2f * cell)
                lineTo(ox + 11.5f * cell, oy + 4.2f * cell)
                lineTo(ox + 13.2f * cell, oy + 8.5f * cell)
                lineTo(ox + 11.2f * cell, oy + 13.5f * cell)
                lineTo(ox + 4.8f * cell, oy + 13.5f * cell)
                lineTo(ox + 2.8f * cell, oy + 8.5f * cell)
                close()
            }
            drawPath(rock, Color(0xFF7B8E88).copy(alpha = alpha))
            drawPath(rock, dark, style = Stroke(2.8f))
            // Floating rock fists on sides!
            drawCircle(Color(0xFF647872).copy(alpha = alpha), cell * 1.9f, Offset(ox + 1.2f * cell, oy + 9.5f * cell + punch))
            drawCircle(dark, cell * 1.9f, Offset(ox + 1.2f * cell, oy + 9.5f * cell + punch), style = Stroke(2.4f))
            drawCircle(Color(0xFF647872).copy(alpha = alpha), cell * 1.9f, Offset(ox + 14.8f * cell, oy + 9.5f * cell - punch))
            drawCircle(dark, cell * 1.9f, Offset(ox + 14.8f * cell, oy + 9.5f * cell - punch), style = Stroke(2.4f))
            // Glowing emerald eyes
            px(5, 7, 2, 2, Color(0xFFA8FFE6))
            px(9, 7, 2, 2, Color(0xFFA8FFE6))
        }

        // K4_M2: Monster Kabut Lumut — Wide-capped Spotted Forest Mushroom Imp with bouncing cap & leaf cape!
        "k4_m2" -> {
            val bounce = sin(animPhase * 3.8f) * cell * 0.5f
            // Cream plump mushroom stem + tiny boots
            drawRoundRect(Color(0xFFF6EBD2).copy(alpha = alpha), Offset(ox + 4.6f * cell, oy + 7.5f * cell), Size(6.8f * cell, 6.2f * cell), CornerRadius(cell * 2f, cell * 2f))
            drawRoundRect(dark, Offset(ox + 4.6f * cell, oy + 7.5f * cell), Size(6.8f * cell, 6.2f * cell), CornerRadius(cell * 2f, cell * 2f), style = Stroke(2.6f))
            // Oversized wide mushroom umbrella cap!
            drawArc(Color(0xFF439E67).copy(alpha = alpha), 180f, 180f, true, Offset(ox + 0.8f * cell, oy + 1.4f * cell + bounce), Size(14.4f * cell, 13.5f * cell))
            drawArc(dark, 180f, 180f, true, Offset(ox + 0.8f * cell, oy + 1.4f * cell + bounce), Size(14.4f * cell, 13.5f * cell), style = Stroke(2.8f))
            // Bright golden-cream mushroom spots
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.2f, Offset(ox + 4.5f * cell, oy + 5.2f * cell + bounce))
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.3f, Offset(ox + 11.2f * cell, oy + 5.4f * cell + bounce))
            drawCircle(Color(0xFFFFF8E6).copy(alpha = alpha), cell * 1.0f, Offset(ox + 8.0f * cell, oy + 3.4f * cell + bounce))
            // Cute eyes & stubby feet
            drawCircle(dark, cell * 0.7f, Offset(ox + 6.5f * cell, oy + 10.2f * cell))
            drawCircle(dark, cell * 0.7f, Offset(ox + 9.5f * cell, oy + 10.2f * cell))
            px(5, 14, 2, 1, dark)
            px(9, 14, 2, 1, dark)
        }

        // K4_M3: Monster Kabut Embun — Winged Translucent Teardrop Dew Fairy Spirit!
        "k4_m3" -> {
            val flutter = sin(animPhase * 5.2f) * cell * 1.0f
            // Delicate dragonfly-like dew wings
            drawOval(Color(0xFFC8F7FF).copy(alpha = alpha * 0.8f), Offset(ox + 0.2f * cell, oy + 5.2f * cell + flutter), Size(4.6f * cell, 3.0f * cell))
            drawOval(dark, Offset(ox + 0.2f * cell, oy + 5.2f * cell + flutter), Size(4.6f * cell, 3.0f * cell), style = Stroke(2f))
            drawOval(Color(0xFFC8F7FF).copy(alpha = alpha * 0.8f), Offset(ox + 11.2f * cell, oy + 5.2f * cell + flutter), Size(4.6f * cell, 3.0f * cell))
            drawOval(dark, Offset(ox + 11.2f * cell, oy + 5.2f * cell + flutter), Size(4.6f * cell, 3.0f * cell), style = Stroke(2f))
            // Smooth glossy teardrop body
            val drop = Path().apply {
                moveTo(ox + 8f * cell, oy + 1.0f * cell)
                quadraticTo(ox + 13.8f * cell, oy + 8.8f * cell, ox + 12.2f * cell, oy + 12.6f * cell)
                quadraticTo(ox + 8f * cell, oy + 15.2f * cell, ox + 3.8f * cell, oy + 12.6f * cell)
                quadraticTo(ox + 2.2f * cell, oy + 8.8f * cell, ox + 8f * cell, oy + 1.0f * cell)
                close()
            }
            drawPath(drop, Color(0xFF4BBAD6).copy(alpha = alpha))
            drawPath(drop, dark, style = Stroke(2.8f))
            drawOval(Color.White.copy(alpha = alpha * 0.65f), Offset(ox + 5.4f * cell, oy + 5.5f * cell), Size(1.6f * cell, 3.4f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(ox + 6.4f * cell, oy + 9.8f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(ox + 9.6f * cell, oy + 9.8f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 6.5f * cell, oy + 9.9f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 9.5f * cell, oy + 9.9f * cell))
        }

        // K5_M1: Monster Kabut Pecahan — Floating Split Pie-Chart Astral Spirit with orbiting detached golden wedge!
        "k5_m1" -> {
            val r = baseSize * 0.34f
            val drift = sin(animPhase * 2.8f) * cell * 0.9f
            drawCircle(KairoLavender.copy(alpha = alpha), r, center)
            drawCircle(dark, r, center, style = Stroke(2.8f))
            // Detached floating golden 1/4 fraction slice hovering slightly outward!
            val wedgeOrigin = Offset(center.x + cell * 1.2f + drift * 0.5f, center.y - cell * 1.2f - drift * 0.5f)
            drawArc(
                color = KairoGoldBright.copy(alpha = alpha),
                startAngle = -85f,
                sweepAngle = 80f,
                useCenter = true,
                topLeft = Offset(wedgeOrigin.x - r, wedgeOrigin.y - r),
                size = Size(r * 2f, r * 2f)
            )
            drawArc(
                color = dark,
                startAngle = -85f,
                sweepAngle = 80f,
                useCenter = true,
                topLeft = Offset(wedgeOrigin.x - r, wedgeOrigin.y - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(2.5f)
            )
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(center.x - cell * 1.6f, center.y + cell * 0.6f))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.1f, Offset(center.x + cell * 1.6f, center.y + cell * 0.6f))
            drawCircle(dark, cell * 0.55f, Offset(center.x - cell * 1.5f, center.y + cell * 0.7f))
            drawCircle(dark, cell * 0.55f, Offset(center.x + cell * 1.5f, center.y + cell * 0.7f))
        }

        // K5_M2: Monster Kabut Persen — Starry '%' Crescent Lantern Owl-Wisp with dangling tassel!
        "k5_m2" -> {
            val sway = sin(animPhase * 3.0f) * cell * 0.8f
            drawCircle(KairoGoldBright.copy(alpha = alpha * 0.25f), baseSize * 0.48f, center)
            // Pointed starry witch-lantern hat + tassel
            val hat = Path().apply {
                moveTo(ox + 8f * cell, oy + 0.5f * cell)
                lineTo(ox + 13.5f * cell, oy + 4.5f * cell)
                lineTo(ox + 2.5f * cell, oy + 4.5f * cell)
                close()
            }
            drawPath(hat, Color(0xFF5D488A).copy(alpha = alpha))
            drawPath(hat, dark, style = Stroke(2.5f))
            // Oval glowing lantern torso
            drawOval(Color(0xFF9373C7).copy(alpha = alpha), Offset(ox + 3.2f * cell, oy + 4.2f * cell), Size(9.6f * cell, 8.6f * cell))
            drawOval(dark, Offset(ox + 3.2f * cell, oy + 4.2f * cell), Size(9.6f * cell, 8.6f * cell), style = Stroke(2.8f))
            // Crisp '%' glowing emblem across body
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.0f, Offset(ox + 6.0f * cell, oy + 6.8f * cell))
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.0f, Offset(ox + 10.0f * cell, oy + 10.2f * cell))
            drawLine(Color.White.copy(alpha = alpha), Offset(ox + 10.5f * cell, oy + 6.2f * cell), Offset(ox + 5.5f * cell, oy + 10.8f * cell), 3.4f, cap = StrokeCap.Round)
            // Dangling golden tassel
            drawLine(KairoGoldBright.copy(alpha = alpha), Offset(ox + 8f * cell, oy + 12.8f * cell), Offset(ox + 8f * cell + sway, oy + 15.5f * cell), 3.5f, cap = StrokeCap.Round)
        }

        // K5_M3: Monster Kabut Skala — Saturn-Ringed Diamond Prism Automaton with spinning brass astrolabe!
        "k5_m3" -> {
            // Tilted glowing Saturn astrolabe ring
            drawOval(
                color = KairoGoldBright.copy(alpha = alpha * 0.9f),
                topLeft = Offset(center.x - baseSize * 0.48f, center.y - cell * 1.8f),
                size = Size(baseSize * 0.96f, cell * 3.8f),
                style = Stroke(3.2f)
            )
            // Tall sharp diamond prism body
            val prism = Path().apply {
                moveTo(ox + 8f * cell, oy + 0.8f * cell)
                lineTo(ox + 13.2f * cell, oy + 8.0f * cell)
                lineTo(ox + 8f * cell, oy + 15.2f * cell)
                lineTo(ox + 2.8f * cell, oy + 8.0f * cell)
                close()
            }
            drawPath(prism, Color(0xFF4B68A8).copy(alpha = alpha))
            drawPath(prism, dark, style = Stroke(2.8f))
            // Orbiting star mote along ring
            val mx = center.x + cos(animPhase * 2.5f) * baseSize * 0.46f
            val my = center.y + sin(animPhase * 2.5f) * cell * 1.8f
            drawCircle(Color.White.copy(alpha = alpha), cell * 0.85f, Offset(mx, my))
            // Glowing brass eyes
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 0.95f, Offset(ox + 6.4f * cell, oy + 7.6f * cell))
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 0.95f, Offset(ox + 9.6f * cell, oy + 7.6f * cell))
        }

        // K6_M1: Monster Kabut Suhu — Twin-Winged Fire-and-Ice Dragonling Thermometer Elemental!
        "k6_m1" -> {
            val wingWave = sin(animPhase * 4.5f) * cell * 1.2f
            // Left Flame Wing (Coral-Gold) & Right Frost Wing (Ice-Sky)
            val fireWing = Path().apply {
                moveTo(ox + 3.5f * cell, oy + 8f * cell)
                lineTo(ox - 1f * cell, oy + 3f * cell + wingWave)
                lineTo(ox + 1f * cell, oy + 11f * cell)
                close()
            }
            val iceWing = Path().apply {
                moveTo(ox + 12.5f * cell, oy + 8f * cell)
                lineTo(ox + 17f * cell, oy + 3f * cell - wingWave)
                lineTo(ox + 15f * cell, oy + 11f * cell)
                close()
            }
            drawPath(fireWing, KairoCoral.copy(alpha = alpha))
            drawPath(fireWing, dark, style = Stroke(2.4f))
            drawPath(iceWing, KairoSky.copy(alpha = alpha))
            drawPath(iceWing, dark, style = Stroke(2.4f))
            // Split fire/ice rounded body + twin horns
            drawArc(KairoCoral.copy(alpha = alpha), 90f, 180f, true, Offset(ox + 3.2f * cell, oy + 3.0f * cell), Size(9.6f * cell, 10.6f * cell))
            drawArc(KairoSky.copy(alpha = alpha), -90f, 180f, true, Offset(ox + 3.2f * cell, oy + 3.0f * cell), Size(9.6f * cell, 10.6f * cell))
            drawOval(dark, Offset(ox + 3.2f * cell, oy + 3.0f * cell), Size(9.6f * cell, 10.6f * cell), style = Stroke(2.8f))
            px(5, 1, 2, 2, KairoGoldBright)
            px(9, 1, 2, 2, Color(0xFFD6FAFF))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.05f, Offset(ox + 6.2f * cell, oy + 7.8f * cell))
            drawCircle(Color.White.copy(alpha = alpha), cell * 1.05f, Offset(ox + 9.8f * cell, oy + 7.8f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 6.3f * cell, oy + 7.9f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 9.7f * cell, oy + 7.9f * cell))
        }

        // K6_M2: Monster Kabut Diskon — Flying Royal Price-Tag Kite Phantom with billowing ribbons!
        "k6_m2" -> {
            val sway = sin(animPhase * 3.4f) * cell * 1.3f
            // Waving twin streamer tails
            drawLine(KairoCoral.copy(alpha = alpha), Offset(ox + 6.5f * cell, oy + 11.5f * cell), Offset(ox + 5f * cell + sway, oy + 15.6f * cell), 4.2f, cap = StrokeCap.Round)
            drawLine(KairoGoldBright.copy(alpha = alpha), Offset(ox + 9.5f * cell, oy + 11.5f * cell), Offset(ox + 11f * cell + sway, oy + 15.6f * cell), 4.2f, cap = StrokeCap.Round)
            // Pentagonal royal tag kite silhouette
            val tagBody = Path().apply {
                moveTo(ox + 8f * cell, oy + 1.2f * cell)
                lineTo(ox + 13.2f * cell, oy + 4.8f * cell)
                lineTo(ox + 12.2f * cell, oy + 12.2f * cell)
                lineTo(ox + 3.8f * cell, oy + 12.2f * cell)
                lineTo(ox + 2.8f * cell, oy + 4.8f * cell)
                close()
            }
            drawPath(tagBody, Color(0xFF5D6DA6).copy(alpha = alpha))
            drawPath(tagBody, dark, style = Stroke(2.8f))
            // Golden eyelet ring at top
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.1f, Offset(ox + 8f * cell, oy + 3.6f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 8f * cell, oy + 3.6f * cell))
            // Glowing gold eyes
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.1f, Offset(ox + 6.0f * cell, oy + 8.0f * cell))
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 1.1f, Offset(ox + 10.0f * cell, oy + 8.0f * cell))
        }

        // K6_M3: Monster Kabut Neraca — Animated Twin-Pan Golden Balance-Scale Golem tilting rhythmically!
        else -> {
            val tilt = sin(animPhase * 2.8f) * cell * 1.6f
            // Ornate pedestal & central column
            drawRect(KairoGold.copy(alpha = alpha), Offset(ox + 7f * cell, oy + 3.2f * cell), Size(2f * cell, 9.8f * cell))
            drawRoundRect(dark, Offset(ox + 4.5f * cell, oy + 12.6f * cell), Size(7f * cell, 2.2f * cell), CornerRadius(cell, cell))
            // Tilting golden crossbeam
            val leftEnd = Offset(ox + 2.2f * cell, oy + 5.6f * cell + tilt)
            val rightEnd = Offset(ox + 13.8f * cell, oy + 5.6f * cell - tilt)
            drawLine(KairoGoldBright.copy(alpha = alpha), leftEnd, rightEnd, 5.5f, cap = StrokeCap.Round)
            drawLine(dark, leftEnd, rightEnd, 2f)
            // Hanging left & right balance pans
            drawLine(dark, leftEnd, Offset(leftEnd.x, leftEnd.y + 3.8f * cell), 2.5f)
            drawLine(dark, rightEnd, Offset(rightEnd.x, rightEnd.y + 3.8f * cell), 2.5f)
            drawArc(KairoSky.copy(alpha = alpha), 0f, 180f, true, Offset(leftEnd.x - 2.4f * cell, leftEnd.y + 2.2f * cell), Size(4.8f * cell, 3.6f * cell))
            drawArc(dark, 0f, 180f, true, Offset(leftEnd.x - 2.4f * cell, leftEnd.y + 2.2f * cell), Size(4.8f * cell, 3.6f * cell), style = Stroke(2.2f))
            drawArc(KairoTeal.copy(alpha = alpha), 0f, 180f, true, Offset(rightEnd.x - 2.4f * cell, rightEnd.y + 2.2f * cell), Size(4.8f * cell, 3.6f * cell))
            drawArc(dark, 0f, 180f, true, Offset(rightEnd.x - 2.4f * cell, rightEnd.y + 2.2f * cell), Size(4.8f * cell, 3.6f * cell), style = Stroke(2.2f))
            // Central spirit crystal head with glowing eyes
            drawCircle(KairoGoldBright.copy(alpha = alpha), cell * 2.1f, Offset(ox + 8f * cell, oy + 4.2f * cell))
            drawCircle(dark, cell * 2.1f, Offset(ox + 8f * cell, oy + 4.2f * cell), style = Stroke(2.4f))
            drawCircle(dark, cell * 0.55f, Offset(ox + 7.2f * cell, oy + 4.1f * cell))
            drawCircle(dark, cell * 0.55f, Offset(ox + 8.8f * cell, oy + 4.1f * cell))
        }
    }
}

/**
 * Draws all 6 unique Boss Sakamoto sprites (k1_boss..k6_boss) with iconic Nusantara silhouettes,
 * golden crown aura, and distinct live animations!
 */
fun DrawScope.drawThematicBossSprite(
    entity: WorldEntitySpec,
    center: Offset,
    baseSize: Float,
    animPhase: Float
) {
    val bossSize = baseSize * 1.40f
    val cell = bossSize / 16f
    val ox = center.x - bossSize * 0.5f
    val oy = center.y - bossSize * 0.64f
    val dark = SepiaOutline

    fun px(x: Int, y: Int, w: Int = 1, h: Int = 1, col: Color) {
        drawRect(col, Offset(ox + x * cell, oy + y * cell), Size(w * cell + 0.6f, h * cell + 0.6f))
    }

    // Majestic golden Boss halo & orbiting starlight
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(KairoGoldBright.copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = bossSize * 0.72f
        ),
        radius = bossSize * 0.72f,
        center = center
    )
    for (s in 0..3) {
        val ang = animPhase * 1.3f + s * 1.57f
        val sx = center.x + cos(ang) * bossSize * 0.48f
        val sy = center.y - bossSize * 0.12f + sin(ang) * bossSize * 0.22f
        drawCircle(KairoGoldBright.copy(alpha = 0.85f), cell * 0.62f, Offset(sx, sy))
    }

    when (entity.id) {
        // K1_BOSS: Roh Penjaga Kebun — Ancient Forest Stag-Guardian with leafy antlers & emerald crystal heart
        "k1_boss" -> {
            // Sweeping branch antlers + golden blossom buds
            drawLine(LeatherWarm, Offset(ox + 5f * cell, oy + 3.5f * cell), Offset(ox + 1.5f * cell, oy + 0.6f * cell), 6f, cap = StrokeCap.Round)
            drawLine(LeatherWarm, Offset(ox + 11f * cell, oy + 3.5f * cell), Offset(ox + 14.5f * cell, oy + 0.6f * cell), 6f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF7AD66E), cell * 1.6f, Offset(ox + 1.6f * cell, oy + 1.0f * cell))
            drawCircle(Color(0xFF7AD66E), cell * 1.6f, Offset(ox + 14.4f * cell, oy + 1.0f * cell))
            drawCircle(KairoGoldBright, cell * 1.1f, Offset(ox + 8f * cell, oy + 1.8f * cell))
            // Cloaked mossy guardian torso
            val cloak = Path().apply {
                moveTo(ox + 3.2f * cell, oy + 3.5f * cell)
                lineTo(ox + 12.8f * cell, oy + 3.5f * cell)
                lineTo(ox + 14.4f * cell, oy + 13.6f * cell)
                lineTo(ox + 1.6f * cell, oy + 13.6f * cell)
                close()
            }
            drawPath(cloak, Color(0xFF3E8C54))
            drawPath(cloak, dark, style = Stroke(3.2f))
            drawCircle(KairoGoldBright, cell * 1.15f, Offset(ox + 5.6f * cell, oy + 7.2f * cell))
            drawCircle(KairoGoldBright, cell * 1.15f, Offset(ox + 10.4f * cell, oy + 7.2f * cell))
            // Glowing emerald core
            val gem = Path().apply {
                moveTo(ox + 8f * cell, oy + 8.8f * cell)
                lineTo(ox + 9.6f * cell, oy + 10.8f * cell)
                lineTo(ox + 8f * cell, oy + 12.8f * cell)
                lineTo(ox + 6.4f * cell, oy + 10.8f * cell)
                close()
            }
            drawPath(gem, Color(0xFFA8FFE6))
            drawPath(gem, dark, style = Stroke(2.2f))
        }

        // K2_BOSS: Golem Tepung — Giant Bakery Chef Golem with puffy chef toque & swinging rolling pin
        "k2_boss" -> {
            // Giant puffy chef hat
            drawCircle(Color(0xFFFFFBF2), cell * 2.2f, Offset(ox + 5.8f * cell, oy + 1.8f * cell))
            drawCircle(Color(0xFFFFFBF2), cell * 2.5f, Offset(ox + 8.0f * cell, oy + 1.3f * cell))
            drawCircle(Color(0xFFFFFBF2), cell * 2.2f, Offset(ox + 10.2f * cell, oy + 1.8f * cell))
            drawRect(KairoGoldBright, Offset(ox + 4f * cell, oy + 2.8f * cell), Size(8f * cell, 1.4f * cell))
            drawRect(dark, Offset(ox + 4f * cell, oy + 2.8f * cell), Size(8f * cell, 1.4f * cell), style = Stroke(2.2f))
            // Round chubby dough body
            drawOval(Color(0xFFFFF4DF), Offset(ox + 1.8f * cell, oy + 4.0f * cell), Size(12.4f * cell, 9.6f * cell))
            drawOval(dark, Offset(ox + 1.8f * cell, oy + 4.0f * cell), Size(12.4f * cell, 9.6f * cell), style = Stroke(3.2f))
            // Swinging wooden rolling pin in hand!
            val pinSwing = sin(animPhase * 3.5f) * cell * 1.1f
            drawRoundRect(LeatherWarm, Offset(ox + 13.0f * cell, oy + 4.2f * cell + pinSwing), Size(2.8f * cell, 6.2f * cell), CornerRadius(cell, cell))
            drawRoundRect(dark, Offset(ox + 13.0f * cell, oy + 4.2f * cell + pinSwing), Size(2.8f * cell, 6.2f * cell), CornerRadius(cell, cell), style = Stroke(2.4f))
            // Expressive eyes, blush & mustache!
            drawCircle(dark, cell * 0.9f, Offset(ox + 5.6f * cell, oy + 7.6f * cell))
            drawCircle(dark, cell * 0.9f, Offset(ox + 10.4f * cell, oy + 7.6f * cell))
            drawCircle(KairoCoral.copy(alpha = 0.65f), cell * 0.9f, Offset(ox + 4.0f * cell, oy + 9.2f * cell))
            drawCircle(KairoCoral.copy(alpha = 0.65f), cell * 0.9f, Offset(ox + 12.0f * cell, oy + 9.2f * cell))
            px(3, 13, 3, 2, Color(0xFFD49A57))
            px(10, 13, 3, 2, Color(0xFFD49A57))
        }

        // K3_BOSS: Gurita Angka — Giant Crowned Kraken Octopus with 6 waving curved tentacles!
        "k3_boss" -> {
            // 6 curling animated tentacles
            for (tIdx in 0 until 6) {
                val tx = ox + (2.0f + tIdx * 2.4f) * cell
                val wave = sin(animPhase * 3.2f + tIdx * 1.1f) * cell * 1.4f
                drawLine(Color(0xFF3C6E9C), Offset(tx, oy + 9.2f * cell), Offset(tx + wave, oy + 15.2f * cell), 8f, cap = StrokeCap.Round)
                drawCircle(KairoGoldSoft, cell * 0.45f, Offset(tx + wave * 0.7f, oy + 13.4f * cell))
            }
            // Bulbous giant octopus mantle head
            drawOval(Color(0xFF3C6E9C), Offset(ox + 2.4f * cell, oy + 2.2f * cell), Size(11.2f * cell, 8.6f * cell))
            drawOval(dark, Offset(ox + 2.4f * cell, oy + 2.2f * cell), Size(11.2f * cell, 8.6f * cell), style = Stroke(3.2f))
            // Golden nautical crown
            px(5, 0, 2, 2, KairoGoldBright)
            px(7, 0, 2, 2, KairoGoldBright)
            px(9, 0, 2, 2, KairoGoldBright)
            px(5, 2, 6, 1, dark)
            // Piercing golden kraken eyes
            drawCircle(KairoGoldBright, cell * 1.25f, Offset(ox + 5.6f * cell, oy + 6.8f * cell))
            drawCircle(KairoGoldBright, cell * 1.25f, Offset(ox + 10.4f * cell, oy + 6.8f * cell))
            drawCircle(dark, cell * 0.6f, Offset(ox + 5.8f * cell, oy + 6.9f * cell))
            drawCircle(dark, cell * 0.6f, Offset(ox + 10.2f * cell, oy + 6.9f * cell))
        }

        // K4_BOSS: Golem Batu Ukur — Broad Mossy Temple Stone Titan with glowing Subak turquoise runes!
        "k4_boss" -> {
            // Broad temple shoulder blocks + carved headdress
            drawRect(KairoGold, Offset(ox + 5f * cell, oy + 0.5f * cell), Size(6f * cell, 2.2f * cell))
            drawRoundRect(Color(0xFF566B66), Offset(ox + 1.2f * cell, oy + 3.2f * cell), Size(13.6f * cell, 8.8f * cell), CornerRadius(cell * 1.6f, cell * 1.6f))
            drawRoundRect(dark, Offset(ox + 1.2f * cell, oy + 3.2f * cell), Size(13.6f * cell, 8.8f * cell), CornerRadius(cell * 1.6f, cell * 1.6f), style = Stroke(3.2f))
            // Mossy shoulder tufts + glowing turquoise eyes & chest rune
            px(2, 3, 3, 2, Color(0xFF53A867))
            px(11, 3, 3, 2, Color(0xFF53A867))
            drawCircle(Color(0xFF66FFE0), cell * 1.2f, Offset(ox + 5.4f * cell, oy + 6.6f * cell))
            drawCircle(Color(0xFF66FFE0), cell * 1.2f, Offset(ox + 10.6f * cell, oy + 6.6f * cell))
            drawRect(KairoGoldBright, Offset(ox + 7f * cell, oy + 8.6f * cell), Size(2f * cell, 2.4f * cell))
            // Massive stone legs & fists
            px(1, 11, 3, 4, dark)
            px(12, 11, 3, 4, dark)
            px(5, 12, 2, 3, Color(0xFF445450))
            px(9, 12, 2, 3, Color(0xFF445450))
        }

        // K5_BOSS: Jam Raksasa — Royal Astronomical Clockwork Titan with ticking hands & spinning brass gears!
        "k5_boss" -> {
            // Side brass clockwork gear wings
            val r = bossSize * 0.36f
            drawCircle(KairoGold, cell * 2.2f, Offset(center.x - r, center.y))
            drawCircle(KairoGold, cell * 2.2f, Offset(center.x + r, center.y))
            px(5, 0, 6, 2, KairoGoldBright)
            drawCircle(dark, r + 4f, center)
            drawCircle(KairoGold, r + 1f, center)
            drawCircle(Color(0xFFFFF8E6), r * 0.80f, center)
            for (h in 0 until 8) {
                val a = h * 0.7854f
                drawCircle(dark, cell * 0.42f, Offset(center.x + cos(a) * r * 0.65f, center.y + sin(a) * r * 0.65f))
            }
            val minuteAngle = animPhase * 1.4f
            val hourAngle = animPhase * 0.25f - 1.2f
            drawLine(Color(0xFF665196), center, Offset(center.x + cos(minuteAngle) * r * 0.65f, center.y + sin(minuteAngle) * r * 0.65f), 4f, cap = StrokeCap.Round)
            drawLine(KairoCoral, center, Offset(center.x + cos(hourAngle) * r * 0.45f, center.y + sin(hourAngle) * r * 0.45f), 4.8f, cap = StrokeCap.Round)
            drawCircle(KairoGoldBright, cell * 0.8f, center)
        }

        // K6_BOSS: Naga Awan Logika — Majestic Winged Nusantara Celestial Cloud Dragon with sweeping dragon wings!
        else -> {
            val flap = sin(animPhase * 3.4f) * cell * 2.0f
            // Sweeping wide celestial dragon wings!
            val leftWing = Path().apply {
                moveTo(ox + 3.5f * cell, oy + 7.5f * cell)
                lineTo(ox - 2.2f * cell, oy + 2.5f * cell + flap)
                lineTo(ox - 0.5f * cell, oy + 10.5f * cell + flap * 0.5f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(ox + 12.5f * cell, oy + 7.5f * cell)
                lineTo(ox + 18.2f * cell, oy + 2.5f * cell + flap)
                lineTo(ox + 16.5f * cell, oy + 10.5f * cell + flap * 0.5f)
                close()
            }
            drawPath(leftWing, Color(0xFF5D89BA))
            drawPath(leftWing, dark, style = Stroke(2.8f))
            drawPath(rightWing, Color(0xFF5D89BA))
            drawPath(rightWing, dark, style = Stroke(2.8f))
            // Swept golden dragon horns
            drawLine(KairoGoldBright, Offset(ox + 5.5f * cell, oy + 3.5f * cell), Offset(ox + 3.0f * cell, oy + 0.2f * cell), 6f, cap = StrokeCap.Round)
            drawLine(KairoGoldBright, Offset(ox + 10.5f * cell, oy + 3.5f * cell), Offset(ox + 13.0f * cell, oy + 0.2f * cell), 6f, cap = StrokeCap.Round)
            // Armored sapphire dragon body + fluffy white cloud mane
            drawRoundRect(Color(0xFF2D496E), Offset(ox + 3.0f * cell, oy + 3.0f * cell), Size(10f * cell, 10.2f * cell), CornerRadius(cell * 2.5f, cell * 2.5f))
            drawRoundRect(dark, Offset(ox + 3.0f * cell, oy + 3.0f * cell), Size(10f * cell, 10.2f * cell), CornerRadius(cell * 2.5f, cell * 2.5f), style = Stroke(3.2f))
            drawCircle(Color(0xFFEAF6FF), cell * 1.6f, Offset(ox + 4.5f * cell, oy + 9.2f * cell))
            drawCircle(Color(0xFFEAF6FF), cell * 1.8f, Offset(ox + 8.0f * cell, oy + 9.6f * cell))
            drawCircle(Color(0xFFEAF6FF), cell * 1.6f, Offset(ox + 11.5f * cell, oy + 9.2f * cell))
            // Radiant dragon eyes & golden breastplate
            drawCircle(KairoGoldBright, cell * 1.2f, Offset(ox + 5.8f * cell, oy + 6.2f * cell))
            drawCircle(KairoGoldBright, cell * 1.2f, Offset(ox + 10.2f * cell, oy + 6.2f * cell))
            drawCircle(dark, cell * 0.5f, Offset(ox + 5.9f * cell, oy + 6.3f * cell))
            drawCircle(dark, cell * 0.5f, Offset(ox + 10.1f * cell, oy + 6.3f * cell))
            px(4, 13, 3, 2, dark)
            px(9, 13, 3, 2, dark)
        }
    }
}

private val KairoGoldSoft = Color(0xFFFFF3CE)
