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
import com.example.domain.NusaCatalog
import com.example.domain.ObstacleKind
import com.example.domain.RegionSpec
import com.example.domain.WorldObstacle
import com.example.ui.theme.CreamCard
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldBright
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.LeatherWarm
import com.example.ui.theme.RoofThatch
import com.example.ui.theme.RoofWood
import com.example.ui.theme.SepiaOutline
import com.example.ui.theme.SepiaShadow
import com.example.ui.theme.WallCream
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders 6 structurally & architecturally distinct Nusantara Worlds (Grades 1–6).
 * Every grade has unique terrain patterns, road paving, buildings, vegetation, and animated landmarks
 * — NOT merely palette swaps!
 */
fun DrawScope.drawDistinctBiomeWorld(
    region: RegionSpec,
    animTime: Float
) {
    // 1. Unique Terrain & Ground Architecture per Grade
    drawBiomeTerrainAndRoads(region, animTime)

    // 2. Grade-specific Buildings, Landmarks, Trees & Water Obstacles
    region.obstacles.forEach { obs ->
        drawBiomeObstacle(region, obs, animTime)
    }

    // 3. Unique Non-Blocking Scenic Landmarks & Overhead Decor per Grade
    drawBiomeScenicLandmarks(region, animTime)
}

private fun DrawScope.drawBiomeTerrainAndRoads(region: RegionSpec, t: Float) {
    val tile = 64f
    val cols = (NusaCatalog.WORLD_WIDTH / tile).toInt()
    val rows = (NusaCatalog.WORLD_HEIGHT / tile).toInt()

    // Base ground grid with grade-specific surface texture
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val tx = c * tile
            val ty = r * tile
            val checker = (r + c) % 2 == 0
            val col = if (checker) region.biomeGroundA else region.biomeGroundB
            drawRect(col, Offset(tx, ty), Size(tile + 1f, tile + 1f))

            val hash = (r * 31 + c * 17 + region.grade * 7) % 11
            when (region.grade) {
                1 -> {
                    // Desa Kebun: lush grass blades, tiny daisies & clover patches
                    if (hash == 0 || hash == 4) {
                        drawRect(region.biomeAccent.copy(alpha = 0.55f), Offset(tx + 14f, ty + 24f), Size(4f, 11f))
                        drawRect(region.biomeAccent.copy(alpha = 0.55f), Offset(tx + 20f, ty + 19f), Size(4f, 15f))
                        drawRect(region.biomeAccent.copy(alpha = 0.45f), Offset(tx + 26f, ty + 25f), Size(4f, 9f))
                    } else if (hash == 7) {
                        val fc = if ((r + c) % 3 == 0) KairoGoldBright else Color(0xFFFFF8E8)
                        drawCircle(fc, 5f, Offset(tx + 38f, ty + 34f))
                        drawCircle(KairoCoral, 2.2f, Offset(tx + 38f, ty + 34f))
                    }
                }
                2 -> {
                    // Pasar Pagi: warm terracotta square courtyard tiles with mortar lines
                    drawRect(SepiaOutline.copy(alpha = 0.10f), Offset(tx, ty), Size(tile, tile), style = Stroke(1.5f))
                    if (checker) {
                        drawRect(Color.White.copy(alpha = 0.14f), Offset(tx + 8f, ty + 8f), Size(tile - 16f, tile - 16f))
                    }
                }
                3 -> {
                    // Pelabuhan Perkalian: sandy northern harbor shore (rows 0..6) & open southern turquoise sea (rows 7+)!
                    val isSea = r >= 7 || r == 0 || c == 0 || c == cols - 1
                    if (isSea) {
                        drawRect(region.biomeWater, Offset(tx, ty), Size(tile + 1f, tile + 1f))
                        val waveShift = sin(t * 2.4f + c * 0.8f + r) * 8f
                        drawLine(
                            Color.White.copy(alpha = 0.58f),
                            Offset(tx + 10f + waveShift, ty + 30f),
                            Offset(tx + 44f + waveShift, ty + 30f),
                            3.2f,
                            cap = StrokeCap.Round
                        )
                    } else if (hash == 3) {
                        // Tiny seashells & beach pebbles on northern shore
                        drawCircle(Color(0xFFFFF3DC), 4.5f, Offset(tx + 24f, ty + 38f))
                        drawCircle(KairoCoral.copy(alpha = 0.55f), 2.5f, Offset(tx + 42f, ty + 22f))
                    }
                }
                4 -> {
                    // Lembah Pecahan & Ukur: terraced highland turf & mossy river pebbles
                    if (hash == 2 || hash == 6) {
                        drawOval(Color(0xFF6BA67E).copy(alpha = 0.55f), Offset(tx + 12f, ty + 26f), Size(22f, 11f))
                    }
                    if (r % 3 == 0) {
                        drawLine(Color.White.copy(alpha = 0.15f), Offset(tx, ty + 4f), Offset(tx + tile, ty + 4f), 2f)
                    }
                }
                5 -> {
                    // Menara Rasio & Desimal: slate astronomical marble tiles with subtle star inlays
                    drawRect(Color.White.copy(alpha = 0.12f), Offset(tx, ty), Size(tile, tile), style = Stroke(1.6f))
                    if (hash == 1 || hash == 8) {
                        drawCircle(KairoGoldBright.copy(alpha = 0.35f), 3.5f, Offset(tx + 32f, ty + 32f))
                    }
                }
                else -> {
                    // Benteng Puncak Logika: open drifting sky & cloud-sea backdrop beneath the 3 floating marble decks!
                    drawRect(Color(0xFF6FA8D9), Offset(tx, ty), Size(tile + 1f, tile + 1f))
                    if (hash == 1 || hash == 5 || r == 0 || r == rows - 1) {
                        val drift = sin(t * 0.9f + c + r) * 10f
                        drawCircle(Color.White.copy(alpha = 0.80f), 26f, Offset(tx + 32f + drift, ty + 34f))
                        drawCircle(Color(0xFFEAF6FF).copy(alpha = 0.85f), 19f, Offset(tx + 14f + drift, ty + 40f))
                    }
                }
            }
        }
    }

    // Perimeter border styling unique per region
    val borderStroke = when (region.grade) {
        1 -> LeatherWarm
        2 -> KairoCoral
        3 -> RoofWood
        4 -> Color(0xFF3E786A)
        5 -> KairoGold
        else -> KairoGoldBright
    }
    drawRect(
        color = SepiaOutline,
        topLeft = Offset(20f, 20f),
        size = Size(NusaCatalog.WORLD_WIDTH - 40f, NusaCatalog.WORLD_HEIGHT - 40f),
        style = Stroke(8f)
    )
    drawRect(
        color = borderStroke.copy(alpha = 0.55f),
        topLeft = Offset(26f, 26f),
        size = Size(NusaCatalog.WORLD_WIDTH - 52f, NusaCatalog.WORLD_HEIGHT - 52f),
        style = Stroke(3f)
    )

    // 6 GENUINELY UNIQUE GEOGRAPHICAL ROAD / PIER / RIVER / RING / CITADEL LAYOUTS!
    when (region.grade) {
        1 -> {
            // KELAS 1: Desa Kebun — Y-shaped village lane, stepping stones & orchard beds
            drawRect(region.biomePath, Offset(742f, 170f), Size(116f, 700f))
            drawRect(region.biomePath, Offset(240f, 495f), Size(1200f, 108f))
            drawRect(region.biomePath, Offset(320f, 340f), Size(92f, 200f))
            drawRect(region.biomePath, Offset(1180f, 340f), Size(92f, 200f))
            for (px in 275..1390 step 68) {
                drawOval(Color(0xFFDCC496), Offset(px.toFloat(), 514f), Size(44f, 26f))
                drawOval(SepiaOutline.copy(alpha = 0.22f), Offset(px.toFloat(), 514f), Size(44f, 26f), style = Stroke(2f))
                drawOval(Color(0xFFEFE0BA), Offset(px.toFloat() + 18f, 554f), Size(34f, 22f))
            }
            for (py in 195..835 step 64) {
                drawOval(Color(0xFFDCC496), Offset(774f, py.toFloat()), Size(48f, 28f))
                drawOval(SepiaOutline.copy(alpha = 0.22f), Offset(774f, py.toFloat()), Size(48f, 28f), style = Stroke(2f))
            }
            // Cultivated vegetable garden soil rows flanking the northern orchard road
            drawGardenCropBed(475f, 325f, 185f, 74f, t)
            drawGardenCropBed(940f, 325f, 185f, 74f, t)
        }
        2 -> {
            // KELAS 2: Pasar Pagi — Long West->East Grand Bazaar Boulevard + twin side alleys
            drawRect(Color(0xFFE8C89B), Offset(115f, 455f), Size(1350f, 134f))
            // Vertical bazaar side alleys connecting northern & southern stalls
            drawRect(Color(0xFFE8C89B), Offset(445f, 195f), Size(105f, 620f))
            drawRect(Color(0xFFE8C89B), Offset(990f, 195f), Size(105f, 675f))
            drawRect(Color(0xFFE8C89B), Offset(1300f, 455f), Size(125f, 435f))
            // Festive crimson-gold ceremonial carpet along the full West->East boulevard!
            drawRect(KairoCoral.copy(alpha = 0.28f), Offset(125f, 492f), Size(1320f, 60f))
            drawRect(KairoGold.copy(alpha = 0.65f), Offset(125f, 490f), Size(1320f, 4f))
            drawRect(KairoGold.copy(alpha = 0.65f), Offset(125f, 552f), Size(1320f, 4f))
            drawRect(SepiaOutline.copy(alpha = 0.35f), Offset(115f, 455f), Size(1350f, 134f), style = Stroke(3.5f))
            // Eastern Boss Bazaar Stage dais
            drawCircle(KairoGoldSoftLocal, 66f, Offset(1365f, 520f))
            drawCircle(KairoCoral, 66f, Offset(1365f, 520f), style = Stroke(4f))
        }
        3 -> {
            // KELAS 3: Pelabuhan Perkalian — Northern coastal boardwalk + 3 wooden piers jutting South into sea!
            val pierColor = Color(0xFFC89B63)
            // Northern coastal boardwalk promenade
            drawRect(pierColor, Offset(95f, 245f), Size(1410f, 195f))
            // 3 Walkable wooden piers jutting into the turquoise sea
            val piers = listOf(
                Pair(210f, 175f),  // West Pier (Portal & Monster Ombak)
                Pair(710f, 180f),  // Middle Pier (PlayBreak & Boss Gurita Angka)
                Pair(1215f, 180f)  // East Pier (Monsters Buih & Karang)
            )
            piers.forEach { (px, pw) ->
                drawRect(pierColor, Offset(px, 435f), Size(pw, 480f))
                for (py in 448..905 step 24) {
                    drawLine(SepiaOutline.copy(alpha = 0.34f), Offset(px, py.toFloat()), Offset(px + pw, py.toFloat()), 2.5f)
                    drawCircle(SepiaOutline.copy(alpha = 0.45f), 2.3f, Offset(px + 10f, py + 8f))
                    drawCircle(SepiaOutline.copy(alpha = 0.45f), 2.3f, Offset(px + pw - 10f, py + 8f))
                }
                drawRect(SepiaOutline, Offset(px, 435f), Size(pw, 480f), style = Stroke(4f))
            }
            for (bx in 110..1490 step 30) {
                drawLine(SepiaOutline.copy(alpha = 0.30f), Offset(bx.toFloat(), 245f), Offset(bx.toFloat(), 440f), 2.2f)
            }
            drawRect(SepiaOutline, Offset(95f, 245f), Size(1410f, 195f), style = Stroke(4f))
            // Shoreline wave foam along y=444
            for (wx in 90..1460 step 90) {
                val shift = sin(t * 2.5f + wx * 0.02f) * 8f
                drawLine(Color.White.copy(alpha = 0.78f), Offset(wx + shift, 448f), Offset(wx + 48f + shift, 448f), 4f, cap = StrokeCap.Round)
            }
        }
        4 -> {
            // KELAS 4: Lembah Pecahan & Ukur — Vertical Subak River dividing West & East banks + 2 Stone Bridges!
            // Full continuous vertical mountain river bed (x=765..865)
            drawRect(region.biomeWater, Offset(765f, 45f), Size(100f, 950f))
            drawLine(SepiaOutline.copy(alpha = 0.5f), Offset(765f, 45f), Offset(765f, 995f), 4f)
            drawLine(SepiaOutline.copy(alpha = 0.5f), Offset(865f, 45f), Offset(865f, 995f), 4f)
            for (ry in 70..920 step 110) {
                val flow = (t * 52f) % 110f
                val sy = (ry + flow).coerceAtMost(965f)
                drawLine(Color.White.copy(alpha = 0.72f), Offset(792f, sy), Offset(792f, (sy + 32f).coerceAtMost(985f)), 3.5f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.56f), Offset(834f, sy + 14f), Offset(834f, (sy + 42f).coerceAtMost(985f)), 3f, cap = StrokeCap.Round)
            }
            // Highland cobble roads on West Bank & East Bank connecting both bridges
            drawRect(region.biomePath, Offset(180f, 290f), Size(1240f, 96f)) // North bridge corridor
            drawRect(region.biomePath, Offset(180f, 685f), Size(1240f, 96f)) // South bridge corridor
            drawRect(region.biomePath, Offset(185f, 210f), Size(110f, 675f)) // West bank trail
            drawRect(region.biomePath, Offset(1065f, 290f), Size(104f, 575f)) // East bank central trail
            drawRect(region.biomePath, Offset(1300f, 200f), Size(110f, 645f)) // East cliff trail
            // 2 Arched Stone Bridges over the Subak River (North Bridge & South Bridge)
            listOf(272f, 668f).forEach { by ->
                drawRect(Color(0xFFCBBBA0), Offset(742f, by), Size(146f, 130f))
                drawRect(SepiaOutline, Offset(742f, by), Size(146f, 130f), style = Stroke(4f))
                // Top & bottom stone parapet railings
                drawRect(Color(0xFFA8987E), Offset(736f, by - 4f), Size(158f, 14f))
                drawRect(Color(0xFFA8987E), Offset(736f, by + 120f), Size(158f, 14f))
                drawRect(SepiaOutline, Offset(736f, by - 4f), Size(158f, 14f), style = Stroke(2.5f))
                drawRect(SepiaOutline, Offset(736f, by + 120f), Size(158f, 14f), style = Stroke(2.5f))
            }
        }
        5 -> {
            // KELAS 5: Menara Rasio & Desimal — Circular Orbital Ring Road + 4 Radial Causeways + Central Star Sundial!
            val cx = 800f
            val cy = 520f
            // 4 Radial marble causeways (North, South, East, West)
            drawRect(Color(0xFFE7E2F4), Offset(742f, 195f), Size(116f, 700f))
            drawRect(Color(0xFFE7E2F4), Offset(240f, 462f), Size(1120f, 116f))
            // Diagonal celestial walkways to NW, NE, SW, SE balconies
            drawLine(Color(0xFFE7E2F4), Offset(cx, cy), Offset(485f, 195f), 74f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE7E2F4), Offset(cx, cy), Offset(1345f, 210f), 74f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE7E2F4), Offset(cx, cy), Offset(495f, 845f), 74f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE7E2F4), Offset(cx, cy), Offset(1115f, 840f), 74f, cap = StrokeCap.Round)
            // Outer Orbital Marble Ring Promenade
            drawCircle(Color(0xFFE7E2F4), 325f, Offset(cx, cy), style = Stroke(88f))
            drawCircle(KairoGold, 369f, Offset(cx, cy), style = Stroke(4f))
            drawCircle(KairoGold, 281f, Offset(cx, cy), style = Stroke(4f))
            // Giant glowing astronomical zodiac circle & Sundial Altar at center (Boss Arena!)
            drawCircle(Color(0xFF4F4685).copy(alpha = 0.28f), 116f, Offset(cx, cy))
            drawCircle(KairoGold, 116f, Offset(cx, cy), style = Stroke(4.5f))
            drawCircle(KairoGoldBright.copy(alpha = 0.78f), 86f, Offset(cx, cy), style = Stroke(2.8f))
            for (k in 0 until 12) {
                val ang = k * 0.5236f + t * 0.14f
                drawLine(
                    KairoGold.copy(alpha = 0.65f),
                    Offset(cx + cos(ang) * 44f, cy + sin(ang) * 44f),
                    Offset(cx + cos(ang) * 114f, cy + sin(ang) * 114f),
                    2.5f
                )
            }
        }
        else -> {
            // KELAS 6: Benteng Puncak Logika — 3 Stepped Floating Marble Sky Terraces East->West + Royal Bridges!
            val platforms = listOf(
                Triple(115f, 195f, Size(390f, 650f)),   // West Throne Terrace (Boss Naga Awan)
                Triple(590f, 135f, Size(420f, 770f)),   // Middle Logic Terrace (Portal & Pustakawan)
                Triple(1100f, 185f, Size(390f, 670f))   // East Arrival Terrace (Spawn & Ki Aksa)
            )
            // Soft floating cloud shadows underneath each terrace
            platforms.forEach { (px, py, sz) ->
                drawRoundRect(Color(0xFF3E618C).copy(alpha = 0.35f), Offset(px + 12f, py + 18f), sz, CornerRadius(24f, 24f))
                drawRoundRect(Color(0xFFF5F1E8), Offset(px, py), sz, CornerRadius(22f, 22f))
                // Chessboard logic marble grid inside each terrace
                val tileSz = 64f
                var gx = px + 14f
                while (gx + tileSz <= px + sz.width - 10f) {
                    var gy = py + 14f
                    while (gy + tileSz <= py + sz.height - 10f) {
                        val isAlt = (((gx - px) / tileSz).toInt() + ((gy - py) / tileSz).toInt()) % 2 == 0
                        if (isAlt) {
                            drawRect(Color(0xFFDCE3EE).copy(alpha = 0.65f), Offset(gx, gy), Size(tileSz, tileSz))
                        }
                        gy += tileSz
                    }
                    gx += tileSz
                }
                drawRoundRect(KairoGoldBright, Offset(px + 6f, py + 6f), Size(sz.width - 12f, sz.height - 12f), CornerRadius(18f, 18f), style = Stroke(3.5f))
                drawRoundRect(SepiaOutline, Offset(px, py), sz, CornerRadius(22f, 22f), style = Stroke(4.5f))
            }
            // Two Gilded Sky Bridges connecting East -> Middle -> West across the cloud chasms!
            listOf(495f, 1000f).forEach { bx ->
                drawRect(Color(0xFFFAF6EC), Offset(bx, 445f), Size(110f, 150f))
                drawRect(Color(0xFF3A5A80).copy(alpha = 0.34f), Offset(bx, 482f), Size(110f, 76f))
                drawRect(KairoGoldBright, Offset(bx, 476f), Size(110f, 5f))
                drawRect(KairoGoldBright, Offset(bx, 559f), Size(110f, 5f))
                drawRect(SepiaOutline, Offset(bx, 445f), Size(110f, 150f), style = Stroke(4f))
            }
            // Royal carpet spine running East -> West across all 3 decks
            drawRect(Color(0xFF3A5A80).copy(alpha = 0.24f), Offset(175f, 488f), Size(1255f, 64f))
            drawRect(KairoGoldBright, Offset(175f, 484f), Size(1255f, 4f))
            drawRect(KairoGoldBright, Offset(175f, 552f), Size(1255f, 4f))
            // West Throne Circle Sigil for Boss Naga Awan Logika
            drawCircle(KairoGoldBright.copy(alpha = 0.30f), 74f, Offset(245f, 520f))
            drawCircle(KairoGold, 74f, Offset(245f, 520f), style = Stroke(4f))
        }
    }

    // Per-Region Spawn Landmark Emblem placed dynamically at (region.spawnX, region.spawnY)!
    val sx = region.spawnX
    val sy = region.spawnY
    drawCircle(Color.White.copy(alpha = 0.45f), 40f, Offset(sx, sy))
    drawCircle(SepiaOutline.copy(alpha = 0.35f), 40f, Offset(sx, sy), style = Stroke(3f))
    drawCircle(region.biomeAccent.copy(alpha = 0.42f), 22f, Offset(sx, sy))
    drawCircle(KairoGoldBright, 9f, Offset(sx, sy))
}

private fun DrawScope.drawGardenCropBed(x: Float, y: Float, w: Float, h: Float, t: Float) {
    drawRoundRect(Color(0xFF8C6239), Offset(x, y), Size(w, h), CornerRadius(10f, 10f))
    drawRoundRect(SepiaOutline, Offset(x, y), Size(w, h), CornerRadius(10f, 10f), style = Stroke(3f))
    for (row in 0..2) {
        val ry = y + 14f + row * 20f
        drawLine(Color(0xFF6B4726), Offset(x + 12f, ry), Offset(x + w - 12f, ry), 4f)
        for (col in 0..4) {
            val sx = x + 22f + col * 34f
            val sway = sin(t * 2.5f + col + row) * 2f
            drawCircle(Color(0xFF53A867), 6.5f, Offset(sx + sway, ry - 3f))
            if ((row + col) % 2 == 0) {
                drawCircle(KairoGoldBright, 3.2f, Offset(sx + sway, ry - 5f))
            }
        }
    }
}

private fun DrawScope.drawBiomeObstacle(region: RegionSpec, obs: WorldObstacle, t: Float) {
    val tl = Offset(obs.x, obs.y)
    when (obs.kind) {
        ObstacleKind.HOUSE -> when (region.grade) {
            1 -> drawJogloVillageHouse(tl, obs.width, obs.height, region.biomeRoof)
            2 -> drawMarketGatewayHall(tl, obs.width, obs.height, t)
            3 -> drawHarborLighthouseAndWarehouse(tl, obs.width, obs.height, t)
            4 -> drawHighlandStiltHouse(tl, obs.width, obs.height, region.biomeRoof)
            5 -> drawObservatoryDome(tl, obs.width, obs.height, t)
            else -> drawCloudFortressKeep(tl, obs.width, obs.height, t)
        }
        ObstacleKind.SHOP_STALL -> when (region.grade) {
            1 -> drawLumbungPadiGranary(tl, obs.width, obs.height)
            2 -> drawStripedMarketStall(tl, obs.width, obs.height, t)
            3 -> drawHarborCargoDepot(tl, obs.width, obs.height)
            4 -> drawSubakWaterwheelMill(tl, obs.width, obs.height, t)
            5 -> drawStarChartPavilion(tl, obs.width, obs.height, t)
            else -> drawCrystalBannerTower(tl, obs.width, obs.height, t)
        }
        ObstacleKind.WATER -> when (region.grade) {
            3 -> drawDockedPinisiShipHarbor(tl, obs.width, obs.height, region.biomeWater, t)
            4 -> drawSubakRiverSegment(tl, obs.width, obs.height, region.biomeWater, t)
            5 -> drawStarryMirrorPool(tl, obs.width, obs.height, t)
            6 -> drawSkyCloudFountain(tl, obs.width, obs.height, t)
            else -> drawLotusPond(tl, obs.width, obs.height, region.biomeWater, t)
        }
        ObstacleKind.TREE -> when (region.grade) {
            1 -> drawFruitOrchardTree(tl, obs.width, obs.height, region.biomeAccent, t)
            2 -> drawPottedLanternTree(tl, obs.width, obs.height, t)
            3 -> drawCurvedCoconutPalm(tl, obs.width, obs.height, t)
            4 -> drawConiferPineTree(tl, obs.width, obs.height, t)
            5 -> drawFloatingCrystalObelisk(tl, obs.width, obs.height, t)
            else -> drawGoldenCloudPillar(tl, obs.width, obs.height, t)
        }
        ObstacleKind.TOWER_WALL -> when (region.grade) {
            5 -> drawObservatoryMarblePillarCluster(tl, obs.width, obs.height, t)
            else -> drawFortressBattlementWall(tl, obs.width, obs.height, t)
        }
    }
}

// ---------- GRADE 1: DESA KEBUN SATUAN ----------
private fun DrawScope.drawJogloVillageHouse(tl: Offset, w: Float, h: Float, roofCol: Color) {
    drawRect(SepiaShadow, Offset(tl.x + 10f, tl.y + 14f), Size(w, h))
    val roofH = h * 0.56f
    // Warm timber Joglo walls
    drawRect(WallCream, Offset(tl.x + 6f, tl.y + roofH), Size(w - 12f, h - roofH))
    drawRect(LeatherWarm.copy(alpha = 0.85f), Offset(tl.x + 6f, tl.y + h - 18f), Size(w - 12f, 18f))
    drawRect(SepiaOutline, Offset(tl.x + 6f, tl.y + roofH), Size(w - 12f, h - roofH), style = Stroke(4f))
    // Carved wooden door & lantern windows
    drawRect(RoofWood, Offset(tl.x + w * 0.42f, tl.y + h - 46f), Size(34f, 46f))
    drawRect(SepiaOutline, Offset(tl.x + w * 0.42f, tl.y + h - 46f), Size(34f, 46f), style = Stroke(3f))
    listOf(tl.x + 22f, tl.x + w - 56f).forEach { wx ->
        drawRect(KairoGoldBright.copy(alpha = 0.88f), Offset(wx, tl.y + roofH + 14f), Size(32f, 24f))
        drawRect(SepiaOutline, Offset(wx, tl.y + roofH + 14f), Size(32f, 24f), style = Stroke(2.5f))
    }
    // Classic 2-tier Nusantara Joglo pyramidal clay roof!
    val lowerRoof = Path().apply {
        moveTo(tl.x - 14f, tl.y + roofH + 6f)
        lineTo(tl.x + 20f, tl.y + roofH * 0.45f)
        lineTo(tl.x + w - 20f, tl.y + roofH * 0.45f)
        lineTo(tl.x + w + 14f, tl.y + roofH + 6f)
        close()
    }
    drawPath(lowerRoof, roofCol)
    drawPath(lowerRoof, SepiaOutline, style = Stroke(4f))
    val upperPeak = Path().apply {
        moveTo(tl.x + 26f, tl.y + roofH * 0.48f)
        lineTo(tl.x + w * 0.5f, tl.y - 12f)
        lineTo(tl.x + w - 26f, tl.y + roofH * 0.48f)
        close()
    }
    drawPath(upperPeak, Color(0xFFC2583B))
    drawPath(upperPeak, SepiaOutline, style = Stroke(4f))
    drawCircle(KairoGoldBright, 6f, Offset(tl.x + w * 0.5f, tl.y - 12f))
}

private fun DrawScope.drawLumbungPadiGranary(tl: Offset, w: Float, h: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 10f, tl.y + 14f), Size(w, h))
    // Wooden stilt legs
    drawRect(RoofWood, Offset(tl.x + 28f, tl.y + h - 34f), Size(18f, 34f))
    drawRect(RoofWood, Offset(tl.x + w - 46f, tl.y + h - 34f), Size(18f, 34f))
    // Woven bamboo granary loft
    drawRect(Color(0xFFD6A86E), Offset(tl.x + 20f, tl.y + h * 0.50f), Size(w - 40f, h * 0.34f))
    drawRect(SepiaOutline, Offset(tl.x + 20f, tl.y + h * 0.50f), Size(w - 40f, h * 0.34f), style = Stroke(3.5f))
    // Curved iconic Nusantara Lumbung thatch roof!
    val thatch = Path().apply {
        moveTo(tl.x - 6f, tl.y + h * 0.56f)
        quadraticTo(tl.x + w * 0.5f, tl.y - 34f, tl.x + w + 6f, tl.y + h * 0.56f)
        close()
    }
    drawPath(thatch, RoofThatch)
    drawPath(thatch, SepiaOutline, style = Stroke(4f))
    drawRect(KairoGoldBright, Offset(tl.x + w * 0.38f, tl.y + h * 0.58f), Size(w * 0.24f, 22f))
    drawRect(SepiaOutline, Offset(tl.x + w * 0.38f, tl.y + h * 0.58f), Size(w * 0.24f, 22f), style = Stroke(2.5f))
}

private fun DrawScope.drawFruitOrchardTree(tl: Offset, w: Float, h: Float, leafCol: Color, t: Float) {
    val sway = sin(t * 2.2f + tl.x * 0.02f) * 3f
    drawOval(SepiaShadow, Offset(tl.x + 6f, tl.y + h * 0.68f), Size(w - 12f, h * 0.28f))
    drawRect(RoofWood, Offset(tl.x + w * 0.38f, tl.y + h * 0.54f), Size(w * 0.24f, h * 0.38f))
    drawRect(SepiaOutline, Offset(tl.x + w * 0.38f, tl.y + h * 0.54f), Size(w * 0.24f, h * 0.38f), style = Stroke(2.5f))
    val cx = tl.x + w * 0.5f + sway
    val cy = tl.y + h * 0.35f
    drawCircle(leafCol, w * 0.42f, Offset(cx, cy))
    drawCircle(Color(0xFF7ED67A).copy(alpha = 0.5f), w * 0.24f, Offset(cx - 8f, cy - 10f))
    drawCircle(SepiaOutline, w * 0.42f, Offset(cx, cy), style = Stroke(3.5f))
    // Bright ripe orchard apples/oranges!
    drawCircle(KairoCoral, 5.5f, Offset(cx - 14f, cy + 4f))
    drawCircle(KairoCoral, 5.5f, Offset(cx + 12f, cy - 2f))
    drawCircle(KairoGoldBright, 5f, Offset(cx + 2f, cy + 12f))
}

// ---------- GRADE 2: PASAR PAGI PULUHAN ----------
private fun DrawScope.drawMarketGatewayHall(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    // Two-story warm bazaar shopfront + glowing sign
    drawRect(Color(0xFFFFF0D4), Offset(tl.x, tl.y + 38f), Size(w, h - 38f))
    drawRect(SepiaOutline, Offset(tl.x, tl.y + 38f), Size(w, h - 38f), style = Stroke(4f))
    // Striped red & cream market awning
    for (i in 0 until 6) {
        val sw = w / 6f
        val sc = if (i % 2 == 0) KairoCoral else Color(0xFFFFF8E8)
        drawRect(sc, Offset(tl.x + i * sw, tl.y + 34f), Size(sw, 28f))
        drawRect(SepiaOutline, Offset(tl.x + i * sw, tl.y + 34f), Size(sw, 28f), style = Stroke(2f))
    }
    // Tiered festive roof + swinging corner lanterns
    drawRect(Color(0xFFE08C3E), Offset(tl.x - 10f, tl.y + 8f), Size(w + 20f, 28f))
    drawRect(KairoGoldBright, Offset(tl.x + 36f, tl.y - 4f), Size(w - 72f, 14f))
    drawRect(SepiaOutline, Offset(tl.x - 10f, tl.y + 8f), Size(w + 20f, 28f), style = Stroke(4f))
    // Wooden display counter with colorful kue trays
    drawRect(LeatherWarm, Offset(tl.x + 18f, tl.y + h - 36f), Size(w - 36f, 36f))
    drawRect(SepiaOutline, Offset(tl.x + 18f, tl.y + h - 36f), Size(w - 36f, 36f), style = Stroke(3f))
    drawCircle(KairoGoldBright, 7f, Offset(tl.x + 48f, tl.y + h - 22f))
    drawCircle(Color(0xFFF29CB0), 7f, Offset(tl.x + w * 0.5f, tl.y + h - 22f))
    drawCircle(KairoTeal, 7f, Offset(tl.x + w - 48f, tl.y + h - 22f))
    val sway = sin(t * 3f) * 4f
    drawCircle(KairoCoral, 9f, Offset(tl.x + 6f + sway, tl.y + 72f))
    drawCircle(KairoGoldBright, 9f, Offset(tl.x + w - 6f - sway, tl.y + 72f))
}

private fun DrawScope.drawStripedMarketStall(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    // Open-air Nusantara market pavilion with steaming kue cart!
    drawRect(Color(0xFFF6E3C2), Offset(tl.x + 12f, tl.y + 46f), Size(w - 24f, h - 46f))
    drawRect(SepiaOutline, Offset(tl.x + 12f, tl.y + 46f), Size(w - 24f, h - 46f), style = Stroke(3.5f))
    for (i in 0 until 7) {
        val sw = (w + 12f) / 7f
        val sc = if (i % 2 == 0) KairoTeal else KairoGoldBright
        drawRect(sc, Offset(tl.x - 6f + i * sw, tl.y + 12f), Size(sw, 38f))
    }
    drawRect(SepiaOutline, Offset(tl.x - 6f, tl.y + 12f), Size(w + 12f, 38f), style = Stroke(4f))
    // Hanging red lanterns + steaming kettle
    val sway = sin(t * 2.8f) * 5f
    drawCircle(KairoCoral, 10f, Offset(tl.x + 36f + sway, tl.y + 66f))
    drawCircle(KairoCoral, 10f, Offset(tl.x + w - 36f - sway, tl.y + 66f))
    drawRect(LeatherWarm, Offset(tl.x + 28f, tl.y + h - 42f), Size(w - 56f, 34f))
    drawRect(SepiaOutline, Offset(tl.x + 28f, tl.y + h - 42f), Size(w - 56f, 34f), style = Stroke(3f))
}

private fun DrawScope.drawPottedLanternTree(tl: Offset, w: Float, h: Float, t: Float) {
    // Market square terracotta planter with trimmed topiary & hanging mini lantern!
    drawRect(KairoCoral, Offset(tl.x + w * 0.24f, tl.y + h * 0.62f), Size(w * 0.52f, h * 0.34f))
    drawRect(SepiaOutline, Offset(tl.x + w * 0.24f, tl.y + h * 0.62f), Size(w * 0.52f, h * 0.34f), style = Stroke(3f))
    val cx = tl.x + w * 0.5f
    drawCircle(Color(0xFF5FA366), w * 0.34f, Offset(cx, tl.y + h * 0.38f))
    drawCircle(SepiaOutline, w * 0.34f, Offset(cx, tl.y + h * 0.38f), style = Stroke(3f))
    val glow = 0.7f + 0.3f * sin(t * 4f)
    drawCircle(KairoGoldBright.copy(alpha = glow), 7f, Offset(cx, tl.y + h * 0.36f))
}

// ---------- GRADE 3: PELABUHAN PERKALIAN ----------
private fun DrawScope.drawHarborLighthouseAndWarehouse(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 10f, tl.y + 14f), Size(w, h))
    // Harbor warehouse on right half
    drawRect(Color(0xFFE6EDF2), Offset(tl.x + 76f, tl.y + 44f), Size(w - 76f, h - 44f))
    drawRect(SepiaOutline, Offset(tl.x + 76f, tl.y + 44f), Size(w - 76f, h - 44f), style = Stroke(3.5f))
    drawRect(Color(0xFF3E78A8), Offset(tl.x + 68f, tl.y + 18f), Size(w - 60f, 30f))
    drawRect(SepiaOutline, Offset(tl.x + 68f, tl.y + 18f), Size(w - 60f, 30f), style = Stroke(3.5f))
    // Iconic Red-and-White Striped Lighthouse (Mercusuar) on left half!
    val lx = tl.x + 36f
    val beamAngle = sin(t * 1.4f) * 0.55f
    // Sweeping golden lighthouse spotlight cone
    val beam = Path().apply {
        moveTo(lx, tl.y + 4f)
        lineTo(lx + cos(beamAngle) * 150f, tl.y + 4f + sin(beamAngle) * 110f - 28f)
        lineTo(lx + cos(beamAngle) * 150f, tl.y + 4f + sin(beamAngle) * 110f + 28f)
        close()
    }
    drawPath(beam, KairoGoldBright.copy(alpha = 0.26f))
    // Striped lighthouse tower body
    for (band in 0..4) {
        val bc = if (band % 2 == 0) KairoCoral else Color.White
        drawRect(bc, Offset(lx - 22f, tl.y + 18f + band * 25f), Size(44f, 25f))
    }
    drawRect(SepiaOutline, Offset(lx - 22f, tl.y + 18f), Size(44f, 125f), style = Stroke(3.5f))
    // Glowing lantern dome
    drawCircle(KairoGoldBright, 16f, Offset(lx, tl.y + 8f))
    drawCircle(SepiaOutline, 16f, Offset(lx, tl.y + 8f), style = Stroke(3f))
    drawRect(KairoCoral, Offset(lx - 18f, tl.y - 10f), Size(36f, 10f))
}

private fun DrawScope.drawHarborCargoDepot(tl: Offset, w: Float, h: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    // Timber harbor dock crane shed & stacked wooden cargo crates
    drawRect(Color(0xFFC89B63), Offset(tl.x, tl.y + 34f), Size(w, h - 34f))
    drawRect(SepiaOutline, Offset(tl.x, tl.y + 34f), Size(w, h - 34f), style = Stroke(4f))
    drawRect(Color(0xFF3E78A8), Offset(tl.x - 8f, tl.y + 6f), Size(w + 16f, 34f))
    drawRect(SepiaOutline, Offset(tl.x - 8f, tl.y + 6f), Size(w + 16f, 34f), style = Stroke(4f))
    // Stacked cargo crates with X-bracing
    listOf(Offset(tl.x + 18f, tl.y + h - 46f), Offset(tl.x + 76f, tl.y + h - 46f), Offset(tl.x + 134f, tl.y + h - 46f)).forEach { p ->
        drawRect(Color(0xFFD9A66A), p, Size(44f, 40f))
        drawRect(SepiaOutline, p, Size(44f, 40f), style = Stroke(3f))
        drawLine(SepiaOutline, p, Offset(p.x + 44f, p.y + 40f), 2.5f)
        drawLine(SepiaOutline, Offset(p.x + 44f, p.y), Offset(p.x, p.y + 40f), 2.5f)
    }
}

private fun DrawScope.drawDockedPinisiShipHarbor(tl: Offset, w: Float, h: Float, waterCol: Color, t: Float) {
    // Open turquoise harbor slip blending seamlessly with the southern sea
    drawRect(waterCol, tl, Size(w, h))
    val bob = sin(t * 2.4f + tl.x * 0.01f) * 5f
    val shipTop = tl.y + 30f
    val shipH = minOf(h * 0.52f, 185f)
    // Gently bobbing Traditional Nusantara Pinisi Sailing Ship!
    val hull = Path().apply {
        moveTo(tl.x + 28f, shipTop + shipH * 0.62f + bob)
        lineTo(tl.x + w - 24f, shipTop + shipH * 0.62f + bob)
        lineTo(tl.x + w - 48f, shipTop + shipH * 0.86f + bob)
        lineTo(tl.x + 52f, shipTop + shipH * 0.86f + bob)
        close()
    }
    drawPath(hull, LeatherWarm)
    drawPath(hull, SepiaOutline, style = Stroke(3.5f))
    // Twin masts + billowing cream Nusantara sails
    drawRect(RoofWood, Offset(tl.x + w * 0.38f, shipTop + 12f + bob), Size(7f, shipH * 0.54f))
    drawRect(RoofWood, Offset(tl.x + w * 0.64f, shipTop + 20f + bob), Size(6f, shipH * 0.46f))
    val sail1 = Path().apply {
        moveTo(tl.x + w * 0.40f, shipTop + 14f + bob)
        lineTo(tl.x + w * 0.60f, shipTop + 38f + bob)
        lineTo(tl.x + w * 0.40f, shipTop + shipH * 0.58f + bob)
        close()
    }
    val sail2 = Path().apply {
        moveTo(tl.x + w * 0.66f, shipTop + 22f + bob)
        lineTo(tl.x + w * 0.86f, shipTop + 44f + bob)
        lineTo(tl.x + w * 0.66f, shipTop + shipH * 0.58f + bob)
        close()
    }
    drawPath(sail1, Color(0xFFFFF8E8))
    drawPath(sail1, SepiaOutline, style = Stroke(2.8f))
    drawPath(sail2, KairoGoldSoftLocal)
    drawPath(sail2, SepiaOutline, style = Stroke(2.8f))
    // White water wake ripples + floating red-white harbor buoy in lower slip!
    drawLine(Color.White.copy(alpha = 0.8f), Offset(tl.x + 36f, shipTop + shipH * 0.92f), Offset(tl.x + w - 36f, shipTop + shipH * 0.92f), 4f)
    if (h > 240f) {
        val buoyY = tl.y + h * 0.76f + sin(t * 3.1f + tl.x) * 4f
        val buoyX = tl.x + w * 0.52f
        drawOval(Color.White.copy(alpha = 0.45f), Offset(buoyX - 24f, buoyY + 8f), Size(48f, 14f))
        drawCircle(KairoCoral, 14f, Offset(buoyX, buoyY))
        drawCircle(Color.White, 7f, Offset(buoyX, buoyY))
        drawCircle(SepiaOutline, 14f, Offset(buoyX, buoyY), style = Stroke(2.8f))
    }
}

private fun DrawScope.drawSubakRiverSegment(tl: Offset, w: Float, h: Float, waterCol: Color, t: Float) {
    // Seamless vertical mountain Subak river obstacle with white water foam & mossy bank boulders
    drawRect(waterCol, tl, Size(w, h))
    val shimmerCount = (h / 55f).toInt().coerceAtLeast(2)
    for (i in 0 until shimmerCount) {
        val flow = (t * 48f + i * 52f) % h
        val sy = tl.y + flow
        val sx = tl.x + 18f + (i % 3) * 26f
        drawLine(
            Color.White.copy(alpha = 0.74f),
            Offset(sx, sy),
            Offset(sx, (sy + 24f).coerceAtMost(tl.y + h - 4f)),
            3.5f,
            cap = StrokeCap.Round
        )
    }
    // River stepping stones / lotus leaves near bank edges
    drawCircle(Color(0xFF4CA86B), 10f, Offset(tl.x + 16f, tl.y + h * 0.35f))
    drawCircle(SepiaOutline, 10f, Offset(tl.x + 16f, tl.y + h * 0.35f), style = Stroke(2f))
    drawCircle(Color(0xFF8C9E9A), 9f, Offset(tl.x + w - 16f, tl.y + h * 0.72f))
    drawCircle(SepiaOutline, 9f, Offset(tl.x + w - 16f, tl.y + h * 0.72f), style = Stroke(2f))
}

private fun DrawScope.drawCurvedCoconutPalm(tl: Offset, w: Float, h: Float, t: Float) {
    val sway = sin(t * 2.5f + tl.x) * 4f
    val bx = tl.x + w * 0.5f
    val by = tl.y + h * 0.88f
    drawOval(SepiaShadow, Offset(tl.x + 12f, by - 8f), Size(w - 24f, 18f))
    // Curved segmented palm trunk
    drawLine(LeatherWarm, Offset(bx - 4f, by), Offset(bx + 8f + sway, tl.y + h * 0.30f), 14f, cap = StrokeCap.Round)
    drawLine(SepiaOutline, Offset(bx - 4f, by), Offset(bx + 8f + sway, tl.y + h * 0.30f), 14f, cap = StrokeCap.Round)
    drawLine(Color(0xFFC49464), Offset(bx - 4f, by), Offset(bx + 8f + sway, tl.y + h * 0.30f), 9f, cap = StrokeCap.Round)
    // 5 lush arching palm fronds
    val top = Offset(bx + 8f + sway, tl.y + h * 0.28f)
    for (f in 0..4) {
        val ang = -2.7f + f * 0.68f
        val end = Offset(top.x + cos(ang) * 34f, top.y + sin(ang) * 26f + 6f)
        drawLine(Color(0xFF4CA86B), top, end, 10f, cap = StrokeCap.Round)
        drawLine(Color(0xFF7CD68C), top, end, 4f, cap = StrokeCap.Round)
    }
    // Cluster of coconuts!
    drawCircle(RoofWood, 5.5f, Offset(top.x - 5f, top.y + 6f))
    drawCircle(RoofWood, 5.5f, Offset(top.x + 5f, top.y + 7f))
}

// ---------- GRADE 4: LEMBAH PECAHAN & UKUR ----------
private fun DrawScope.drawHighlandStiltHouse(tl: Offset, w: Float, h: Float, roofCol: Color) {
    drawRect(SepiaShadow, Offset(tl.x + 10f, tl.y + 14f), Size(w, h))
    // Highland wooden stilts + stone steps
    for (p in 0..3) {
        drawRect(RoofWood, Offset(tl.x + 20f + p * ((w - 52f) / 3f), tl.y + h - 24f), Size(12f, 24f))
    }
    drawRect(Color(0xFFF3E4C8), Offset(tl.x + 12f, tl.y + h * 0.44f), Size(w - 24f, h * 0.44f))
    drawRect(SepiaOutline, Offset(tl.x + 12f, tl.y + h * 0.44f), Size(w - 24f, h * 0.44f), style = Stroke(3.5f))
    // Steep horn-tipped highland Minang/Toraja-inspired curved gable roof!
    val curvedRoof = Path().apply {
        moveTo(tl.x - 16f, tl.y + h * 0.50f)
        lineTo(tl.x + 4f, tl.y - 6f)
        quadraticTo(tl.x + w * 0.5f, tl.y + 34f, tl.x + w - 4f, tl.y - 6f)
        lineTo(tl.x + w + 16f, tl.y + h * 0.50f)
        close()
    }
    drawPath(curvedRoof, roofCol)
    drawPath(curvedRoof, SepiaOutline, style = Stroke(4f))
    // Wooden balcony rail & glowing window
    drawRect(KairoGoldBright, Offset(tl.x + w * 0.36f, tl.y + h * 0.54f), Size(w * 0.28f, 24f))
    drawRect(SepiaOutline, Offset(tl.x + w * 0.36f, tl.y + h * 0.54f), Size(w * 0.28f, 24f), style = Stroke(2.5f))
}

private fun DrawScope.drawSubakWaterwheelMill(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    // Stone irrigation mill house
    drawRect(Color(0xFFD6CEBE), Offset(tl.x + 56f, tl.y + 34f), Size(w - 56f, h - 34f))
    drawRect(SepiaOutline, Offset(tl.x + 56f, tl.y + 34f), Size(w - 56f, h - 34f), style = Stroke(3.5f))
    drawRect(KairoTeal, Offset(tl.x + 48f, tl.y + 6f), Size(w - 40f, 34f))
    drawRect(SepiaOutline, Offset(tl.x + 48f, tl.y + 6f), Size(w - 40f, 34f), style = Stroke(3.5f))
    // Spinning wooden Kincir Air Subak (Waterwheel!) on left side
    val wc = Offset(tl.x + 38f, tl.y + h * 0.58f)
    val wr = 38f
    drawCircle(Color(0xFF6BC7C2).copy(alpha = 0.7f), 26f, Offset(wc.x, tl.y + h - 8f))
    drawCircle(LeatherWarm, wr, wc, style = Stroke(7f))
    drawCircle(SepiaOutline, wr, wc, style = Stroke(2.5f))
    for (spoke in 0 until 8) {
        val ang = t * 1.8f + spoke * 0.7854f
        drawLine(RoofWood, wc, Offset(wc.x + cos(ang) * wr, wc.y + sin(ang) * wr), 5f)
        drawCircle(Color.White.copy(alpha = 0.85f), 4f, Offset(wc.x + cos(ang) * (wr + 3f), wc.y + sin(ang) * (wr + 3f)))
    }
    drawCircle(KairoGoldBright, 9f, wc)
    drawCircle(SepiaOutline, 9f, wc, style = Stroke(2.5f))
}

private fun DrawScope.drawConiferPineTree(tl: Offset, w: Float, h: Float, t: Float) {
    val sway = sin(t * 2.0f + tl.x) * 2.5f
    val cx = tl.x + w * 0.5f
    drawOval(SepiaShadow, Offset(tl.x + 12f, tl.y + h * 0.78f), Size(w - 24f, h * 0.22f))
    drawRect(RoofWood, Offset(cx - 8f, tl.y + h * 0.66f), Size(16f, h * 0.26f))
    // 3 stacked pointed conifer pine tiers!
    val tiers = listOf(
        Triple(tl.y + h * 0.70f, tl.y + h * 0.34f, w * 0.46f),
        Triple(tl.y + h * 0.48f, tl.y + h * 0.16f, w * 0.38f),
        Triple(tl.y + h * 0.28f, tl.y - 4f, w * 0.28f)
    )
    tiers.forEachIndexed { idx, (baseY, tipY, halfW) ->
        val p = Path().apply {
            moveTo(cx + sway * (idx + 1) * 0.4f, tipY)
            lineTo(cx - halfW, baseY)
            lineTo(cx + halfW, baseY)
            close()
        }
        drawPath(p, if (idx == 2) Color(0xFF42A88B) else Color(0xFF2E856E))
        drawPath(p, SepiaOutline, style = Stroke(3f))
    }
}

// ---------- GRADE 5: MENARA RASIO & DESIMAL ----------
private fun DrawScope.drawObservatoryDome(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 10f, tl.y + 14f), Size(w, h))
    // Classical sandstone observatory base with arched entrance
    drawRect(Color(0xFFEDE6D8), Offset(tl.x + 10f, tl.y + h * 0.48f), Size(w - 20f, h * 0.52f))
    drawRect(SepiaOutline, Offset(tl.x + 10f, tl.y + h * 0.48f), Size(w - 20f, h * 0.52f), style = Stroke(4f))
    // Blue & gold arched astronomical dome!
    drawArc(
        color = Color(0xFF4A448A),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(tl.x + 6f, tl.y - 12f),
        size = Size(w - 12f, h * 1.24f)
    )
    drawArc(
        color = SepiaOutline,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(tl.x + 6f, tl.y - 12f),
        size = Size(w - 12f, h * 1.24f),
        style = Stroke(4f)
    )
    // Golden dome ribs & protruding brass telescope!
    drawLine(KairoGoldBright, Offset(tl.x + w * 0.5f, tl.y - 12f), Offset(tl.x + w * 0.5f, tl.y + h * 0.48f), 5f)
    val tilt = sin(t * 1.2f) * 6f
    drawLine(KairoGold, Offset(tl.x + w * 0.54f, tl.y + 24f), Offset(tl.x + w + 16f, tl.y - 10f + tilt), 14f, cap = StrokeCap.Round)
    drawLine(SepiaOutline, Offset(tl.x + w * 0.54f, tl.y + 24f), Offset(tl.x + w + 16f, tl.y - 10f + tilt), 3f)
    drawCircle(KairoSky, 9f, Offset(tl.x + w + 16f, tl.y - 10f + tilt))
    // Arched door
    drawRoundRect(Color(0xFF5D5499), Offset(tl.x + w * 0.40f, tl.y + h - 46f), Size(40f, 46f), CornerRadius(18f, 18f))
    drawRoundRect(SepiaOutline, Offset(tl.x + w * 0.40f, tl.y + h - 46f), Size(40f, 46f), CornerRadius(18f, 18f), style = Stroke(3f))
}

private fun DrawScope.drawStarChartPavilion(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    // Fluted marble columns + celestial roof + glowing rotating orrery orb!
    drawRect(Color(0xFFF2ECE0), Offset(tl.x + 8f, tl.y + h - 22f), Size(w - 16f, 22f))
    for (i in 0..3) {
        val px = tl.x + 18f + i * ((w - 52f) / 3f)
        drawRect(Color(0xFFF6F1E6), Offset(px, tl.y + 38f), Size(16f, h - 58f))
        drawRect(SepiaOutline, Offset(px, tl.y + 38f), Size(16f, h - 58f), style = Stroke(2.5f))
    }
    drawRect(Color(0xFF6B5BA6), Offset(tl.x - 6f, tl.y + 10f), Size(w + 12f, 30f))
    drawRect(KairoGoldBright, Offset(tl.x + 12f, tl.y + 22f), Size(w - 24f, 6f))
    drawRect(SepiaOutline, Offset(tl.x - 6f, tl.y + 10f), Size(w + 12f, 30f), style = Stroke(3.5f))
    val glow = 0.7f + 0.3f * sin(t * 3.5f)
    drawCircle(KairoGoldBright.copy(alpha = glow), 16f, Offset(tl.x + w * 0.5f, tl.y + h * 0.56f))
    drawCircle(KairoSky, 10f, Offset(tl.x + w * 0.5f, tl.y + h * 0.56f))
}

private fun DrawScope.drawStarryMirrorPool(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(KairoGold, Offset(tl.x - 5f, tl.y - 5f), Size(w + 10f, h + 10f))
    drawRect(Color(0xFF2D3566), tl, Size(w, h))
    drawRect(SepiaOutline, tl, Size(w, h), style = Stroke(4f))
    // Twinkling reflected constellations inside the mirror pool!
    for (s in 0..7) {
        val sx = tl.x + 24f + ((s * 57) % (w.toInt() - 48).coerceAtLeast(20))
        val sy = tl.y + 22f + ((s * 39) % (h.toInt() - 44).coerceAtLeast(20))
        val pulse = 0.4f + 0.6f * ((sin(t * 3.8f + s) + 1f) * 0.5f)
        drawCircle(KairoGoldBright.copy(alpha = pulse), 4.5f, Offset(sx, sy))
    }
    drawCircle(Color(0xFFFFF8DC).copy(alpha = 0.8f), 16f, Offset(tl.x + w * 0.72f, tl.y + h * 0.44f))
    drawCircle(Color(0xFF2D3566), 13f, Offset(tl.x + w * 0.72f + 6f, tl.y + h * 0.44f - 4f))
}

private fun DrawScope.drawFloatingCrystalObelisk(tl: Offset, w: Float, h: Float, t: Float) {
    val floatY = sin(t * 2.8f + tl.x) * 5f
    val cx = tl.x + w * 0.5f
    drawOval(SepiaShadow, Offset(tl.x + 14f, tl.y + h * 0.76f), Size(w - 28f, 16f))
    drawRect(Color(0xFFD6CEBE), Offset(cx - 18f, tl.y + h * 0.66f), Size(36f, 20f))
    drawRect(SepiaOutline, Offset(cx - 18f, tl.y + h * 0.66f), Size(36f, 20f), style = Stroke(2.5f))
    val crystal = Path().apply {
        moveTo(cx, tl.y + 4f + floatY)
        lineTo(cx + 18f, tl.y + h * 0.36f + floatY)
        lineTo(cx, tl.y + h * 0.60f + floatY)
        lineTo(cx - 18f, tl.y + h * 0.36f + floatY)
        close()
    }
    drawPath(crystal, KairoLavender)
    drawPath(crystal, SepiaOutline, style = Stroke(3f))
    drawCircle(KairoGoldBright, 6f, Offset(cx, tl.y + h * 0.34f + floatY))
}

private fun DrawScope.drawObservatoryMarblePillarCluster(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    drawRect(Color(0xFFDDD6E8), tl, Size(w, h))
    drawRect(KairoGold, Offset(tl.x, tl.y), Size(w, 26f))
    drawRect(SepiaOutline, tl, Size(w, h), style = Stroke(4f))
    for (p in 0..2) {
        val px = tl.x + 22f + p * 68f
        drawRect(Color(0xFFF6F2FA), Offset(px, tl.y + 26f), Size(36f, h - 42f))
        drawRect(SepiaOutline, Offset(px, tl.y + 26f), Size(36f, h - 42f), style = Stroke(2.5f))
    }
    val pulse = 0.65f + 0.35f * sin(t * 3f)
    drawCircle(KairoGoldBright.copy(alpha = pulse), 12f, Offset(tl.x + w * 0.5f, tl.y + 13f))
}

// ---------- GRADE 6: BENTENG PUNCAK LOGIKA ----------
private fun DrawScope.drawCloudFortressKeep(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 10f, tl.y + 14f), Size(w, h))
    // White marble fortress walls with golden inlays
    drawRect(Color(0xFFF6F2E9), Offset(tl.x, tl.y + 24f), Size(w, h - 24f))
    drawRect(SepiaOutline, Offset(tl.x, tl.y + 24f), Size(w, h - 24f), style = Stroke(4f))
    // Crenellated Castle Battlements along top!
    val teeth = 5
    val tw = w / (teeth * 2 - 1)
    for (i in 0 until teeth) {
        drawRect(Color(0xFFF6F2E9), Offset(tl.x + i * tw * 2f, tl.y + 4f), Size(tw + 2f, 22f))
        drawRect(SepiaOutline, Offset(tl.x + i * tw * 2f, tl.y + 4f), Size(tw + 2f, 22f), style = Stroke(3f))
    }
    // Royal Arched Fortress Gate + Waving Gold Pennant Flags!
    drawRoundRect(Color(0xFF2D496E), Offset(tl.x + w * 0.36f, tl.y + h - 54f), Size(w * 0.28f, 54f), CornerRadius(24f, 24f))
    drawRoundRect(KairoGoldBright, Offset(tl.x + w * 0.36f, tl.y + h - 54f), Size(w * 0.28f, 54f), CornerRadius(24f, 24f), style = Stroke(3.5f))
    val flagWave = sin(t * 4.2f) * 5f
    drawLine(KairoGold, Offset(tl.x + 16f, tl.y + 4f), Offset(tl.x + 16f, tl.y - 30f), 4f)
    val flag = Path().apply {
        moveTo(tl.x + 18f, tl.y - 30f)
        lineTo(tl.x + 54f, tl.y - 22f + flagWave)
        lineTo(tl.x + 18f, tl.y - 12f)
        close()
    }
    drawPath(flag, KairoGoldBright)
    drawPath(flag, SepiaOutline, style = Stroke(2.2f))
}

private fun DrawScope.drawCrystalBannerTower(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(SepiaShadow, Offset(tl.x + 8f, tl.y + 12f), Size(w, h))
    drawRect(Color(0xFFEAF0F8), Offset(tl.x + 12f, tl.y + 30f), Size(w - 24f, h - 30f))
    drawRect(SepiaOutline, Offset(tl.x + 12f, tl.y + 30f), Size(w - 24f, h - 30f), style = Stroke(4f))
    // Royal navy blue spire roof + twin royal banners
    val spire = Path().apply {
        moveTo(tl.x, tl.y + 36f)
        lineTo(tl.x + w * 0.5f, tl.y - 18f)
        lineTo(tl.x + w, tl.y + 36f)
        close()
    }
    drawPath(spire, Color(0xFF3A5A80))
    drawPath(spire, SepiaOutline, style = Stroke(4f))
    val wave = sin(t * 3.8f) * 3f
    drawRect(KairoGoldBright, Offset(tl.x + 30f, tl.y + 46f), Size(24f, 56f + wave))
    drawRect(KairoGoldBright, Offset(tl.x + w - 54f, tl.y + 46f), Size(24f, 56f - wave))
    drawRect(SepiaOutline, Offset(tl.x + 30f, tl.y + 46f), Size(24f, 56f + wave), style = Stroke(2.5f))
    drawRect(SepiaOutline, Offset(tl.x + w - 54f, tl.y + 46f), Size(24f, 56f - wave), style = Stroke(2.5f))
}

private fun DrawScope.drawSkyCloudFountain(tl: Offset, w: Float, h: Float, t: Float) {
    drawRect(Color(0xFF8CC4E8), tl, Size(w, h))
    drawRect(KairoGoldBright, tl, Size(w, h), style = Stroke(4f))
    val pulse = 0.85f + 0.15f * sin(t * 4f)
    val c = Offset(tl.x + w * 0.5f, tl.y + h * 0.5f)
    drawCircle(Color.White.copy(alpha = 0.72f), 42f * pulse, c)
    drawCircle(KairoSky, 26f, c)
    drawCircle(Color.White, 12f * pulse, c)
}

private fun DrawScope.drawGoldenCloudPillar(tl: Offset, w: Float, h: Float, t: Float) {
    val cx = tl.x + w * 0.5f
    drawOval(Color.White.copy(alpha = 0.85f), Offset(tl.x + 6f, tl.y + h * 0.68f), Size(w - 12f, 24f))
    drawRect(Color(0xFFF6F2E9), Offset(cx - 14f, tl.y + 18f), Size(28f, h * 0.60f))
    drawRect(SepiaOutline, Offset(cx - 14f, tl.y + 18f), Size(28f, h * 0.60f), style = Stroke(3f))
    val glow = 0.7f + 0.3f * sin(t * 4f + tl.x)
    drawCircle(KairoGoldBright.copy(alpha = glow), 14f, Offset(cx, tl.y + 14f))
    drawCircle(SepiaOutline, 14f, Offset(cx, tl.y + 14f), style = Stroke(2.5f))
}

private fun DrawScope.drawFortressBattlementWall(tl: Offset, w: Float, h: Float, t: Float) {
    // Cloud chasm parapet & floating gilded cloud tufts separating the 3 sky-citadel terraces
    val drift = sin(t * 1.4f + tl.y * 0.02f) * 5f
    drawCircle(Color.White.copy(alpha = 0.92f), w * 0.44f, Offset(tl.x + w * 0.5f + drift, tl.y + h * 0.25f))
    drawCircle(Color(0xFFEAF6FF), w * 0.48f, Offset(tl.x + w * 0.5f - drift, tl.y + h * 0.55f))
    drawCircle(Color.White.copy(alpha = 0.90f), w * 0.42f, Offset(tl.x + w * 0.5f + drift * 0.6f, tl.y + h * 0.82f))
    // Central marble sky-pylon with glowing golden crystal lantern
    val pillarW = (w * 0.42f).coerceAtLeast(24f)
    val px = tl.x + (w - pillarW) * 0.5f
    drawRoundRect(Color(0xFFF2ECE1), Offset(px, tl.y + 18f), Size(pillarW, h - 36f), CornerRadius(8f, 8f))
    drawRoundRect(SepiaOutline, Offset(px, tl.y + 18f), Size(pillarW, h - 36f), CornerRadius(8f, 8f), style = Stroke(3f))
    val pulse = 0.7f + 0.3f * sin(t * 3.2f + tl.x)
    drawCircle(KairoGoldBright.copy(alpha = pulse), 11f, Offset(tl.x + w * 0.5f, tl.y + h * 0.5f))
    drawCircle(SepiaOutline, 11f, Offset(tl.x + w * 0.5f, tl.y + h * 0.5f), style = Stroke(2f))
}

// ---------- SHARED SCENIC POND ----------
private fun DrawScope.drawLotusPond(tl: Offset, w: Float, h: Float, waterCol: Color, t: Float) {
    drawRect(Color(0xFFCBBBA0), Offset(tl.x - 6f, tl.y - 6f), Size(w + 12f, h + 12f))
    drawRect(waterCol, tl, Size(w, h))
    drawRect(Color.White.copy(alpha = 0.2f), Offset(tl.x + 4f, tl.y + 4f), Size(w - 8f, 14f))
    drawRect(SepiaOutline, tl, Size(w, h), style = Stroke(4f))
    val shimmerX = sin(t * 2.5f) * 12f
    for (row in 0..2) {
        val ry = tl.y + 28f + row * 38f
        val rx = tl.x + 26f + row * 44f + shimmerX
        drawLine(Color.White.copy(alpha = 0.72f), Offset(rx, ry), Offset(rx + 46f, ry), 4.5f)
    }
    drawCircle(Color(0xFF53A867), 15f, Offset(tl.x + 56f, tl.y + 92f))
    drawCircle(SepiaOutline, 15f, Offset(tl.x + 56f, tl.y + 92f), style = Stroke(2f))
    drawCircle(Color(0xFF53A867), 13f, Offset(tl.x + w - 54f, tl.y + 46f))
    drawCircle(Color(0xFFF29CB0), 7f, Offset(tl.x + w - 54f, tl.y + 46f))
    drawCircle(KairoGoldBright, 3f, Offset(tl.x + w - 54f, tl.y + 46f))
}

// ---------- UNIQUE SCENIC LANDMARKS & OVERHEAD DECOR PER GRADE ----------
private fun DrawScope.drawBiomeScenicLandmarks(region: RegionSpec, t: Float) {
    val lanternPulse = 0.88f + 0.12f * sin(t * 3.4f)
    when (region.grade) {
        1 -> {
            // Wooden garden lantern posts flanking the Y-crossroads & northern orchard path
            listOf(Offset(726f, 480f), Offset(874f, 480f), Offset(726f, 620f), Offset(874f, 620f)).forEach { lp ->
                drawCircle(KairoGoldBright.copy(alpha = 0.35f * lanternPulse), 30f, Offset(lp.x, lp.y - 16f))
                drawRect(RoofWood, Offset(lp.x - 4f, lp.y - 16f), Size(8f, 22f))
                drawRect(KairoGoldBright, Offset(lp.x - 8f, lp.y - 28f), Size(16f, 14f))
                drawRect(SepiaOutline, Offset(lp.x - 8f, lp.y - 28f), Size(16f, 14f), style = Stroke(2.2f))
            }
        }
        2 -> {
            // Overhead festive strings of red & gold bazaar lanterns spanning the West->East Boulevard!
            for (stringX in listOf(360f, 640f, 940f, 1210f)) {
                drawLine(SepiaOutline, Offset(stringX, 452f), Offset(stringX, 590f), 2.5f)
                for (i in 0..3) {
                    val ly = 472f + i * 32f
                    val sway = sin(t * 2.8f + i + stringX) * 4f
                    val col = if (i % 2 == 0) KairoCoral else KairoGoldBright
                    drawCircle(KairoGoldBright.copy(alpha = 0.28f), 14f, Offset(stringX + sway, ly))
                    drawCircle(col, 8f, Offset(stringX + sway, ly))
                    drawCircle(SepiaOutline, 8f, Offset(stringX + sway, ly), style = Stroke(2f))
                }
            }
        }
        3 -> {
            // Harbor wooden mooring bollards & coiled nautical ropes along all 3 pier heads!
            listOf(
                Offset(222f, 452f), Offset(372f, 452f),
                Offset(722f, 452f), Offset(878f, 452f),
                Offset(1228f, 452f), Offset(1382f, 452f)
            ).forEach { bp ->
                drawRect(RoofWood, Offset(bp.x - 9f, bp.y - 14f), Size(18f, 20f))
                drawRect(SepiaOutline, Offset(bp.x - 9f, bp.y - 14f), Size(18f, 20f), style = Stroke(2.5f))
                drawOval(Color(0xFFE8C88A), Offset(bp.x - 13f, bp.y + 1f), Size(26f, 10f), style = Stroke(3.5f))
            }
        }
        4 -> {
            // Carved ancient Nusantara measuring stones (Batu Ukur) flanking both North & South stone bridges
            listOf(
                Offset(724f, 268f), Offset(904f, 268f),
                Offset(724f, 664f), Offset(904f, 664f)
            ).forEach { sp ->
                drawRoundRect(Color(0xFF9EA8A2), Offset(sp.x - 12f, sp.y - 26f), Size(24f, 34f), CornerRadius(6f, 6f))
                drawRoundRect(SepiaOutline, Offset(sp.x - 12f, sp.y - 26f), Size(24f, 34f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                drawLine(Color(0xFF66FFE0), Offset(sp.x - 5f, sp.y - 16f), Offset(sp.x + 5f, sp.y - 16f), 2.5f)
                drawLine(Color(0xFF66FFE0), Offset(sp.x - 5f, sp.y - 8f), Offset(sp.x + 5f, sp.y - 8f), 2.5f)
            }
        }
        5 -> {
            // Glowing floating star crystals orbiting the central Zodiac Sundial Altar
            for (k in 0 until 6) {
                val ang = k * 1.0472f + t * 0.35f
                val cx = 800f + cos(ang) * 145f
                val cy = 520f + sin(ang) * 145f
                drawCircle(KairoGoldBright.copy(alpha = 0.32f * lanternPulse), 20f, Offset(cx, cy))
                drawCircle(Color(0xFFA8E6FF), 7.5f, Offset(cx, cy))
                drawCircle(SepiaOutline, 7.5f, Offset(cx, cy), style = Stroke(2f))
            }
        }
        else -> {
            // Royal golden braziers with blue-gold celestial flame flanking the 2 Sky Bridges & West Throne
            listOf(
                Offset(486f, 434f), Offset(486f, 608f),
                Offset(1018f, 434f), Offset(1018f, 608f),
                Offset(166f, 444f), Offset(166f, 598f)
            ).forEach { fp ->
                val flicker = sin(t * 6f + fp.x + fp.y) * 3f
                drawCircle(KairoGoldBright.copy(alpha = 0.4f), 26f, Offset(fp.x, fp.y - 16f))
                drawRect(KairoGold, Offset(fp.x - 9f, fp.y - 8f), Size(18f, 14f))
                drawRect(SepiaOutline, Offset(fp.x - 9f, fp.y - 8f), Size(18f, 14f), style = Stroke(2.2f))
                drawCircle(Color(0xFFFFE066), 8.5f + flicker * 0.3f, Offset(fp.x, fp.y - 15f))
                drawCircle(Color.White, 4f, Offset(fp.x, fp.y - 17f))
            }
        }
    }
}

/**
 * Draws a crisp miniature architectural emblem for each of the 6 regions (used inside the Read-Only Region Atlas).
 */
fun DrawScope.drawRegionMiniLandmark(grade: Int, unlocked: Boolean) {
    val w = size.width
    val h = size.height
    val bg = when (grade) {
        1 -> Color(0xFFA9D47E)
        2 -> Color(0xFFE7C89A)
        3 -> Color(0xFF5CAAD4)
        4 -> Color(0xFF7CB88B)
        5 -> Color(0xFF4A448A)
        else -> Color(0xFF8CC4E8)
    }
    drawRoundRect(
        color = if (unlocked) bg else Color(0xFFBFB7AB),
        size = size,
        cornerRadius = CornerRadius(12f, 12f)
    )
    val dimAlpha = if (unlocked) 1f else 0.55f
    when (grade) {
        1 -> {
            // Mini Joglo + meadow sun
            drawCircle(KairoGoldBright.copy(alpha = dimAlpha), w * 0.14f, Offset(w * 0.8f, h * 0.24f))
            val roof = Path().apply {
                moveTo(w * 0.16f, h * 0.56f)
                lineTo(w * 0.5f, h * 0.20f)
                lineTo(w * 0.84f, h * 0.56f)
                close()
            }
            drawPath(roof, Color(0xFFD66A4A).copy(alpha = dimAlpha))
            drawRect(WallCream.copy(alpha = dimAlpha), Offset(w * 0.26f, h * 0.56f), Size(w * 0.48f, h * 0.30f))
        }
        2 -> {
            // Striped market awning + red lanterns
            for (i in 0..4) {
                val c = if (i % 2 == 0) KairoCoral else CreamCard
                drawRect(c.copy(alpha = dimAlpha), Offset(w * 0.12f + i * (w * 0.152f), h * 0.22f), Size(w * 0.152f, h * 0.26f))
            }
            drawCircle(KairoCoral.copy(alpha = dimAlpha), w * 0.09f, Offset(w * 0.30f, h * 0.66f))
            drawCircle(KairoGoldBright.copy(alpha = dimAlpha), w * 0.09f, Offset(w * 0.70f, h * 0.66f))
        }
        3 -> {
            // Mini Pinisi sail + lighthouse
            drawRect(Color(0xFFC89B63).copy(alpha = dimAlpha), Offset(0f, h * 0.70f), Size(w, h * 0.30f))
            val sail = Path().apply {
                moveTo(w * 0.44f, h * 0.18f)
                lineTo(w * 0.78f, h * 0.56f)
                lineTo(w * 0.44f, h * 0.64f)
                close()
            }
            drawPath(sail, Color(0xFFFFF8E8).copy(alpha = dimAlpha))
            drawRect(KairoCoral.copy(alpha = dimAlpha), Offset(w * 0.16f, h * 0.26f), Size(w * 0.14f, h * 0.44f))
        }
        4 -> {
            // Highland pine + spinning Subak wheel + river
            drawRect(Color(0xFF6BC7C2).copy(alpha = dimAlpha), Offset(0f, h * 0.68f), Size(w, h * 0.22f))
            drawCircle(LeatherWarm.copy(alpha = dimAlpha), w * 0.22f, Offset(w * 0.62f, h * 0.52f), style = Stroke(4f))
            val pine = Path().apply {
                moveTo(w * 0.26f, h * 0.16f)
                lineTo(w * 0.08f, h * 0.66f)
                lineTo(w * 0.44f, h * 0.66f)
                close()
            }
            drawPath(pine, Color(0xFF2E856E).copy(alpha = dimAlpha))
        }
        5 -> {
            // Blue observatory dome + golden stars
            drawArc(
                color = KairoGoldBright.copy(alpha = dimAlpha),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.18f, h * 0.24f),
                size = Size(w * 0.64f, h * 0.90f)
            )
            drawCircle(Color.White.copy(alpha = dimAlpha), 3.5f, Offset(w * 0.22f, h * 0.22f))
            drawCircle(KairoGoldBright.copy(alpha = dimAlpha), 4f, Offset(w * 0.80f, h * 0.24f))
        }
        else -> {
            // Cloud Fortress crenellations + white clouds
            drawRect(Color(0xFFF6F2E9).copy(alpha = dimAlpha), Offset(w * 0.18f, h * 0.32f), Size(w * 0.64f, h * 0.44f))
            drawRect(KairoGoldBright.copy(alpha = dimAlpha), Offset(w * 0.42f, h * 0.14f), Size(w * 0.16f, h * 0.20f))
            drawCircle(Color.White.copy(alpha = 0.92f), w * 0.20f, Offset(w * 0.22f, h * 0.82f))
            drawCircle(Color.White.copy(alpha = 0.92f), w * 0.24f, Offset(w * 0.55f, h * 0.86f))
            drawCircle(Color.White.copy(alpha = 0.92f), w * 0.20f, Offset(w * 0.82f, h * 0.82f))
        }
    }
    drawRoundRect(
        color = SepiaOutline,
        size = size,
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(3f)
    )
}

private val KairoGoldSoftLocal = Color(0xFFFFF3CE)
