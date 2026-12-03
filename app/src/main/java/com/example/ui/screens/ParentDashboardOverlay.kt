package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.NusaRepository
import com.example.data.local.SaveProfileEntity
import com.example.data.local.SessionLogEntity
import com.example.data.local.TopicMasteryEntity
import com.example.domain.NusaCatalog
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentDashboardOverlay(
    profiles: List<SaveProfileEntity>,
    activeProfile: SaveProfileEntity?,
    topicMasteries: List<TopicMasteryEntity>,
    sessionLogs: List<SessionLogEntity>,
    onSelectProfile: (SaveProfileEntity) -> Unit,
    onExportReport: (asJson: Boolean, onReady: (String) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var unlocked by remember { mutableStateOf(false) }
    var gateInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }

    if (!unlocked) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(CreamCanvas)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            KairoCard(
                containerColor = CreamCard,
                modifier = Modifier.fillMaxWidth(0.56f)
            ) {
                Text(
                    text = "🔐 GERBANG ORANG TUA (ADULT GATE)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KairoLavender
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Jawab soal berikut untuk membuka laporan penguasaan 26 topik dan ekspor data offline:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SepiaMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = KairoGoldSoft,
                        border = BorderStroke(2.dp, SepiaOutline)
                    ) {
                        Text(
                            text = "14 × 6 = ?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SepiaInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                    OutlinedTextField(
                        value = gateInput,
                        onValueChange = {
                            gateInput = it.filter { ch -> ch.isDigit() }
                            gateError = false
                        },
                        label = { Text("Jawaban (84)") },
                        singleLine = true,
                        isError = gateError,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adult_gate_input")
                    )
                }
                if (gateError) {
                    Text(
                        text = "Belum tepat, coba hitung 14 × 6 = 84.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KairoCoral
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KairoButton(
                        text = "← Kembali",
                        onClick = onBack,
                        containerColor = CreamWarm,
                        contentColor = SepiaInk,
                        modifier = Modifier.weight(0.8f)
                    )
                    KairoButton(
                        text = "Buka Dashboard Orang Tua",
                        onClick = {
                            if (gateInput.trim() == "84") unlocked = true else gateError = true
                        },
                        containerColor = KairoLavender,
                        modifier = Modifier.weight(1.4f),
                        testTag = "adult_gate_submit"
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val shownProfile = activeProfile ?: profiles.firstOrNull()
    val masteryByTopic = remember(topicMasteries) { topicMasteries.associateBy { it.topicId } }
    var exportPreview by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamCanvas)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📊 DASHBOARD ORANG TUA • NUSAHITUNG OFFLINE",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SepiaInk
                    )
                    Text(
                        text = "Pantau penguasaan 26 topik Kurikulum Merdeka vs target waktu santai (SCT).",
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted
                    )
                }
                KairoButton(
                    text = "← Kembali",
                    onClick = onBack,
                    containerColor = CreamWarm,
                    contentColor = SepiaInk,
                    testTag = "parent_back_btn"
                )
            }

            if (shownProfile == null) {
                KairoCard(containerColor = CreamCard) {
                    Text(
                        text = "Belum ada profil pemain tersimpan. Buat profil terlebih dahulu dari Menu Utama.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SepiaMuted
                    )
                }
            } else {
                val accTotal = if (shownProfile.totalAttempted > 0) {
                    (shownProfile.totalCorrect * 100) / shownProfile.totalAttempted
                } else 0
                val masteredCount = topicMasteries.count { it.mastered }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left Column: Profile Switcher + KPIs + Export Report (Text / JSON)
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KairoCard(containerColor = CreamCard) {
                            Text("PROFIL ANAK AKTIF", style = MaterialTheme.typography.labelSmall, color = SepiaMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                profiles.take(4).forEach { p ->
                                    val sel = p.profileId == shownProfile.profileId
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) KairoTeal else CreamWarm,
                                        border = BorderStroke(1.5.dp, SepiaOutline),
                                        modifier = Modifier.clickable { onSelectProfile(p) }
                                    ) {
                                        Text(
                                            text = p.playerName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sel) Color.White else SepiaInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ParentKpiBox("Level / EXP", "Lv ${shownProfile.level} (${shownProfile.exp})", KairoTeal, Modifier.weight(1f))
                                ParentKpiBox("Koin Ilmu", "🪙 ${shownProfile.koinIlmu}", KairoGold, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ParentKpiBox("Akurasi", "$accTotal%", KairoLavender, Modifier.weight(1f))
                                ParentKpiBox("Topik Tuntas", "$masteredCount / 26", KairoSky, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Wilayah Terbuka: Kelas 1–${shownProfile.unlockedMaxGrade} • Artefak: ${NusaRepository.parseCsv(shownProfile.unlockedArtifactIds).size}/6",
                                style = MaterialTheme.typography.bodySmall,
                                color = SepiaMuted
                            )
                        }

                        // Export Report Card (Text & JSON)
                        KairoCard(containerColor = KairoTealSoft, borderColor = KairoTeal) {
                            Text(
                                text = "📤 EKSPOR LAPORAN OFFLINE",
                                style = MaterialTheme.typography.labelMedium,
                                color = SepiaInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                KairoButton(
                                    text = "Ringkasan Teks",
                                    onClick = {
                                        onExportReport(false) { txt ->
                                            exportPreview = txt
                                            clipboard.setText(AnnotatedString(txt))
                                            onShowMessage("Ringkasan laporan disalin ke clipboard!")
                                        }
                                    },
                                    containerColor = KairoTeal,
                                    modifier = Modifier.weight(1f),
                                    testTag = "export_text_btn"
                                )
                                KairoButton(
                                    text = "Format JSON",
                                    onClick = {
                                        onExportReport(true) { json ->
                                            exportPreview = json
                                            clipboard.setText(AnnotatedString(json))
                                            onShowMessage("Laporan JSON disalin ke clipboard!")
                                        }
                                    },
                                    containerColor = KairoLavender,
                                    modifier = Modifier.weight(1f),
                                    testTag = "export_json_btn"
                                )
                            }
                            if (exportPreview != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                KairoButton(
                                    text = "Bagikan ke Aplikasi Lain",
                                    onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Laporan Belajar NusaHitung - ${shownProfile.playerName}")
                                            putExtra(Intent.EXTRA_TEXT, exportPreview.orEmpty())
                                        }
                                        context.startActivity(Intent.createChooser(send, "Bagikan Laporan NusaHitung"))
                                    },
                                    containerColor = KairoGold,
                                    contentColor = SepiaInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Right Column: 26-Topic Mastery vs SCT Chart + Recent Session Logs
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                text = "PENGUASAAN 26 TOPIK VS TARGET SCT",
                                style = MaterialTheme.typography.labelMedium,
                                color = SepiaInk
                            )
                        }
                        items(NusaCatalog.topics, key = { it.id }) { spec ->
                            val m = masteryByTopic[spec.id]
                            val pct = m?.bestAccuracyPct ?: 0
                            val avgSec = m?.bestAvgSeconds ?: 0f
                            val fillFrac = (pct / 100f).coerceIn(0f, 1f)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CreamCard,
                                border = BorderStroke(1.5.dp, SepiaOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "[K${spec.grade}] ${spec.title}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = SepiaInk
                                        )
                                        Text(
                                            text = if (m == null) "Belum" else "★${m.bestStars}/3 • $pct%",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (m?.mastered == true) KairoTeal else SepiaMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(CreamWarm)
                                            .border(1.dp, SepiaOutline, RoundedCornerShape(5.dp))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fillFrac)
                                                .height(10.dp)
                                                .background(if (m?.mastered == true) KairoTeal else KairoGold)
                                        )
                                    }
                                    Text(
                                        text = if (m == null) {
                                            "Target SCT: ≤${spec.sctSecondsPerQuestion.toInt()} dtk/soal"
                                        } else {
                                            "Terbaik: ${String.format(Locale.US, "%.1f", avgSec)} dtk/soal vs SCT ${spec.sctSecondsPerQuestion.toInt()} dtk • ${m.attempts} sesi"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SepiaMuted
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "RIWAYAT SESI TERBARU (${sessionLogs.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = SepiaInk
                            )
                        }
                        if (sessionLogs.isEmpty()) {
                            item {
                                Text(
                                    text = "Belum ada riwayat sesi tercatat.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SepiaMuted
                                )
                            }
                        } else {
                            items(sessionLogs.take(12), key = { it.id }) { log ->
                                val timeStr = remember(log.timestampMillis) {
                                    SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(log.timestampMillis))
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CreamWarm,
                                    border = BorderStroke(1.5.dp, SepiaOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "K${log.grade} • ${log.topicLabel} (${log.encounterType})",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = SepiaInk
                                            )
                                            Text(
                                                text = "$timeStr • Skor ${log.correctCount}/${log.totalCount} • ${String.format(Locale.US, "%.1f", log.avgSecondsPerQuestion)}d/soal",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SepiaMuted
                                            )
                                        }
                                        Text(
                                            text = "★${log.starsEarned}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = KairoGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentKpiBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CreamWarm,
        border = BorderStroke(1.5.dp, color)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SepiaMuted)
            Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}
