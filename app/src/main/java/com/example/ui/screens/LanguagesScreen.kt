package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardSettings
import com.example.haptics.HapticEngine
import com.example.haptics.KeyFeedbackType
import com.example.ime.ImeActivationState
import com.example.ime.ImeStatusHelper
import com.example.keyboard.LanguageDef
import com.example.keyboard.LanguageRegistry
import com.example.keyboard.ScriptGroup
import com.example.keyboard.ui.clearGlassCard
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.EmeraldFrost
import com.example.ui.theme.FrostSecondary
import com.example.ui.theme.FrostTertiary

@Composable
fun LanguagesScreen(
    settings: KeyboardSettings,
    searchQuery: String,
    scriptFilter: ScriptGroup,
    imeStatus: ImeActivationState,
    hapticEngine: HapticEngine,
    onSearchChange: (String) -> Unit,
    onSelectScriptFilter: (ScriptGroup) -> Unit,
    onToggleLanguage: (String) -> Unit,
    onActivateLanguage: (String) -> Unit,
    onEnableAllInScript: (ScriptGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current

    val filteredLanguages = remember(searchQuery, scriptFilter) {
        val q = searchQuery.trim().lowercase()
        LanguageRegistry.allLanguages.filter { lang ->
            val matchesScript = scriptFilter == ScriptGroup.ALL || lang.scriptGroup == scriptFilter
            val matchesQuery = q.isEmpty() ||
                lang.englishName.lowercase().contains(q) ||
                lang.nativeName.lowercase().contains(q) ||
                lang.shortBadge.lowercase().contains(q) ||
                lang.code.lowercase().contains(q)
            matchesScript && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ─── HEADER ───────────────────────────────────────────
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Languages & Setup",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrystalWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${settings.enabledLanguageCodes.size} enabled of ${LanguageRegistry.totalCount} world languages",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FrostSecondary
                )
            }
        }

        // ─── REAL ANDROID IME SETUP CARD ──────────────────────
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clearGlassCard(
                        tint = settings.tint,
                        opacity = 0.13f,
                        borderGlow = settings.borderGlow,
                        cornerRadius = 22.dp
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) {
                                    EmeraldFrost.copy(alpha = 0.22f)
                                } else {
                                    settings.tint.accent.copy(alpha = 0.18f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) Icons.Default.CheckCircle else Icons.Default.Keyboard,
                            contentDescription = null,
                            tint = if (imeStatus == ImeActivationState.ACTIVE_DEFAULT) EmeraldFrost else settings.tint.accent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (imeStatus) {
                                ImeActivationState.ACTIVE_DEFAULT -> "Goat Keyboard is Active"
                                ImeActivationState.ENABLED_NOT_DEFAULT -> "Ready to Switch"
                                ImeActivationState.DISABLED -> "Use System-Wide"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = CrystalWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = when (imeStatus) {
                                ImeActivationState.ACTIVE_DEFAULT -> "Your clear glass keyboard is active across Android."
                                ImeActivationState.ENABLED_NOT_DEFAULT -> "Select Goat Keyboard from the input picker."
                                ImeActivationState.DISABLED -> "Enable in Android Keyboard Settings, then switch."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostSecondary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                            ImeStatusHelper.openImeSettings(context)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = settings.tint.accent,
                            contentColor = Color(0xFF060A14)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ime_enable_button")
                    ) {
                        Text("1. Enable", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            hapticEngine.perform(KeyFeedbackType.MODIFIER_TAP, settings, view)
                            ImeStatusHelper.showImePicker(context)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, settings.tint.rimGlow.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrystalWhite),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ime_switch_button")
                    ) {
                        Text("2. Select", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // ─── ENABLED LANGUAGE QUICK BAR ───────────────────────
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Active Deck (tap to switch)",
                    style = MaterialTheme.typography.labelLarge,
                    color = FrostSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    settings.enabledLanguageCodes.forEach { code ->
                        val lang = LanguageRegistry.getByCode(code)
                        val isActive = code == settings.activeLanguageCode
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isActive) settings.tint.accent.copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    0.9.dp,
                                    if (isActive) settings.tint.accent else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                                    onActivateLanguage(code)
                                }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = lang.shortBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) settings.tint.accent else FrostSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrystalWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // ─── SEARCH BAR ───────────────────────────────────────
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Search ${LanguageRegistry.totalCount} languages (Hindi, Arabic, Korean…)",
                        color = FrostTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = settings.tint.accent
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = FrostSecondary
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = settings.tint.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = CrystalWhite,
                    unfocusedTextColor = CrystalWhite,
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                    cursorColor = settings.tint.accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_search_input")
            )
        }

        // ─── SCRIPT FILTER CHIPS + ENABLE ALL ─────────────────
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScriptGroup.entries.forEach { group ->
                        val selected = group == scriptFilter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) settings.tint.accent.copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.07f)
                                )
                                .border(
                                    0.9.dp,
                                    if (selected) settings.tint.accent else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                                    onSelectScriptFilter(group)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("script_filter_${group.name.lowercase()}")
                        ) {
                            Text(
                                text = group.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) settings.tint.accent else CrystalWhite
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredLanguages.size} languages shown",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostTertiary
                    )
                    Text(
                        text = "Enable all ${scriptFilter.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = settings.tint.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                                onEnableAllInScript(scriptFilter)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("enable_all_script_button")
                    )
                }
            }
        }

        // ─── LANGUAGE CATALOG LIST ────────────────────────────
        items(filteredLanguages, key = { it.code }) { lang ->
            val enabled = settings.enabledLanguageCodes.contains(lang.code)
            val isActive = settings.activeLanguageCode == lang.code
            LanguageRowCard(
                lang = lang,
                enabled = enabled,
                isActive = isActive,
                settings = settings,
                onActivate = {
                    hapticEngine.perform(KeyFeedbackType.LANG_SWITCH, settings, view)
                    onActivateLanguage(lang.code)
                },
                onToggle = {
                    hapticEngine.perform(KeyFeedbackType.KEY_TAP, settings, view)
                    onToggleLanguage(lang.code)
                }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LanguageRowCard(
    lang: LanguageDef,
    enabled: Boolean,
    isActive: Boolean,
    settings: KeyboardSettings,
    onActivate: () -> Unit,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearGlassCard(
                tint = settings.tint,
                opacity = if (isActive) 0.17f else 0.08f,
                borderGlow = if (isActive) 1.0f else settings.borderGlow * 0.65f,
                cornerRadius = 18.dp
            )
            .clickable(onClick = onActivate)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("lang_row_${lang.code}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) settings.tint.accent.copy(alpha = 0.25f)
                    else Color.White.copy(alpha = 0.09f)
                )
                .border(
                    0.9.dp,
                    if (isActive) settings.tint.accent else Color.White.copy(alpha = 0.16f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = lang.shortBadge,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) settings.tint.accent else CrystalWhite
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = lang.englishName,
                    style = MaterialTheme.typography.titleSmall,
                    color = CrystalWhite,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (lang.isRtl) {
                    BadgeTag("RTL", settings.tint.accent)
                }
                if (lang.inputHint != null) {
                    BadgeTag(lang.inputHint, FrostSecondary)
                }
            }
            Text(
                text = "${lang.nativeName} · ${lang.scriptGroup.label}",
                style = MaterialTheme.typography.bodySmall,
                color = FrostSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Switch(
            checked = enabled,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF060A14),
                checkedTrackColor = settings.tint.accent,
                uncheckedThumbColor = FrostSecondary,
                uncheckedTrackColor = Color.White.copy(alpha = 0.10f),
                uncheckedBorderColor = Color.White.copy(alpha = 0.20f)
            )
        )
    }
}

@Composable
private fun BadgeTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontSize = 9.sp
        )
    }
}
