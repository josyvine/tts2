package com.vineyard.Tts.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vineyard.Tts.app.R
import com.vineyard.Tts.app.model.HelpGuideSection
import com.vineyard.Tts.app.model.HelpSubPage
import com.vineyard.Tts.app.ui.TtsStudioUiState
import com.vineyard.Tts.app.ui.components.StudioCard
import com.vineyard.Tts.app.ui.components.StudioFieldColors
import com.vineyard.Tts.app.ui.theme.StudioTheme

private val TTS_HELP_GUIDE_SECTIONS = listOf(
    HelpGuideSection(
        id = "overview",
        letter = "A",
        title = "What is TTS Studio?",
        summary = "Turn scripts, dialogues, and JSON payloads into natural Gemini speech.",
        bullets = listOf(
            "Pure native Android studio built for single-speaker narration and multi-speaker dialogues.",
            "Supports live model discovery, prebuilt and custom voices, inline expression tags, and WAV export.",
            "Zero WebView overhead with responsive playback and waveform scrubbing."
        )
    ),
    HelpGuideSection(
        id = "keys",
        letter = "B",
        title = "Multi-Key Auto-Cycle & Live Sync",
        summary = "Add one or more Gemini API keys and rotate them automatically.",
        bullets = listOf(
            "Open Settings and expand Gemini API Keys (Auto-Cycle) to paste and add your keys.",
            "Each API request atomically rotates to the next key in the pool and tracks request and error counts.",
            "Tap Fetch Live to synchronize available TTS models and your account's custom voices.",
            "Toggle Remember keys to control whether saved keys persist locally on this device."
        )
    ),
    HelpGuideSection(
        id = "blocks",
        letter = "C",
        title = "Transcript Blocks & Expression Tags",
        summary = "Direct speaker tone separately from spoken text for cleaner delivery.",
        bullets = listOf(
            "Each block defines a Speaker name, assigned Voice, Style note, and Transcript.",
            "Keep delivery instructions (e.g. warm, excited, calm) inside the Style field instead of the spoken line.",
            "Tap expression tag chips such as <chuckle>, <gasp>, <sigh>, or <short pause> to insert at your cursor.",
            "Use Add Speaker to build multi-turn podcasts or Load 2-Speaker Demo to explore an example."
        )
    ),
    HelpGuideSection(
        id = "json",
        letter = "D",
        title = "Smart JSON Auto-Converter",
        summary = "Paste structured scripts or Gemini payloads and convert automatically.",
        bullets = listOf(
            "Switch from Transcript to JSON mode in the Studio tab to edit raw payloads directly.",
            "Smart Parser accepts fenced markdown, trailing commas, flat dialogue arrays, and native Gemini v1beta JSON.",
            "Use Convert to Gemini JSON to normalize any compatible payload in place, or Load into Blocks to edit visually.",
            "Tap Format to pretty-print or Copy JSON to share the exact API request body."
        )
    ),
    HelpGuideSection(
        id = "voices",
        letter = "E",
        title = "Voice Library & Custom Voices",
        summary = "Search, filter, preview, and assign voices to any speaker block.",
        bullets = listOf(
            "Choose your target speaker at the top of the Voices tab before assigning a voice.",
            "Filter between All Voice Types, Prebuilt Studio Voices, and My Custom / Designed Voices.",
            "Tap Preview to hear a quick sample line, Copy ID to copy the voice identifier, or Use to assign immediately.",
            "Custom voices created under your account (voice_*) can also be deleted with confirmation."
        )
    ),
    HelpGuideSection(
        id = "audio",
        letter = "F",
        title = "Audio Output, Playback & Export",
        summary = "Inspect waveforms, seek precisely, and save WAV files locally.",
        bullets = listOf(
            "After synthesis completes, the generated audio plays automatically in the waveform player.",
            "Tap anywhere on the waveform bars or drag the seek slider to jump to a timestamp.",
            "Tap Download WAV to save the output to your Downloads folder (or via the system save picker on older Android)."
        )
    ),
    HelpGuideSection(
        id = "settings",
        letter = "G",
        title = "Speech & Audio Settings",
        summary = "Tune active model, language code, encoding, and temperature.",
        bullets = listOf(
            "Select the active TTS model from the full-width dropdown; refresh anytime after syncing live.",
            "Leave Language on Auto-Detect (Recommended) or lock to a locale such as en-US, en-IN, ml-IN, or hi-IN.",
            "Choose LINEAR16 (24 kHz WAV default), MULAW, or ALAW telephony audio encodings.",
            "Enable Send temperature only when you want custom expressiveness control sent with requests."
        )
    ),
    HelpGuideSection(
        id = "tips",
        letter = "H",
        title = "Tips & Troubleshooting",
        summary = "Quick fixes for common API, quota, and audio issues.",
        bullets = listOf(
            "If you see HTTP 429 or quota errors, add another Gemini API key so Auto-Cycle distributes requests.",
            "Ensure your API key has access to Gemini TTS preview or flash TTS models.",
            "Verify network connectivity if Fetch Live or Contact Us cannot reach the server.",
            "Need help or found a bug? Open Help → Contact Us to reach Vineyard Tech directly."
        )
    )
)

@Composable
fun HelpScreen(
    state: TtsStudioUiState,
    onOpenSubPage: (HelpSubPage) -> Unit,
    onBackToOverview: () -> Unit,
    onContactNameChange: (String) -> Unit,
    onContactEmailChange: (String) -> Unit,
    onContactMessageChange: (String) -> Unit,
    onSubmitContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state.helpSubPage,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "help_subpage",
        modifier = modifier.fillMaxWidth()
    ) { subPage ->
        when (subPage) {
            HelpSubPage.OVERVIEW -> HelpOverviewContent(
                onOpenGuide = { onOpenSubPage(HelpSubPage.GUIDE) },
                onOpenContact = { onOpenSubPage(HelpSubPage.CONTACT) }
            )
            HelpSubPage.GUIDE -> HelpGuideContent(
                onBack = onBackToOverview
            )
            HelpSubPage.CONTACT -> ContactUsContent(
                state = state,
                onBack = onBackToOverview,
                onNameChange = onContactNameChange,
                onEmailChange = onContactEmailChange,
                onMessageChange = onContactMessageChange,
                onSubmit = onSubmitContact
            )
        }
    }
}

@Composable
private fun HelpOverviewContent(
    onOpenGuide: () -> Unit,
    onOpenContact: () -> Unit
) {
    val ext = StudioTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Help Guide A-Z
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ext.border),
            shadowElevation = 1.dp,
            onClick = onOpenGuide,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("help_guide_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.primarySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.help_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.help_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.muted
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open Help Guide",
                    tint = ext.muted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Card 2: About TTS Studio
        StudioCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.infoBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ext.infoText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.about_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.about_version),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.about_stack),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.muted
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = ext.border)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.about_developer_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.muted
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ext.primarySoft)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_developer_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Card 3: Support & Feedback -> Contact Us
        StudioCard {
            Text(
                text = stringResource(R.string.support_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.border),
                onClick = onOpenContact,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_us_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.customBadgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = ext.customBadgeText,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.contact_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.contact_row_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.muted
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Contact Us",
                        tint = ext.muted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HelpGuideContent(
    onBack: () -> Unit
) {
    val ext = StudioTheme.colors
    var expandedId by remember { mutableStateOf<String?>(TTS_HELP_GUIDE_SECTIONS.first().id) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubPageHeader(
            title = stringResource(R.string.guide_title),
            subtitle = stringResource(R.string.guide_subtitle),
            onBack = onBack,
            backTag = "help_guide_back_button"
        )

        TTS_HELP_GUIDE_SECTIONS.forEach { section ->
            val isExpanded = expandedId == section.id
            val chevronRotation by animateFloatAsState(
                targetValue = if (isExpanded) 180f else 0f,
                label = "guide_chevron_${section.id}"
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.border
                ),
                shadowElevation = if (isExpanded) 2.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        expandedId = if (isExpanded) null else section.id
                    }
                    .testTag("guide_section_${section.id}")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (isExpanded) MaterialTheme.colorScheme.primary else ext.primarySoft
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = section.letter,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isExpanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = section.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.muted
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse section" else "Expand section",
                            tint = if (isExpanded) MaterialTheme.colorScheme.primary else ext.muted,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(chevronRotation)
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(thickness = 1.dp, color = ext.border)
                            Spacer(modifier = Modifier.height(2.dp))
                            section.bullets.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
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

@Composable
private fun ContactUsContent(
    state: TtsStudioUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val ext = StudioTheme.colors
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SubPageHeader(
            title = stringResource(R.string.contact_title),
            subtitle = stringResource(R.string.contact_description),
            onBack = onBack,
            backTag = "contact_back_button"
        )

        StudioCard {
            AnimatedVisibility(visible = state.contactSuccess.isNotBlank()) {
                Surface(
                    color = ext.successBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ext.successDot.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("contact_success_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ext.successText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.contactSuccess,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = ext.successText
                        )
                    }
                }
            }

            AnimatedVisibility(visible = state.contactError.isNotBlank()) {
                Surface(
                    color = ext.dangerSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ext.dangerBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("contact_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ext.danger,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.contactError,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = ext.danger
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.contactName,
                onValueChange = onNameChange,
                enabled = !state.isSendingContact,
                singleLine = true,
                label = { Text(stringResource(R.string.contact_name_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = ext.muted,
                        modifier = Modifier.size(20.dp)
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                shape = RoundedCornerShape(10.dp),
                colors = StudioFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_name_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.contactEmail,
                onValueChange = onEmailChange,
                enabled = !state.isSendingContact,
                singleLine = true,
                label = { Text(stringResource(R.string.contact_email_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = ext.muted,
                        modifier = Modifier.size(20.dp)
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                shape = RoundedCornerShape(10.dp),
                colors = StudioFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_email_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.contactMessage,
                onValueChange = onMessageChange,
                enabled = !state.isSendingContact,
                singleLine = false,
                minLines = 4,
                maxLines = 8,
                label = { Text(stringResource(R.string.contact_message_label)) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text
                ),
                shape = RoundedCornerShape(10.dp),
                colors = StudioFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_message_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
                enabled = !state.isSendingContact,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("contact_send_button")
            ) {
                if (state.isSendingContact) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.contact_sending),
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.contact_send_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SubPageHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    backTag: String
) {
    val ext = StudioTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag(backTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Help",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = ext.muted
            )
        }
    }
}
