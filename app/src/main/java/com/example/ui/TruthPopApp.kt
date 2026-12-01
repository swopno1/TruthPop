package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.AdBannerView
import com.example.ads.InterstitialAdManager
import com.example.model.GameCategory
import com.example.model.Intensity
import com.example.model.Language
import com.example.model.PromptItem
import com.example.model.PromptType
import com.example.ui.components.AboutDialog
import com.example.ui.components.FavoritesDialog
import com.example.ui.components.PlayerPickerDialog
import com.example.ui.theme.TruthPopTheme
import com.example.util.HapticHelper
import com.vivescriptsolutions.truthpop.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TruthPopApp(
    viewModel: TruthPopViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val semantic = TruthPopTheme.colors
    val language = uiState.currentLanguage
    val isBn = language == Language.BANGLA
    var showLanguageMenu by remember { mutableStateOf(false) }

    val ambientColorTarget = when {
        uiState.selectedType == null -> semantic.randomAccent
        uiState.currentPrompt.type == PromptType.TRUTH -> semantic.truthAccent
        else -> semantic.dareAccent
    }
    val ambientColor by animateColorAsState(
        targetValue = ambientColorTarget,
        animationSpec = tween(320),
        label = "ambient_glow_color"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_casino),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "TruthPop",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.setFavoritesDialogVisible(true) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("favorites_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.favorites.isNotEmpty()) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ) {
                                        Text("${uiState.favorites.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.favorites.isNotEmpty()) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isBn) "পছন্দের প্রম্পট" else "Saved Prompts",
                                tint = if (uiState.favorites.isNotEmpty()) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.setPlayerPickerVisible(true) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_picker_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.players.isNotEmpty()) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text("${uiState.players.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_group),
                                contentDescription = if (isBn) "খেলোয়াড়" else "Players",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { showLanguageMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                                .testTag("language_switch_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_translate),
                                    contentDescription = if (isBn) "ভাষা নির্বাচন" else "Select Language",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = language.shortCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false }
                        ) {
                            Language.entries.forEach { option ->
                                val isSelected = option == language
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.displayName,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    trailingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                                        viewModel.selectLanguage(option)
                                        showLanguageMenu = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.setAboutDialogVisible(true) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("about_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = if (isBn) "সেটিংস ও সম্পর্কে" else "Settings and About",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                )
            )
        },
        bottomBar = {
            AdBannerView()
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ambientColor.copy(alpha = 0.13f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.38f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Active player turn spotlight banner
                if (uiState.currentTurnPlayer != null) {
                    TurnSpotlightBanner(
                        playerName = uiState.currentTurnPlayer!!,
                        isBn = isBn,
                        onOpenPicker = { viewModel.setPlayerPickerVisible(true) },
                        onQuickSpin = {
                            HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                            viewModel.spinNextPlayer()
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Mode Selector (TRUTH / DARE / RANDOM)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("type_selector_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TypeSelectButton(
                        label = PromptType.TRUTH.label(language).uppercase(),
                        emoji = "🎯",
                        isSelected = (uiState.selectedType == PromptType.TRUTH),
                        activeColor = semantic.truthAccent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                            viewModel.selectType(PromptType.TRUTH)
                        }
                    )

                    TypeSelectButton(
                        label = PromptType.DARE.label(language).uppercase(),
                        emoji = "🔥",
                        isSelected = (uiState.selectedType == PromptType.DARE),
                        activeColor = semantic.dareAccent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                            viewModel.selectType(PromptType.DARE)
                        }
                    )

                    TypeSelectButton(
                        label = if (isBn) "লটারি" else "RANDOM",
                        emoji = "🎲",
                        isSelected = (uiState.selectedType == null),
                        activeColor = semantic.randomAccent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                            viewModel.selectType(null)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Category Chips Row (aligned 3-column grid)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_selector_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameCategory.values().forEach { category ->
                        val isSelected = (uiState.selectedCategory == category)
                        PillChoiceChip(
                            label = "${category.iconEmoji} ${category.label(language)}",
                            isSelected = isSelected,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                                viewModel.selectCategory(category)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Intensity Selector (aligned 3-column grid)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("intensity_selector_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Intensity.values().forEach { intensity ->
                        val isSelected = (uiState.selectedIntensity == intensity)
                        PillChoiceChip(
                            label = "${intensity.emoji} ${intensity.label(language)}",
                            isSelected = isSelected,
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                                viewModel.selectIntensity(intensity)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Layered Deck Prompt Card with spring transition
                AnimatedContent(
                    targetState = uiState.currentPrompt,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = spring(
                                    dampingRatio = 0.82f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )) togetherWith fadeOut(animationSpec = tween(150))
                    },
                    label = "prompt_card_animation"
                ) { prompt ->
                    PromptPopCard(
                        prompt = prompt,
                        language = language,
                        isFavorite = uiState.favorites.contains(prompt.id),
                        onToggleFavorite = { viewModel.toggleFavorite(prompt.id) },
                        onSharePrompt = { sharePrompt(context, prompt, language) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                            viewModel.skipPrompt()
                            InterstitialAdManager.onUserAction(context as? Activity)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("skip_button"),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_skip_next),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBn) "স্কিপ" else "Skip",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    val nextButtonColor by animateColorAsState(
                        targetValue = when (uiState.selectedType) {
                            PromptType.TRUTH -> semantic.truthAccent
                            PromptType.DARE -> semantic.dareAccent
                            null -> MaterialTheme.colorScheme.primary
                        },
                        animationSpec = tween(240),
                        label = "next_button_color"
                    )

                    Button(
                        onClick = {
                            HapticHelper.popVibrate(context, uiState.isHapticsEnabled)
                            viewModel.rollNextPrompt()
                            InterstitialAdManager.onUserAction(context as? Activity)
                        },
                        modifier = Modifier
                            .weight(2f)
                            .height(54.dp)
                            .testTag("next_prompt_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = nextButtonColor,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBn) "পরের কার্ড" else "Next Card",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (uiState.showAboutDialog) {
        AboutDialog(
            language = language,
            isHapticsEnabled = uiState.isHapticsEnabled,
            onToggleHaptics = { viewModel.toggleHaptics() },
            onDismiss = { viewModel.setAboutDialogVisible(false) }
        )
    }

    if (uiState.showPlayerPicker) {
        PlayerPickerDialog(
            players = uiState.players,
            currentTurnPlayer = uiState.currentTurnPlayer,
            language = language,
            onAddPlayer = { viewModel.addPlayer(it) },
            onRemovePlayer = { viewModel.removePlayer(it) },
            onSpinPlayer = { viewModel.spinNextPlayer() },
            onDismiss = { viewModel.setPlayerPickerVisible(false) }
        )
    }

    if (uiState.showFavoritesDialog) {
        FavoritesDialog(
            favoriteIds = uiState.favorites,
            language = language,
            onSelectPrompt = { viewModel.selectPrompt(it) },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onDismiss = { viewModel.setFavoritesDialogVisible(false) }
        )
    }
}

@Composable
private fun TurnSpotlightBanner(
    playerName: String,
    isBn: Boolean,
    onOpenPicker: () -> Unit,
    onQuickSpin: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenPicker)
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = playerName.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isBn) "এখন পালা" else "Active Turn",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (isBn) "$playerName-এর পালা" else "$playerName's Turn",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onQuickSpin,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_casino),
                    contentDescription = if (isBn) "পরের খেলোয়াড় বাছো" else "Spin next player",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun PillChoiceChip(
    label: String,
    isSelected: Boolean,
    selectedContainerColor: Color,
    selectedContentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) selectedContainerColor else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180),
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) selectedContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "chip_fg"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) selectedContentColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TypeSelectButton(
    label: String,
    emoji: String,
    isSelected: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "type_button_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "type_button_fg"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        tonalElevation = if (isSelected) 4.dp else 0.dp,
        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.height(50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 15.sp)
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PromptPopCard(
    prompt: PromptItem,
    language: Language,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onSharePrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TruthPopTheme.colors
    val isTruth = (prompt.type == PromptType.TRUTH)
    val isBn = language == Language.BANGLA
    val accentColor = if (isTruth) semantic.truthAccent else semantic.dareAccent
    val cardBgColor = if (isTruth) semantic.truthCardBg else semantic.dareCardBg
    val shareBgColor = if (isTruth) semantic.truthShareBg else semantic.dareShareBg
    val typeEmoji = if (isTruth) "🎯" else "🔥"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prompt_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(2.dp, accentColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 240.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor
                ) {
                    Text(
                        text = "$typeEmoji ${prompt.type.label(language).uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${prompt.category.iconEmoji} ${prompt.category.label(language)} • ${prompt.intensity.emoji} ${prompt.intensity.label(language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.cardMetaText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isBn) "প্রিয় তালিকা" else "Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else semantic.cardMetaText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Single-language Main Prompt Statement
            Text(
                text = prompt.localizedText(language),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 24.sp,
                    lineHeight = 34.sp
                ),
                color = semantic.cardPrimaryText,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prompt_text")
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Share Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onSharePrompt,
                    shape = RoundedCornerShape(14.dp),
                    color = shareBgColor,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("share_prompt_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = if (isBn) "শেয়ার করো" else "Share",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "শেয়ার করো" else "Share",
                            color = accentColor,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private fun sharePrompt(context: Context, prompt: PromptItem, language: Language) {
    val text = prompt.localizedText(language)
    val typeEmoji = if (prompt.type == PromptType.TRUTH) "🎯" else "🔥"
    val typeLabel = "$typeEmoji ${prompt.type.label(language).uppercase()}"
    val categoryLabel = prompt.category.label(language)
    val intensityLabel = prompt.intensity.label(language)
    val storeUrl = "https://play.google.com/store/apps/details?id=com.vivescriptsolutions.truthpop"

    val shareContent = if (language == Language.BANGLA) {
        """
        TruthPop চ্যালেঞ্জ
        $typeLabel [$categoryLabel • $intensityLabel]

        "$text"

        উত্তর দিতে পারবে, নাকি সাহস করে দেখাবে?
        TruthPop ডাউনলোড করো: $storeUrl
        """.trimIndent()
    } else {
        """
        TruthPop Challenge
        $typeLabel [$categoryLabel • $intensityLabel]

        "$text"

        Can you answer it or take the dare?
        Get TruthPop: $storeUrl
        """.trimIndent()
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareContent)
        type = "text/plain"
    }
    val chooserTitle = if (language == Language.BANGLA) "প্রম্পট শেয়ার করো" else "Share prompt"
    val shareIntent = Intent.createChooser(sendIntent, chooserTitle)
    context.startActivity(shareIntent)
}
