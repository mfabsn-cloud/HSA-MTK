package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.NusaRepository
import com.example.data.local.PetAdoptionResult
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
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoLavenderSoft
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline

@Composable
fun CollectionShopDialog(
    profile: SaveProfileEntity,
    onDismiss: () -> Unit,
    onSelectOrBuyHijab: (String) -> Unit,
    onSelectOrBuyAccessory: (String) -> Unit,
    onAdoptRandomPet: (onResult: (PetAdoptionResult) -> Unit) -> Unit,
    onEquipPet: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=Hijab, 1=Aksesoris, 2=Pet Companion
    var lastAdoptionBanner by remember { mutableStateOf<String?>(null) }

    val hijab = NusaCatalog.hijabById(profile.selectedHijabId)
    val activePet = NusaCatalog.petById(profile.activePetId)
    val unlockedHijabs = remember(profile.unlockedHijabIds) { NusaRepository.parseCsv(profile.unlockedHijabIds).toSet() }
    val unlockedAccs = remember(profile.unlockedAccessoryIds) { NusaRepository.parseCsv(profile.unlockedAccessoryIds).toSet() }
    val ownedPets = remember(profile.ownedPetIds) { NusaRepository.parseCsv(profile.ownedPetIds).toSet() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KairoCard(
            containerColor = CreamCanvas,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🎒 LEMARI KOLEKSI & TOKO",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SepiaInk
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = KairoGoldSoft,
                        border = BorderStroke(1.5.dp, SepiaOutline)
                    ) {
                        Text(
                            text = "🪙 ${profile.koinIlmu} Koin Ilmu",
                            style = MaterialTheme.typography.labelLarge,
                            color = SepiaInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                KairoButton(
                    text = "Tutup",
                    onClick = onDismiss,
                    containerColor = CreamWarm,
                    contentColor = SepiaInk,
                    testTag = "collection_close_btn"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Live Preview Stage (Nara faceless + equipped hijab + equipped accessory + active pet)
                Column(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CreamCard)
                        .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PRATINJAU KARAKTER",
                        style = MaterialTheme.typography.labelSmall,
                        color = KairoTeal
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NaraPortraitSprite(
                            hijab = hijab,
                            accessoryId = profile.selectedAccessoryId,
                            emoticon = RpgEmoticon.SEMANGAT,
                            size = 110.dp
                        )
                        if (activePet != null) {
                            PetPortraitSprite(pet = activePet, size = 60.dp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Hijab: ${hijab.name}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = SepiaInk
                        )
                        Text(
                            text = "Aksesoris: ${NusaCatalog.accessoryById(profile.selectedAccessoryId).name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SepiaMuted
                        )
                        Text(
                            text = "Pet: ${activePet?.name ?: "Belum dipasang"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KairoLavender
                        )
                    }
                }

                // Right Tabs + Items List
                Column(modifier = Modifier.weight(0.65f).fillMaxHeight()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShopTabPill("Hijab (5)", activeTab == 0, { activeTab = 0 }, Modifier.weight(1f))
                        ShopTabPill("Aksesoris (6)", activeTab == 1, { activeTab = 1 }, Modifier.weight(1f))
                        ShopTabPill("Pet Companion (6)", activeTab == 2, { activeTab = 2 }, Modifier.weight(1.2f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    when (activeTab) {
                        0 -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(NusaCatalog.hijabs, key = { it.id }) { item ->
                                    val owned = unlockedHijabs.contains(item.id)
                                    val selected = profile.selectedHijabId == item.id
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) KairoTealSoft else CreamCard,
                                        border = BorderStroke(2.dp, if (selected) KairoTeal else SepiaOutline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectOrBuyHijab(item.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(item.mainColor)
                                                    .border(3.dp, item.trimColor, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.name, style = MaterialTheme.typography.titleMedium, color = SepiaInk)
                                                Text("Langsung mengubah warna hijab Syaafi di peta!", style = MaterialTheme.typography.bodySmall, color = SepiaMuted)
                                            }
                                            PriceBadge(selected = selected, owned = owned, price = item.price)
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(NusaCatalog.accessories, key = { it.id }) { acc ->
                                    val owned = unlockedAccs.contains(acc.id)
                                    val selected = profile.selectedAccessoryId == acc.id
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) KairoTealSoft else CreamCard,
                                        border = BorderStroke(2.dp, if (selected) KairoTeal else SepiaOutline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectOrBuyAccessory(acc.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(acc.accentColor)
                                                    .border(2.dp, SepiaOutline, RoundedCornerShape(10.dp))
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(acc.name, style = MaterialTheme.typography.titleMedium, color = SepiaInk)
                                                Text(acc.description, style = MaterialTheme.typography.bodySmall, color = SepiaMuted)
                                            }
                                            PriceBadge(selected = selected, owned = owned, price = acc.price)
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Random Pet Adoption Box (30 Koin Ilmu, duplicate -> +15 EXP)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = KairoLavenderSoft,
                                    border = BorderStroke(2.dp, KairoLavender),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🐾 Adopsi Pet Acak (${NusaCatalog.PET_ADOPT_COST} Koin Ilmu)",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SepiaInk
                                            )
                                            Text(
                                                text = lastAdoptionBanner ?: "Buka 6 Pet Jinak & Fiktif! Duplikat memberi +${NusaCatalog.PET_DUPLICATE_EXP} EXP.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SepiaMuted
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        KairoButton(
                                            text = "🎲 Adopsi (30 🪙)",
                                            onClick = {
                                                onAdoptRandomPet { res -> lastAdoptionBanner = res.message }
                                            },
                                            containerColor = KairoLavender,
                                            testTag = "adopt_random_pet_btn"
                                        )
                                    }
                                }

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(NusaCatalog.pets, key = { it.id }) { pet ->
                                        val isOwned = ownedPets.contains(pet.id)
                                        val isActive = profile.activePetId == pet.id
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isActive) KairoTealSoft else CreamCard,
                                            border = BorderStroke(2.dp, if (isActive) KairoTeal else SepiaOutline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = isOwned) { onEquipPet(pet.id) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                PetPortraitSprite(pet = pet, size = 48.dp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${pet.name} • ${pet.category}",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = SepiaInk
                                                    )
                                                    Text(
                                                        text = pet.abilityText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = SepiaMuted
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = when {
                                                        isActive -> KairoTeal
                                                        isOwned -> CreamWarm
                                                        else -> Color(0xFFE4D8C5)
                                                    },
                                                    border = BorderStroke(1.5.dp, SepiaOutline)
                                                ) {
                                                    Text(
                                                        text = when {
                                                            isActive -> "AKTIF"
                                                            isOwned -> "BAWA"
                                                            else -> "🔒"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isActive) Color.White else SepiaInk,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
        }
    }
}

@Composable
private fun ShopTabPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (active) KairoTeal else CreamWarm,
        border = BorderStroke(2.dp, SepiaOutline)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) Color.White else SepiaInk
            )
        }
    }
}

@Composable
private fun PriceBadge(selected: Boolean, owned: Boolean, price: Int) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = when {
            selected -> KairoTeal
            owned -> CreamWarm
            else -> KairoGoldSoft
        },
        border = BorderStroke(1.5.dp, SepiaOutline)
    ) {
        Text(
            text = when {
                selected -> "DIPAKAI"
                owned -> "PAKAI"
                else -> "🪙 $price"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else SepiaInk,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun EncyclopediaDialog(
    profile: SaveProfileEntity,
    onDismiss: () -> Unit
) {
    val unlockedArtifacts = remember(profile.unlockedArtifactIds) {
        NusaRepository.parseCsv(profile.unlockedArtifactIds).toSet()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KairoCard(
            containerColor = CreamCanvas,
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .fillMaxHeight(0.88f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📖 ENSIKLOPEDIA ARTEFAK NUSANTARA (${unlockedArtifacts.size}/6)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SepiaInk
                    )
                    Text(
                        text = "Kalahkan Boss Sakamoto di tiap wilayah (min. ★2) untuk membuka fakta matematika budayanya!",
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted
                    )
                }
                KairoButton(
                    text = "Tutup",
                    onClick = onDismiss,
                    containerColor = CreamWarm,
                    contentColor = SepiaInk,
                    testTag = "encyclopedia_close_btn"
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(NusaCatalog.artifacts, key = { it.id }) { art ->
                    val unlocked = unlockedArtifacts.contains(art.id)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (unlocked) CreamCard else CreamWarm.copy(alpha = 0.7f),
                        border = BorderStroke(2.dp, if (unlocked) art.accentColor else SepiaOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (unlocked) art.accentColor else Color(0xFFCBBBA5))
                                    .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unlocked) "🏺" else "🔒",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kelas ${art.grade} • ${art.name} (${art.regionName})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SepiaInk
                                )
                                if (unlocked) {
                                    Text(
                                        text = "Fakta Matematika: ${art.mathFact}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SepiaInk
                                    )
                                    Text(
                                        text = art.culturalNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SepiaMuted
                                    )
                                } else {
                                    Text(
                                        text = "Terkunci — Kalahkan Boss di ${art.regionName} (minimal ★2) untuk membuka artefak ini!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SepiaMuted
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
