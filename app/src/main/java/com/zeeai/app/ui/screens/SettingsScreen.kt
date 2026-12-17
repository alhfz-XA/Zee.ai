package com.zeeai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeeai.app.data.AiModelOption
import com.zeeai.app.data.SavedMemory
import com.zeeai.app.data.UserSettings
import com.zeeai.app.ui.components.ContrastHalfCircleIcon
import com.zeeai.app.ui.components.CrescentMoonLineIcon
import com.zeeai.app.ui.components.FloatingCard
import com.zeeai.app.ui.components.FloatingCircleButton
import com.zeeai.app.ui.components.SunLineIcon
import com.zeeai.app.ui.theme.LocalZeePalette
import com.zeeai.app.ui.theme.PlusJakartaSans
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    availableModels: List<AiModelOption>,
    savedMemories: List<SavedMemory>,
    onBack: () -> Unit,
    onSelectModel: (AiModelOption) -> Unit,
    onSelectSpeakingStyle: (String) -> Unit,
    onSelectAppearance: (String) -> Unit,
    onToggleMemory: (Boolean) -> Unit,
    onLoadMemories: () -> Unit,
    onDeleteMemory: (String) -> Unit,
    onThemeModeChange: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val palette = LocalZeePalette.current
    var showMemoryDialog by remember { mutableStateOf(false) }

    val speakingStyles = listOf(
        "Kasual", "Ramah",
        "Efisien", "Lugas",
        "Profesional", "Sinis"
    )
    val appearanceStyles = listOf(
        "Neumorphism Monokrom",
        "Liquid Glass",
        "Minimalism"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top-left grey back arrow in white floating circle
        FloatingCircleButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = palette.iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        // Card 0: Model AI (dynamically fetched from Firebase Functions)
        FloatingCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Model AI:",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )
                if (availableModels.isEmpty()) {
                    Text(
                        text = "Memuat model tersedia...",
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                } else {
                    availableModels.forEach { model ->
                        MonochromeRadioRow(
                            label = model.displayName,
                            selected = settings.selectedModelId == model.id ||
                                (settings.selectedModelId.isEmpty() && model == availableModels.first()),
                            onClick = { onSelectModel(model) }
                        )
                    }
                }
            }
        }

        // Card 1: Gaya Bicara (2 columns, static radio style)
        FloatingCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Gaya Bicara:",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )
                speakingStyles.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { option ->
                            Box(modifier = Modifier.weight(1f)) {
                                MonochromeRadioRow(
                                    label = option,
                                    selected = settings.speakingStyle == option,
                                    onClick = { onSelectSpeakingStyle(option) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Card 2: Tampilan (full text "Neumorphism Monokrom")
        FloatingCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Tampilan:",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )
                appearanceStyles.forEach { style ->
                    MonochromeRadioRow(
                        label = style,
                        selected = settings.appearanceStyle == style,
                        onClick = { onSelectAppearance(style) }
                    )
                }
            }
        }

        // Card 3: Memori Personalisasi Yang Disimpan
        FloatingCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Memori Personalisasi Yang Disimpan",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = settings.memoryEnabled,
                        onCheckedChange = onToggleMemory,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.selectedFill,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = palette.pillBackground,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                FloatingCard(
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLoadMemories()
                            showMemoryDialog = true
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lihat Memo Tersimpan",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        // Card 4: Tema (3-position slider: Terang / Sistem / Gelap)
        FloatingCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tema:",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = palette.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SunLineIcon(color = palette.iconTint)
                    ContrastHalfCircleIcon(color = palette.iconTint)
                    CrescentMoonLineIcon(color = palette.iconTint)
                }

                Slider(
                    value = settings.themeMode.toFloat(),
                    onValueChange = { onThemeModeChange(it.roundToInt()) },
                    valueRange = 0f..2f,
                    steps = 1,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.textPrimary,
                        activeTrackColor = palette.selectedFill,
                        inactiveTrackColor = palette.pillBackground,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Terang", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = palette.textSecondary)
                    Text("Sistem", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = palette.textSecondary)
                    Text("Gelap", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = palette.textSecondary)
                }
            }
        }

        // Bottom: Monochrome dark grey/black "Log out" pill
        FloatingCard(
            cornerRadius = 28.dp,
            surfaceColor = Color(0xFF222222),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable(onClick = onLogout)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Log out",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showMemoryDialog) {
        SavedMemoriesDialog(
            memories = savedMemories,
            onDelete = onDeleteMemory,
            onDismiss = { showMemoryDialog = false }
        )
    }
}

@Composable
private fun MonochromeRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalZeePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) palette.pillBackground else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(palette.cardSurface)
                .border(1.5.dp, palette.selectedFill, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(palette.selectedFill)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun SavedMemoriesDialog(
    memories: List<SavedMemory>,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalZeePalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        title = {
            Text(
                text = "Memo Tersimpan",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        },
        text = {
            if (memories.isEmpty()) {
                Text(
                    text = "Belum ada memori personalisasi yang disimpan.",
                    fontFamily = PlusJakartaSans,
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    memories.forEach { memo ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = memo.fact,
                                fontFamily = PlusJakartaSans,
                                fontSize = 13.sp,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDelete(memo.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = palette.iconTint
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontFamily = PlusJakartaSans, color = palette.textPrimary)
            }
        }
    )
}
