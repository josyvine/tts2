package com.vineyard.Tts.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vineyard.Tts.app.model.ApiKeyEntry
import com.vineyard.Tts.app.model.SelectOption
import com.vineyard.Tts.app.model.StudioDefaults
import com.vineyard.Tts.app.ui.TtsStudioUiState
import com.vineyard.Tts.app.ui.components.StudioCard
import com.vineyard.Tts.app.ui.components.StudioDropdownField
import com.vineyard.Tts.app.ui.components.StudioFieldColors
import com.vineyard.Tts.app.ui.components.TypeBadge
import com.vineyard.Tts.app.ui.theme.JetBrainsMono
import com.vineyard.Tts.app.ui.theme.StudioTheme

@Composable
fun SettingsScreen(
    state: TtsStudioUiState,
    onUpdateNewApiKeyInput: (String) -> Unit,
    onToggleKeysCardExpanded: () -> Unit,
    onAddApiKey: () -> Unit,
    onRemoveApiKey: (String) -> Unit,
    onToggleKeyVisibility: () -> Unit,
    onFetchAllLive: () -> Unit,
    onUpdateBaseUrl: (String) -> Unit,
    onRememberKeyChange: (Boolean) -> Unit,
    onClearAllApiKeys: () -> Unit,
    onSelectModel: (String) -> Unit,
    onFetchLiveModels: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectEncoding: (String) -> Unit,
    onUpdateTemperature: (Float) -> Unit,
    onSendTempChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StudioTheme.colors
    val modelOptions = remember(state.models) {
        state.models.map { SelectOption(it.id, it.displayLabel) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Collapsible Gemini API Keys (Auto-Cycle) Pool
        AutoCycleApiKeysCard(
            entries = state.apiKeyEntries,
            nextKeyIndex = state.nextKeyIndex,
            newApiKeyInput = state.newApiKeyInput,
            showApiKey = state.showApiKey,
            isExpanded = state.isKeysCardExpanded,
            isFetchingAll = state.isFetchingAll,
            onToggleExpanded = onToggleKeysCardExpanded,
            onNewKeyInputChange = onUpdateNewApiKeyInput,
            onToggleKeyVisibility = onToggleKeyVisibility,
            onAddKey = onAddApiKey,
            onRemoveKey = onRemoveApiKey,
            onFetchAllLive = onFetchAllLive
        )

        // Card 2: API Connection & Endpoint Settings
        StudioCard {
            Text(
                text = "API Connection",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Connection detail box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (state.isConnected) ext.successBg else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Text(
                    text = state.connectionDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.isConnected) ext.successText else ext.muted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onFetchAllLive,
                enabled = !state.isFetchingAll,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("fetch_live_button")
            ) {
                if (state.isFetchingAll) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Syncing Live Models & Voices…", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Fetch Live Models & Voices", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "API Endpoint Base URL",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = state.baseUrl,
                onValueChange = onUpdateBaseUrl,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(10.dp),
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, fontSize = 12.sp),
                colors = StudioFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("api_base_url_input")
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = buildAnnotatedString {
                    append("Gemini Dedicated TTS requires ")
                    withStyle(SpanStyle(fontFamily = JetBrainsMono, color = MaterialTheme.colorScheme.primary)) {
                        append("v1beta")
                    }
                    append(".")
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.muted
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onRememberKeyChange(!state.rememberKey) }
                    .padding(vertical = 2.dp)
            ) {
                Checkbox(
                    checked = state.rememberKey,
                    onCheckedChange = onRememberKeyChange,
                    modifier = Modifier.testTag("remember_key_checkbox")
                )
                Text(
                    text = "Save API keys locally on this device",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onClearAllApiKeys,
                enabled = state.apiKeyEntries.isNotEmpty() || state.newApiKeyInput.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ext.dangerBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ext.dangerSoft,
                    contentColor = ext.danger
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("clear_api_key_button")
            ) {
                Text("Clear All Saved API Keys", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Card 3: Model Selection (full-width dropdown so long model names never clip)
        StudioCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Model Selection",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Button(
                    onClick = onFetchLiveModels,
                    enabled = !state.isFetchingModels,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.primarySoft,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("refresh_models_button")
                ) {
                    if (state.isFetchingModels) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Models", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Active TTS Model",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            StudioDropdownField(
                selectedValue = state.selectedModelId,
                options = modelOptions,
                onSelected = onSelectModel,
                testTag = "model_select_dropdown",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Card 4: Speech & Audio Configuration
        StudioCard {
            Text(
                text = "Speech & Audio Configuration",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Language Code (BCP-47 Optional)",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            StudioDropdownField(
                selectedValue = state.languageCode,
                options = StudioDefaults.LANGUAGE_OPTIONS,
                onSelected = onSelectLanguage,
                testTag = "language_code_dropdown"
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Output Audio Encoding",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            StudioDropdownField(
                selectedValue = state.audioEncoding,
                options = StudioDefaults.AUDIO_ENCODING_OPTIONS,
                onSelected = onSelectEncoding,
                testTag = "audio_encoding_dropdown"
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Unary Gemini 3.8 requests return WAV. MULAW/ALAW are decoded to playable WAV in the native player.",
                style = MaterialTheme.typography.bodySmall,
                color = ext.muted
            )

            Spacer(modifier = Modifier.height(14.dp))

            val formattedTemp = "%.1f".format(state.temperature)
            Text(
                text = "Temperature ($formattedTemp)",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Slider(
                value = state.temperature,
                onValueChange = onUpdateTemperature,
                valueRange = 0f..2f,
                steps = 19,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("temperature_slider")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSendTempChange(!state.sendTemperature) }
            ) {
                Checkbox(
                    checked = state.sendTemperature,
                    onCheckedChange = onSendTempChange,
                    modifier = Modifier.testTag("send_temp_checkbox")
                )
                Text(
                    text = "Send temperature in payload (legacy 2.5 / 3.1 models)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Gemini 3.8 TTS ignores custom sampling temperature, so it is omitted by default.",
                style = MaterialTheme.typography.bodySmall,
                color = ext.muted
            )
        }
    }
}

@Composable
private fun AutoCycleApiKeysCard(
    entries: List<ApiKeyEntry>,
    nextKeyIndex: Int,
    newApiKeyInput: String,
    showApiKey: Boolean,
    isExpanded: Boolean,
    isFetchingAll: Boolean,
    onToggleExpanded: () -> Unit,
    onNewKeyInputChange: (String) -> Unit,
    onToggleKeyVisibility: () -> Unit,
    onAddKey: () -> Unit,
    onRemoveKey: (String) -> Unit,
    onFetchAllLive: () -> Unit
) {
    val ext = StudioTheme.colors
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "keys_card_chevron"
    )
    val safeNextIdx = if (entries.isEmpty()) 0 else nextKeyIndex.coerceIn(0, entries.lastIndex)
    val nextEntry = entries.getOrNull(safeNextIdx)
    val countLabel = if (entries.size == 1) "1 key" else "${entries.size} keys"

    StudioCard {
        // Collapsible Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleExpanded)
                .testTag("api_keys_card_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gemini API Keys (Auto-Cycle)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (entries.isNotEmpty()) ext.customBadgeBg else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = if (entries.isNotEmpty()) ext.customBadgeText else ext.muted,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Collapse API keys" else "Expand API keys",
                tint = ext.muted,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(chevronRotation)
            )
        }

        // Minimized Summary Preview (when collapsed)
        AnimatedVisibility(
            visible = !isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clickable(onClick = onToggleExpanded)
            ) {
                Text(
                    text = if (nextEntry != null) {
                        "Minimized · Next active: ${nextEntry.maskedKey}"
                    } else {
                        "Minimized · Tap to add AI Studio API keys"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = if (nextEntry != null) JetBrainsMono else MaterialTheme.typography.bodySmall.fontFamily
                    ),
                    color = ext.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        // Expanded Key Pool Editor
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Add multiple AI Studio API keys. Each request automatically rotates keys in sequence across v1beta endpoints to spread quota usage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.muted
                )

                // Add Key Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newApiKeyInput,
                        onValueChange = onNewKeyInputChange,
                        placeholder = {
                            Text(
                                "Paste AI Studio API Key",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        visualTransformation = if (showApiKey) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(
                                onClick = onToggleKeyVisibility,
                                modifier = Modifier.testTag("toggle_api_key_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showApiKey) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (showApiKey) "Hide API key" else "Show API key",
                                    tint = ext.muted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = StudioFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("api_key_input")
                    )

                    Button(
                        onClick = onAddKey,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("add_api_key_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Add", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Pool List
                if (entries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "No API keys added yet. Paste one or more keys above and tap Add.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.muted
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        entries.forEachIndexed { idx, entry ->
                            ApiKeyPoolRow(
                                entry = entry,
                                isNext = idx == safeNextIdx,
                                onDelete = { onRemoveKey(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApiKeyPoolRow(
    entry: ApiKeyEntry,
    isNext: Boolean,
    onDelete: () -> Unit
) {
    val ext = StudioTheme.colors
    Surface(
        color = if (isNext) ext.primarySoft.copy(alpha = 0.55f) else ext.blockBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("api_key_row_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = entry.maskedKey,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isNext) {
                        TypeBadge(text = "Next", isAccent = true)
                    }
                }

                Text(
                    text = "Requests: ${entry.requestCount} · Errors: ${entry.errorCount}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = if (entry.errorCount > 0) ext.danger.copy(alpha = 0.9f) else ext.muted
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_api_key_${entry.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove API key ${entry.maskedKey}",
                    tint = ext.danger,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
