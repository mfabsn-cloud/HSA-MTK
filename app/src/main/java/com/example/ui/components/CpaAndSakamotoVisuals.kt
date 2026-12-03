package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.CpaVisualKind
import com.example.domain.CpaVisualSpec
import com.example.domain.SakamotoBarChoice
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoLavenderSoft
import com.example.ui.theme.KairoSage
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline

/**
 * Renders all 7 CPA visual scaffolds directly on Canvas for child-friendly conceptual clarity:
 * Ten-Frame, Balok Puluhan-Satuan, Kelompok Titik, Pita Pecahan, Kisi 10x10, Garis Bilangan, Neraca.
 */
@Composable
fun CpaVisualScaffoldCard(
    spec: CpaVisualSpec,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = KairoGoldSoft,
        border = BorderStroke(2.dp, SepiaOutline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "💡 BANTUAN CPA • ${spec.title.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = KairoTeal
            )
            Text(
                text = spec.caption,
                style = MaterialTheme.typography.bodySmall,
                color = SepiaInk
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CreamCard)
                    .border(1.5.dp, SepiaOutline, RoundedCornerShape(8.dp))
            ) {
                val pad = 12f
                val w = size.width - pad * 2
                val h = size.height - pad * 2

                when (spec.kind) {
                    CpaVisualKind.TEN_FRAME -> {
                        val frames = if (spec.totalSlots > 10) 2 else 1
                        val frameW = if (frames == 2) (w - 14f) / 2f else w * 0.72f
                        val startX = if (frames == 2) pad else pad + (w - frameW) / 2f
                        var drawn = 0
                        for (f in 0 until frames) {
                            val fx = startX + f * (frameW + 14f)
                            val cellW = frameW / 5f
                            val cellH = h / 2f
                            for (r in 0 until 2) {
                                for (c in 0 until 5) {
                                    val cx = fx + c * cellW
                                    val cy = pad + r * cellH
                                    drawRect(
                                        color = SepiaOutline,
                                        topLeft = Offset(cx, cy),
                                        size = Size(cellW, cellH),
                                        style = Stroke(2f)
                                    )
                                    if (drawn < spec.valueA) {
                                        drawCircle(
                                            color = KairoTeal,
                                            radius = minOf(cellW, cellH) * 0.34f,
                                            center = Offset(cx + cellW / 2f, cy + cellH / 2f)
                                        )
                                    } else if (drawn < spec.valueA + spec.valueB) {
                                        drawCircle(
                                            color = KairoGold,
                                            radius = minOf(cellW, cellH) * 0.34f,
                                            center = Offset(cx + cellW / 2f, cy + cellH / 2f)
                                        )
                                    }
                                    drawn++
                                }
                            }
                        }
                    }

                    CpaVisualKind.BASE_TEN_BLOCKS -> {
                        val tens = spec.valueA.coerceIn(0, 9)
                        val ones = spec.valueB.coerceIn(0, 9)
                        val rodW = 14f
                        val rodH = h * 0.84f
                        for (i in 0 until tens) {
                            val rx = pad + i * (rodW + 6f)
                            drawRect(KairoTeal, Offset(rx, pad + 6f), Size(rodW, rodH))
                            drawRect(SepiaOutline, Offset(rx, pad + 6f), Size(rodW, rodH), style = Stroke(2f))
                        }
                        val onesStartX = pad + tens * (rodW + 6f) + 18f
                        val cube = 14f
                        for (i in 0 until ones) {
                            val col = i % 3
                            val row = i / 3
                            val ox = onesStartX + col * (cube + 5f)
                            val oy = pad + 8f + row * (cube + 5f)
                            if (ox + cube < size.width - pad) {
                                drawRect(KairoGold, Offset(ox, oy), Size(cube, cube))
                                drawRect(SepiaOutline, Offset(ox, oy), Size(cube, cube), style = Stroke(2f))
                            }
                        }
                    }

                    CpaVisualKind.DOT_GROUPS -> {
                        val groups = spec.valueA.coerceIn(1, 9)
                        val perGroup = spec.valueB.coerceIn(1, 10)
                        val boxW = (w - (groups - 1) * 6f) / groups
                        for (g in 0 until groups) {
                            val gx = pad + g * (boxW + 6f)
                            drawRect(KairoTealSoft, Offset(gx, pad + 4f), Size(boxW, h - 8f))
                            drawRect(SepiaOutline, Offset(gx, pad + 4f), Size(boxW, h - 8f), style = Stroke(2f))
                            val cols = if (perGroup <= 4) 2 else 3
                            val rows = (perGroup + cols - 1) / cols
                            val dotR = minOf(boxW / (cols * 3f), (h - 14f) / (rows * 3f)).coerceIn(3f, 7f)
                            for (d in 0 until perGroup) {
                                val dc = d % cols
                                val dr = d / cols
                                val dx = gx + (dc + 0.5f) * (boxW / cols)
                                val dy = pad + 8f + (dr + 0.5f) * ((h - 16f) / rows)
                                drawCircle(KairoCoral, dotR, Offset(dx, dy))
                            }
                        }
                    }

                    CpaVisualKind.FRACTION_STRIP -> {
                        val total = spec.totalSlots.coerceIn(2, 12)
                        val filled = spec.highlightCount.coerceIn(0, total)
                        val segW = w / total
                        for (i in 0 until total) {
                            val sx = pad + i * segW
                            val fill = if (i < filled) KairoTeal else CreamWarm
                            drawRect(fill, Offset(sx, pad + 16f), Size(segW, h - 32f))
                            drawRect(SepiaOutline, Offset(sx, pad + 16f), Size(segW, h - 32f), style = Stroke(2.5f))
                        }
                    }

                    CpaVisualKind.GRID_10X10 -> {
                        val gridSize = minOf(w, h)
                        val gx = pad + (w - gridSize) / 2f
                        val gy = pad + (h - gridSize) / 2f
                        val cell = gridSize / 10f
                        val filled = spec.highlightCount.coerceIn(0, 100)
                        var idx = 0
                        for (r in 0 until 10) {
                            for (c in 0 until 10) {
                                val col = if (idx < filled) KairoLavender else CreamWarm
                                drawRect(col, Offset(gx + c * cell, gy + r * cell), Size(cell, cell))
                                drawRect(SepiaOutline, Offset(gx + c * cell, gy + r * cell), Size(cell, cell), style = Stroke(1f))
                                idx++
                            }
                        }
                    }

                    CpaVisualKind.NUMBER_LINE -> {
                        val lineY = size.height * 0.62f
                        drawLine(SepiaOutline, Offset(pad + 8f, lineY), Offset(size.width - pad - 8f, lineY), strokeWidth = 4f)
                        val ticks = 10
                        val step = (w - 16f) / ticks
                        for (i in 0..ticks) {
                            val tx = pad + 8f + i * step
                            drawLine(SepiaOutline, Offset(tx, lineY - 9f), Offset(tx, lineY + 9f), strokeWidth = 2.5f)
                        }
                        // Highlight jump arc from left tick to right tick
                        val startTickX = pad + 8f + 2 * step
                        val endTickX = pad + 8f + 7 * step
                        drawArc(
                            color = KairoTeal,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(startTickX, lineY - 34f),
                            size = Size(endTickX - startTickX, 52f),
                            style = Stroke(4f)
                        )
                        drawCircle(KairoCoral, 7f, Offset(startTickX, lineY))
                        drawCircle(KairoSage, 8f, Offset(endTickX, lineY))
                    }

                    CpaVisualKind.BALANCE_SCALE -> {
                        val midX = size.width / 2f
                        val baseY = size.height - pad - 6f
                        val beamY = pad + 26f
                        // Stand & beam
                        drawLine(SepiaOutline, Offset(midX, baseY), Offset(midX, beamY), strokeWidth = 5f)
                        drawLine(SepiaOutline, Offset(midX - 30f, baseY), Offset(midX + 30f, baseY), strokeWidth = 5f)
                        drawLine(SepiaOutline, Offset(midX - w * 0.34f, beamY), Offset(midX + w * 0.34f, beamY), strokeWidth = 5f)
                        // Left pan & right pan
                        drawRect(KairoTealSoft, Offset(midX - w * 0.42f, beamY + 12f), Size(w * 0.24f, 26f))
                        drawRect(SepiaOutline, Offset(midX - w * 0.42f, beamY + 12f), Size(w * 0.24f, 26f), style = Stroke(2.5f))
                        drawRect(KairoLavenderSoft, Offset(midX + w * 0.18f, beamY + 12f), Size(w * 0.24f, 26f))
                        drawRect(SepiaOutline, Offset(midX + w * 0.18f, beamY + 12f), Size(w * 0.24f, 26f), style = Stroke(2.5f))
                    }
                }
            }
        }
    }
}

/**
 * Interactive Sakamoto Bar Model choice card rendered during Boss Battles.
 */
@Composable
fun SakamotoBarChoiceCard(
    choice: SakamotoBarChoice,
    indexLetter: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxU = maxOf(choice.topBarUnits, choice.bottomBarUnits, 1).toFloat()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = CreamCard,
        border = BorderStroke(2.dp, SepiaOutline)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(KairoLavender)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = indexLetter,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = choice.label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = SepiaInk
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                ) {
                    val topW = size.width * (choice.topBarUnits / maxU).coerceIn(0.2f, 1f)
                    val botW = size.width * (choice.bottomBarUnits / maxU).coerceIn(0.2f, 1f)
                    drawRect(KairoTealSoft, Offset(0f, 0f), Size(topW, 11f))
                    drawRect(SepiaOutline, Offset(0f, 0f), Size(topW, 11f), style = Stroke(1.8f))
                    drawRect(KairoGoldSoft, Offset(0f, 15f), Size(botW, 11f))
                    drawRect(SepiaOutline, Offset(0f, 15f), Size(botW, 11f), style = Stroke(1.8f))
                }
                Text(
                    text = "${choice.topBarText}  |  ${choice.bottomBarText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SepiaMuted
                )
            }
        }
    }
}
