package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.SaveProfileEntity
import com.example.domain.NusaCatalog
import com.example.domain.RpgEmoticon
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.components.NaraPortraitSprite
import com.example.ui.components.PetPortraitSprite
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoIndigo
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline
import kotlinx.coroutines.delay

@Composable
fun KairosoftSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(600),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1750)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF8FD3E8), Color(0xFFFDF7EA), Color(0xFFA9D47E))
                )
            )
            .clickable { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        KairoCard(
            containerColor = CreamCard,
            modifier = Modifier
                .alpha(alpha)
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NaraPortraitSprite(
                        hijab = NusaCatalog.hijabs.first(),
                        accessoryId = "pita_bintang",
                        emoticon = RpgEmoticon.SEMANGAT,
                        size = 112.dp
                    )
                    PetPortraitSprite(
                        pet = NusaCatalog.pets.first(),
                        size = 64.dp
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = KairoGoldSoft,
                        border = BorderStroke(1.5.dp, SepiaOutline)
                    ) {
                        Text(
                            text = "OFFLINE PIXEL RPG • SD 1–6",
                            style = MaterialTheme.typography.labelSmall,
                            color = SepiaInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = KairoTeal
                    )
                    Text(
                        text = "Petualangan Matematika Nusantara • CPA, Kumon & Sakamoto",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SepiaMuted
                    )
                }
            }
        }
    }
}

@Composable
fun MainMenuScreen(
    profiles: List<SaveProfileEntity>,
    isMuted: Boolean,
    onContinue: () -> Unit,
    onLoadProfile: (SaveProfileEntity) -> Unit,
    onCreateProfile: (String, Int) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onOpenParentDashboard: () -> Unit,
    onToggleMute: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestProfile = profiles.firstOrNull()
    var showProfileModal by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        // Fullscreen Kairosoft world panorama background
        Image(
            painter = painterResource(id = R.drawable.img_world_banner),
            contentDescription = "Latar dunia NusaHitung",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xB8422E24), Color(0x66422E24), Color(0xCC422E24))
                    )
                )
        )

        // Mute toggle top-right
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CreamCard.copy(alpha = 0.92f),
            border = BorderStroke(2.dp, SepiaOutline),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("main_menu_mute")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Nyalakan efek suara" else "Bisukan efek suara",
                    tint = SepiaInk
                )
            }
        }

        // Spacious 2-column landscape layout
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Hero Showcase
            KairoCard(
                containerColor = CreamCard.copy(alpha = 0.94f),
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(0.86f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KairoGoldSoft,
                            border = BorderStroke(1.5.dp, SepiaOutline)
                        ) {
                            Text(
                                text = "100% OFFLINE • TANPA IKLAN • RAMAH ANAK",
                                style = MaterialTheme.typography.labelSmall,
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NusaHitung",
                            style = MaterialTheme.typography.displaySmall,
                            color = KairoTeal
                        )
                        Text(
                            text = "Jelajahi 6 Wilayah Nusantara bersama Syaafi & Pet Companion!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SepiaMuted
                        )
                    }

                    // Live Nara + Active Pet preview
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CreamWarm)
                            .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val previewHijab = NusaCatalog.hijabById(latestProfile?.selectedHijabId ?: "teal")
                        val previewAcc = latestProfile?.selectedAccessoryId ?: "polos"
                        val previewPet = NusaCatalog.petById(latestProfile?.activePetId.orEmpty())
                            ?: NusaCatalog.pets.first()

                        NaraPortraitSprite(
                            hijab = previewHijab,
                            accessoryId = previewAcc,
                            emoticon = RpgEmoticon.SEMANGAT,
                            size = 86.dp
                        )
                        PetPortraitSprite(pet = previewPet, size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            if (latestProfile != null) {
                                val reg = NusaCatalog.regionForGrade(latestProfile.currentRegionGrade)
                                Text(
                                    text = "Profil Terakhir: ${latestProfile.playerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SepiaInk
                                )
                                Text(
                                    text = "Lvl ${latestProfile.level} • 🪙 ${latestProfile.koinIlmu} Koin Ilmu",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KairoTeal
                                )
                                Text(
                                    text = "Wilayah: ${reg.shortTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SepiaMuted
                                )
                            } else {
                                Text(
                                    text = "Halo, Penjelajah Baru!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SepiaInk
                                )
                                Text(
                                    text = "Buat profil lokal untuk menyimpan progres tiap anak (kakak & adik).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SepiaMuted
                                )
                            }
                        }
                    }
                }
            }

            // Right Action Buttons
            KairoCard(
                containerColor = CreamCard.copy(alpha = 0.95f),
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(0.86f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = "MENU UTAMA",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SepiaInk
                    )

                    KairoButton(
                        text = if (latestProfile != null) {
                            "▶ Lanjutkan Petualangan (${latestProfile.playerName})"
                        } else {
                            "▶ Lanjutkan Petualangan (Belum Ada Profil)"
                        },
                        onClick = onContinue,
                        enabled = latestProfile != null,
                        containerColor = KairoTeal,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_continue_button"
                    )

                    KairoButton(
                        text = "👤 Pilih / Buat Profil Baru (${profiles.size} Slot)",
                        onClick = { showProfileModal = true },
                        containerColor = KairoGold,
                        contentColor = SepiaInk,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_profiles_button"
                    )

                    KairoButton(
                        text = "📊 Dashboard Orang Tua",
                        onClick = onOpenParentDashboard,
                        containerColor = KairoLavender,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_parent_button"
                    )

                    KairoButton(
                        text = "🚪 Keluar Game",
                        onClick = onRequestExit,
                        containerColor = KairoCoral,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "menu_exit_button"
                    )
                }
            }
        }
    }

    if (showProfileModal) {
        MultiSlotProfileDialog(
            profiles = profiles,
            onDismiss = { showProfileModal = false },
            onSelectProfile = {
                showProfileModal = false
                onLoadProfile(it)
            },
            onCreateProfile = { name, grade ->
                showProfileModal = false
                onCreateProfile(name, grade)
            },
            onDeleteProfile = onDeleteProfile
        )
    }
}

@Composable
private fun MultiSlotProfileDialog(
    profiles: List<SaveProfileEntity>,
    onDismiss: () -> Unit,
    onSelectProfile: (SaveProfileEntity) -> Unit,
    onCreateProfile: (String, Int) -> Unit,
    onDeleteProfile: (Long) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var selectedGrade by remember { mutableIntStateOf(1) }
    var showPlacementTest by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SaveProfileEntity?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KairoCard(
            containerColor = CreamCanvas,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.88f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PILIH ATAU BUAT PROFIL LOKAL",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SepiaInk
                )
                KairoButton(
                    text = "Tutup",
                    onClick = onDismiss,
                    containerColor = CreamWarm,
                    contentColor = SepiaInk
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left: Existing Multi-Slot Profiles
                Column(modifier = Modifier.weight(1.1f)) {
                    Text(
                        text = "PROFIL TERSIMPAN (${profiles.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = SepiaMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (profiles.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CreamWarm,
                            border = BorderStroke(1.5.dp, SepiaOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada profil tersimpan. Yuk buat profil baru di sebelah kanan!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SepiaMuted,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(profiles, key = { it.profileId }) { prof ->
                                val reg = NusaCatalog.regionForGrade(prof.currentRegionGrade)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CreamCard,
                                    border = BorderStroke(2.dp, SepiaOutline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectProfile(prof) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NaraPortraitSprite(
                                            hijab = NusaCatalog.hijabById(prof.selectedHijabId),
                                            accessoryId = prof.selectedAccessoryId,
                                            size = 54.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = prof.playerName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SepiaInk
                                            )
                                            Text(
                                                text = "Lvl ${prof.level} • 🪙 ${prof.koinIlmu} • ${reg.shortTitle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SepiaMuted
                                            )
                                        }
                                        IconButton(onClick = { pendingDelete = prof }) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Hapus profil ${prof.playerName}",
                                                tint = KairoCoral
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Right: Create New Profile Form
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CreamCard)
                        .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "BUAT PROFIL BARU",
                        style = MaterialTheme.typography.labelMedium,
                        color = KairoTeal
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { if (it.length <= 18) newName = it },
                        label = { Text("Nama Pemain (mis. Syaafi)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_profile_name_input")
                    )
                    Text(
                        text = "Pilih Kelas Awal (Kelas $selectedGrade SD):",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = SepiaInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..6).forEach { g ->
                            val active = g == selectedGrade
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedGrade = g },
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) KairoTeal else CreamWarm,
                                border = BorderStroke(1.5.dp, SepiaOutline)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$g",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else SepiaInk
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = if (selectedGrade == 1) {
                            "Kelas 1 langsung mulai bermain (0 Koin awal — raih koin dari Quest & Monster!)."
                        } else {
                            "Mulai di Kelas $selectedGrade? Jawab 4 soal uji kemampuan Kelas ${selectedGrade - 1} dulu (min. 3 benar)!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedGrade == 1) SepiaMuted else KairoIndigo
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    KairoButton(
                        text = if (selectedGrade == 1) {
                            "✨ Mulai Petualangan (Kelas 1)"
                        } else {
                            "📝 Ikuti Tes Masuk Kelas $selectedGrade"
                        },
                        onClick = {
                            if (selectedGrade == 1) {
                                onCreateProfile(newName.ifBlank { "Syaafi" }, 1)
                            } else {
                                showPlacementTest = true
                            }
                        },
                        containerColor = if (selectedGrade == 1) KairoTeal else KairoGold,
                        contentColor = if (selectedGrade == 1) Color.White else SepiaInk,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "create_profile_submit_button"
                    )
                }
            }
        }
    }

    if (showPlacementTest) {
        PlacementTestDialog(
            playerName = newName.ifBlank { "Syaafi" },
            initialTargetGrade = selectedGrade,
            onDismiss = { showPlacementTest = false },
            onApprovedStartGrade = { approvedGrade ->
                showPlacementTest = false
                onCreateProfile(newName.ifBlank { "Syaafi" }, approvedGrade)
            }
        )
    }

    pendingDelete?.let { prof ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus Profil ${prof.playerName}?") },
            text = { Text("Semua progres, koin, pet, dan artefak pada profil ini akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteProfile(prof.profileId)
                    pendingDelete = null
                }) {
                    Text("Ya, Hapus", color = KairoCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun ExitConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamCard,
        title = {
            Text(
                text = stringResource(id = R.string.exit_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = SepiaInk
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.exit_dialog_message),
                style = MaterialTheme.typography.bodyMedium,
                color = SepiaMuted
            )
        },
        confirmButton = {
            KairoButton(
                text = "Ya, Keluar",
                onClick = onConfirmExit,
                containerColor = KairoCoral,
                testTag = "confirm_exit_button"
            )
        },
        dismissButton = {
            KairoButton(
                text = "Batal",
                onClick = onDismiss,
                containerColor = KairoTealSoft,
                contentColor = SepiaInk
            )
        }
    )
}
