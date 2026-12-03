package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.SaveProfileEntity
import com.example.domain.NusaCatalog
import com.example.domain.RegionBossGateStatus
import com.example.domain.RegionProgressEngine
import com.example.domain.RegionSpec
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.components.drawRegionMiniLandmark
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline

/**
 * Read-Only All-Regions Status Atlas (Hanya Melihat Kondisi Seluruh Wilayah Kelas 1–6).
 * Shows biome landmark preview, lock/unlock status, NPC Quest checklist (x/2),
 * Monster completion (x/3), Boss seal status, Artifact status, and Portal status.
 * Strictly read-only: NO teleport/switch actions inside this view.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegionStatusAtlasDialog(
    profile: SaveProfileEntity,
    onDismiss: () -> Unit
) {
    val unlockedArtifacts = remember(profile.unlockedArtifactIds) {
        RegionProgressEngine.parseCompletedIds(profile.unlockedArtifactIds)
    }
    val regionPairs = remember(profile.completedEntityIds, profile.unlockedArtifactIds) {
        NusaCatalog.regions.map { region ->
            region to RegionProgressEngine.evaluateRegionStatus(
                region = region,
                completedEntityIdsCsv = profile.completedEntityIds,
                unlockedArtifactIdsCsv = profile.unlockedArtifactIds
            )
        }
    }
    val totalClearedNpcs = regionPairs.sumOf { it.second.completedNpcCount }
    val totalAllNpcs = regionPairs.sumOf { it.second.totalNpcCount }
    val totalClearedMonsters = regionPairs.sumOf { it.second.completedMonsterCount }
    val totalAllMonsters = regionPairs.sumOf { it.second.totalMonsterCount }
    val totalDefeatedBosses = regionPairs.count { it.second.isBossDefeated }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KairoCard(
            containerColor = CreamCanvas,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
                .testTag("region_status_atlas_dialog")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🗺️ KONDISI SELURUH WILAYAH NUSANTARA",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SepiaInk
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KairoGoldSoft,
                            border = BorderStroke(1.5.dp, SepiaOutline)
                        ) {
                            Text(
                                text = "👁️ HANYA MELIHAT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "Pantau progres Quest NPC, Monster, Segel Boss & Artefak dari Kelas 1–6. Pindah wilayah tetap lewat Portal di peta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                KairoButton(
                    text = "Tutup",
                    onClick = onDismiss,
                    containerColor = CreamWarm,
                    contentColor = SepiaInk,
                    testTag = "atlas_close_btn"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Global Nusantara Summary Strip (wraps cleanly on compact screens)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CreamCard)
                    .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AtlasSummaryStat("🗺️ Wilayah", "${profile.unlockedMaxGrade}/6", KairoSky)
                AtlasSummaryStat("👤 Quest NPC", "$totalClearedNpcs/$totalAllNpcs", KairoTeal)
                AtlasSummaryStat("👾 Monster", "$totalClearedMonsters/$totalAllMonsters", KairoCoral)
                AtlasSummaryStat("👑 Boss", "$totalDefeatedBosses/6", KairoGold)
                AtlasSummaryStat("🏺 Artefak", "${unlockedArtifacts.size}/6", KairoTeal)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 6 Region Read-Only Cards in 2-column scrollable layout
            val rows = remember(regionPairs) { regionPairs.chunked(2) }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rows) { pairRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pairRow.forEach { (region, status) ->
                            RegionAtlasReadOnlyCard(
                                region = region,
                                status = status,
                                isCurrent = region.grade == profile.currentRegionGrade,
                                isUnlocked = region.grade <= profile.unlockedMaxGrade,
                                isArtifactUnlocked = region.artifact.id in unlockedArtifacts,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pairRow.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AtlasSummaryStat(label: String, value: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = SepiaMuted)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent.copy(alpha = 0.18f),
            border = BorderStroke(1.2.dp, SepiaOutline)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = SepiaInk,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegionAtlasReadOnlyCard(
    region: RegionSpec,
    status: RegionBossGateStatus,
    isCurrent: Boolean,
    isUnlocked: Boolean,
    isArtifactUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val cardBg = when {
        isCurrent -> KairoTealSoft.copy(alpha = 0.65f)
        isUnlocked -> CreamCard
        else -> CreamWarm.copy(alpha = 0.78f)
    }
    val borderCol = when {
        isCurrent -> KairoTeal
        status.isBossDefeated -> KairoGold
        else -> SepiaOutline
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(if (isCurrent) 3.dp else 2.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Distinct architectural mini thumbnail for this region!
                Canvas(modifier = Modifier.size(58.dp)) {
                    drawRegionMiniLandmark(grade = region.grade, unlocked = isUnlocked)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isUnlocked) region.biomeAccent else Color(0xFF9C8D7E),
                            border = BorderStroke(1.2.dp, SepiaOutline)
                        ) {
                            Text(
                                text = "KELAS ${region.grade}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                isCurrent -> KairoTeal
                                isUnlocked -> KairoGoldSoft
                                else -> Color(0xFFE0D6C6)
                            },
                            border = BorderStroke(1.2.dp, SepiaOutline)
                        ) {
                            Text(
                                text = when {
                                    isCurrent -> "📍 LOKASI SAAT INI"
                                    isUnlocked -> "✅ TERBUKA"
                                    else -> "🔒 TERKUNCI"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                                color = if (isCurrent) Color.White else SepiaInk,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = region.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isUnlocked) SepiaInk else SepiaMuted
                    )
                    Text(
                        text = "Artefak: ${if (isArtifactUnlocked) "🏺 ${region.artifact.name} ✓" else "🔒 ${region.artifact.name}"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isArtifactUnlocked) KairoTeal else SepiaMuted
                    )
                }
            }

            // Progress checklist metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChecklistPill(
                    text = "👤 NPC ${status.completedNpcCount}/${status.totalNpcCount}",
                    done = status.completedNpcCount >= status.totalNpcCount,
                    modifier = Modifier.weight(1f)
                )
                ChecklistPill(
                    text = "👾 Monster ${status.completedMonsterCount}/${status.totalMonsterCount}",
                    done = status.completedMonsterCount >= status.totalMonsterCount,
                    modifier = Modifier.weight(1.1f)
                )
                ChecklistPill(
                    text = when {
                        status.isBossDefeated -> "👑 Boss Kalah ✓"
                        status.isBossUnlocked -> "👑 Boss Siap!"
                        else -> "🔒 Boss Segel"
                    },
                    done = status.isBossDefeated,
                    highlightGold = status.isBossUnlocked && !status.isBossDefeated,
                    modifier = Modifier.weight(1.15f)
                )
            }

            // Entity-by-entity read-only checklist chips (NPCs + Monsters)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                status.npcEntities.forEach { npc ->
                    val cleared = npc.id in status.completedNpcIds
                    EntityStatusChip(
                        label = "${if (cleared) "✓" else "○"} ${npc.name}",
                        cleared = cleared
                    )
                }
                status.monsterEntities.forEach { monster ->
                    val cleared = monster.id in status.completedMonsterIds
                    val shortMonsterName = monster.name.removePrefix("Monster Kabut ")
                    EntityStatusChip(
                        label = "${if (cleared) "✓" else "○"} $shortMonsterName",
                        cleared = cleared
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistPill(
    text: String,
    done: Boolean,
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false
) {
    val bg = when {
        done -> Color(0xFFD5F2E5)
        highlightGold -> KairoGoldSoft
        else -> CreamWarm
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.2.dp, if (done) KairoTeal else SepiaOutline)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
                color = SepiaInk
            )
        }
    }
}

@Composable
private fun EntityStatusChip(label: String, cleared: Boolean) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (cleared) Color(0xFFDFF6EC) else Color(0xFFF6EFE2),
        border = BorderStroke(1.dp, if (cleared) KairoTeal else SepiaOutline.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = if (cleared) FontWeight.Bold else FontWeight.Medium),
            color = if (cleared) KairoTeal else SepiaMuted,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
