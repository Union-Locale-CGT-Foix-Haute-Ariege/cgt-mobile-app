package com.example.cgtfoixhauteariege

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import cgtfoixhauteariege.shared.generated.resources.Res
import cgtfoixhauteariege.shared.generated.resources.banniere_ul_blanc
import cgtfoixhauteariege.shared.generated.resources.logo_cgt
import cgtfoixhauteariege.shared.generated.resources.splash_ul_cgt_foix
import com.example.cgtfoixhauteariege.model.*
import com.example.cgtfoixhauteariege.network.RemoteCoverImage
import com.example.cgtfoixhauteariege.network.parseHexColorToLong
import com.example.cgtfoixhauteariege.network.parseIsoDateTimeToEpochMillis
import com.example.cgtfoixhauteariege.theme.CgtDarkHeader
import com.example.cgtfoixhauteariege.theme.CgtDarkHeaderMuted
import com.example.cgtfoixhauteariege.theme.CgtDarkRed
import com.example.cgtfoixhauteariege.theme.CgtFoixTheme
import com.example.cgtfoixhauteariege.theme.CgtRadius
import com.example.cgtfoixhauteariege.theme.CgtRed
import com.example.cgtfoixhauteariege.theme.CgtRedSoft
import com.example.cgtfoixhauteariege.theme.CgtStampDueOrange
import com.example.cgtfoixhauteariege.theme.CgtStampFutureGrey
import com.example.cgtfoixhauteariege.theme.CgtStampPaidGreen
import com.example.cgtfoixhauteariege.ui.AdhesionFormSheetContent
import com.example.cgtfoixhauteariege.ui.ContactFormSheetContent
import com.example.cgtfoixhauteariege.ui.EspaceMilitantSheetContent
import com.example.cgtfoixhauteariege.ui.LivretDroitsSheetContent
import com.example.cgtfoixhauteariege.ui.PermanenceFormSheetContent
import com.example.cgtfoixhauteariege.ui.UrgenceJuridiqueSheetContent
import com.example.cgtfoixhauteariege.viewmodel.ActiveFormType
import com.example.cgtfoixhauteariege.viewmodel.MainUiState
import com.example.cgtfoixhauteariege.viewmodel.MainViewModel
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
@Preview
fun App(mainViewModel: MainViewModel = viewModel { MainViewModel() }) {
    val uiState by mainViewModel.uiState.collectAsState()
    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (showSplash) {
            delay(2400.milliseconds)
            showSplash = false
        }
    }

    CgtFoixTheme {
        Crossfade(
            targetState = showSplash,
            animationSpec = tween(durationMillis = 500),
            label = "SplashTransition"
        ) { isSplashVisible ->
            if (isSplashVisible) {
                CgtSplashScreen(onSkip = { showSplash = false })
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        CgtSiteHeaderBar(activeTab = uiState.selectedTab)
                    },
                    bottomBar = {
                        Column {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                CgtMainTab.entries.forEach { tab ->
                                    val selected = uiState.selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { mainViewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = iconForTab(tab),
                                                contentDescription = tab.title
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CgtRed,
                                            selectedTextColor = CgtRed,
                                            indicatorColor = CgtRedSoft,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    ) {
                        when (uiState.selectedTab) {
                            CgtMainTab.ACTUS -> ActusTabScreen(
                                uiState = uiState,
                                onSelectCategory = mainViewModel::selectCategory,
                                onRefreshNews = mainViewModel::refreshNews,
                                onLoadMoreNews = mainViewModel::loadMoreNews
                            )
                            CgtMainTab.AGENDA -> AgendaTabScreen(
                                uiState = uiState,
                                onSelectEventType = mainViewModel::selectEventType,
                                onToggleShowPastEvents = mainViewModel::toggleShowPastEvents,
                                onRefreshCalendar = { mainViewModel.refreshCalendar(forceFullRefresh = true) },
                                onToggleMobilisations = mainViewModel::toggleTopicMobilisations,
                                onToggleActualites = mainViewModel::toggleTopicActualites,
                                onTogglePushTopic = mainViewModel::toggleCalendarPushTopic
                            )
                            CgtMainTab.CARNET -> MaCarteTabScreen(
                                uiState = uiState,
                                onSelectPage = mainViewModel::selectCarnetPage,
                                onUpdateCard = mainViewModel::updateMemberCard,
                                onSelectStampYear = mainViewModel::selectStampYear,
                                onSaveStamp = mainViewModel::saveStamp,
                                onApplyAnnualContribution = mainViewModel::applyAnnualContribution,
                                onClearStamp = mainViewModel::clearStamp,
                                onUpdateStampReminder = mainViewModel::updateStampReminder
                            )
                            CgtMainTab.UL_CONTACT -> UlFhaTabScreen(
                                uiState = uiState,
                                onOpenForm = mainViewModel::openForm
                            )
                            CgtMainTab.OUTILS -> OutilsTabScreen(
                                uiState = uiState,
                                onOpenPermanenceForm = { mainViewModel.openForm(ActiveFormType.PERMANENCE) },
                                onOpenContactForm = { mainViewModel.openForm(ActiveFormType.CONTACT) },
                                onUnlockMilitant = mainViewModel::unlockMilitantSpace,
                                onClearMilitantError = mainViewModel::clearMilitantError,
                                onLockMilitant = mainViewModel::lockMilitantSpace,
                                onOpenAgendaTrainings = { mainViewModel.openAgendaFilteredByType("formation-syndicale") }
                            )
                        }
                    }
                }

                ActiveFormBottomSheetHost(
                    uiState = uiState,
                    onClearFieldError = mainViewModel::clearFormFieldError,
                    onSubmitContact = mainViewModel::submitContactForm,
                    onSubmitAdhesion = mainViewModel::submitAdhesionForm,
                    onSubmitPermanence = mainViewModel::submitPermanenceForm,
                    onDismiss = mainViewModel::closeForm
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveFormBottomSheetHost(
    uiState: MainUiState,
    onClearFieldError: (String) -> Unit,
    onSubmitContact: (com.example.cgtfoixhauteariege.network.ContactFormRequest) -> Unit,
    onSubmitAdhesion: (com.example.cgtfoixhauteariege.network.AdhesionFormRequest) -> Unit,
    onSubmitPermanence: (com.example.cgtfoixhauteariege.network.PermanenceFormPayload) -> Unit,
    onDismiss: () -> Unit
) {
    val activeType = uiState.activeFormSheet ?: return
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        when (activeType) {
            ActiveFormType.CONTACT -> ContactFormSheetContent(
                submitState = uiState.formSubmitState,
                isApiKeyConfigured = uiState.isFormsApiKeyConfigured,
                onClearFieldError = onClearFieldError,
                onSubmit = onSubmitContact,
                onDismiss = onDismiss
            )
            ActiveFormType.ADHESION -> AdhesionFormSheetContent(
                submitState = uiState.formSubmitState,
                isApiKeyConfigured = uiState.isFormsApiKeyConfigured,
                onClearFieldError = onClearFieldError,
                onSubmit = onSubmitAdhesion,
                onDismiss = onDismiss
            )
            ActiveFormType.PERMANENCE -> PermanenceFormSheetContent(
                submitState = uiState.formSubmitState,
                isApiKeyConfigured = uiState.isFormsApiKeyConfigured,
                onClearFieldError = onClearFieldError,
                onSubmit = onSubmitPermanence,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun CgtSiteHeaderBar(activeTab: CgtMainTab) {
    val tabHeaderLabel = when (activeTab) {
        CgtMainTab.ACTUS -> "Actualités"
        CgtMainTab.AGENDA -> "Calendrier"
        CgtMainTab.CARNET -> "Ma carte"
        CgtMainTab.UL_CONTACT -> "Contact"
        CgtMainTab.OUTILS -> "Outils"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CgtDarkHeader)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.banniere_ul_blanc),
                contentDescription = "Union Locale CGT Foix Haute-Ariège",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(30.dp)
            )
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(CgtRadius.Pill),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Text(
                    text = tabHeaderLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = CgtDarkHeaderMuted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(CgtRed)
        )
    }
}

@Composable
private fun CgtSiteCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CgtRadius.Card,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
private fun CgtAccentLeftPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CgtRadius.Panel),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = CgtRed,
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(5.dp.toPx(), size.height)
                    )
                }
                .padding(start = 5.dp),
            content = content
        )
    }
}

@Composable
private fun CgtIconCircleBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(CgtRedSoft),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CgtRed,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun CgtSplashScreen(onSkip: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D87C7),
                        Color(0xFFD40316),
                        Color(0xFF8C0202)
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSkip
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.splash_ul_cgt_foix),
            contentDescription = "Union Locale CGT Foix Haute-Ariège — L'application mobile",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun iconForTab(tab: CgtMainTab): ImageVector = when (tab) {
    CgtMainTab.ACTUS -> Icons.Default.Campaign
    CgtMainTab.AGENDA -> Icons.Default.Event
    CgtMainTab.CARNET -> Icons.Default.Badge
    CgtMainTab.UL_CONTACT -> Icons.Default.LocationOn
    CgtMainTab.OUTILS -> Icons.Default.Construction
}

// ============================================================================
// ONGLET 1 : ACTUS & LUTTES (Branché en direct sur wp/v2 + Cache hors-ligne)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActusTabScreen(
    uiState: MainUiState,
    onSelectCategory: (Int?) -> Unit,
    onRefreshNews: () -> Unit,
    onLoadMoreNews: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var selectedArticle by remember { mutableStateOf<ArticleDto?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.isNewsLoading) {
            item {
                LinearProgressIndicator(
                    color = CgtRed,
                    trackColor = CgtRedSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(CgtRadius.Pill))
                )
            }
        }

        val statusMessage = uiState.newsStatusMessage
        if (statusMessage != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(CgtRadius.Button),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = CgtRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Filtres catégories réelles WordPress (wp/v2/categories) + bouton d'actualisation
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryFilterPill(
                        label = "Toutes les luttes",
                        selected = uiState.selectedCategoryId == null,
                        onClick = { onSelectCategory(null) }
                    )
                    uiState.wpCategories.forEach { category ->
                        CategoryFilterPill(
                            label = category.name,
                            selected = uiState.selectedCategoryId == category.id,
                            onClick = { onSelectCategory(category.id) }
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !uiState.isNewsLoading, onClick = onRefreshNews)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualiser les actualités",
                            tint = CgtRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (uiState.articles.isEmpty() && !uiState.isNewsLoading) {
            item {
                CgtSiteCard(cornerRadius = CgtRadius.Card) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Aucun article trouvé dans cette catégorie.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { onSelectCategory(null) },
                            shape = RoundedCornerShape(CgtRadius.Button)
                        ) {
                            Text("Voir toutes les actualités")
                        }
                    }
                }
            }
        }

        items(uiState.articles, key = { it.id }) { article ->
            CgtSiteCard(
                cornerRadius = CgtRadius.Card,
                modifier = Modifier
                    .clip(RoundedCornerShape(CgtRadius.Card))
                    .clickable { selectedArticle = article }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .background(CgtDarkHeader)
                ) {
                    RemoteCoverImage(
                        url = article.featuredImageUrl,
                        contentDescription = article.title,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(CgtDarkHeader, Color(0xFF2B2F36))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.banniere_ul_blanc),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.height(34.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "UL CGT 09",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = CgtRed,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = article.sectorLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = article.dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = article.excerpt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(12.dp))

                    val tractUrl = article.tractPdfUrl
                    if (tractUrl != null) {
                        FilledTonalButton(
                            onClick = {
                                shareTextContent(
                                    title = "Tract CGT : ${article.title}",
                                    text = "${article.title}\n\nTélécharger le tract (PDF) : $tractUrl\n\nArticle complet : ${article.webUrl}"
                                )
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CgtRedSoft,
                                contentColor = CgtRed
                            ),
                            shape = RoundedCornerShape(CgtRadius.Button),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Partager ce tract à un collègue", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lire l'article complet",
                                style = MaterialTheme.typography.labelLarge,
                                color = CgtRed,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    val shareLink = article.webUrl.ifBlank { "https://cgt-fha.fr/" }
                                    shareTextContent(
                                        title = article.title,
                                        text = "${article.title}\n\n$shareLink"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Partager cet article",
                                    tint = CgtRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.newsPage < uiState.newsTotalPages) {
            item {
                OutlinedButton(
                    onClick = onLoadMoreNews,
                    enabled = !uiState.isNewsLoadingMore,
                    shape = RoundedCornerShape(CgtRadius.Button),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    if (uiState.isNewsLoadingMore) {
                        CircularProgressIndicator(
                            color = CgtRed,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Chargement…", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text(
                            text = "Charger plus d'articles (${uiState.newsPage}/${uiState.newsTotalPages})",
                            fontWeight = FontWeight.Bold,
                            color = CgtRed
                        )
                    }
                }
            }
        }
    }

    val activeArticle = selectedArticle
    if (activeArticle != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedArticle = null },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!activeArticle.featuredImageUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(CgtRadius.Card))
                            .background(CgtDarkHeader)
                    ) {
                        RemoteCoverImage(
                            url = activeArticle.featuredImageUrl,
                            contentDescription = activeArticle.title,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(Modifier.fillMaxSize())
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CgtRed,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = activeArticle.sectorLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = activeArticle.dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = activeArticle.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = activeArticle.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )

                val tractUrl = activeArticle.tractPdfUrl
                if (tractUrl != null) {
                    Button(
                        onClick = {
                            shareTextContent(
                                title = "Tract CGT : ${activeArticle.title}",
                                text = "${activeArticle.title}\n\nTract PDF : $tractUrl\n\nSource : ${activeArticle.webUrl}"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Partager ce tract à un collègue", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val link = activeArticle.webUrl.ifBlank { "https://cgt-fha.fr/" }
                            shareTextContent(
                                title = activeArticle.title,
                                text = "${activeArticle.title}\n\n$link"
                            )
                        },
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Partager", fontWeight = FontWeight.SemiBold)
                    }
                    if (activeArticle.webUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = { runCatching { uriHandler.openUri(activeArticle.webUrl) } },
                            shape = RoundedCornerShape(CgtRadius.Button),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Voir sur le site", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(CgtRadius.Pill),
        color = if (selected) CgtRed else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .clip(RoundedCornerShape(CgtRadius.Pill))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

// ============================================================================
// ONGLET 2 : AGENDA & ALERTES (Branché sur cgt-calendar/v1 + Cache hors-ligne)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgendaTabScreen(
    uiState: MainUiState,
    onSelectEventType: (String) -> Unit,
    onToggleShowPastEvents: (Boolean) -> Unit,
    onRefreshCalendar: () -> Unit,
    onToggleMobilisations: (Boolean) -> Unit,
    onToggleActualites: (Boolean) -> Unit,
    onTogglePushTopic: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var selectedEvent by remember { mutableStateOf<EventDto?>(null) }

    val eventTypeFilters = remember(uiState.calendarTypes) {
        val base = listOf(Triple("all", "Tous", 0xFFD20012L))
        val dynamicTypes = if (uiState.calendarTypes.isNotEmpty()) {
            uiState.calendarTypes.map { type ->
                Triple(type.slug, type.name, parseHexColorToLong(type.color))
            }
        } else {
            listOf(
                Triple("greve-manifestation", "Grève / Manifestation", 0xFFD20012L),
                Triple("formation-syndicale", "Formation syndicale", 0xFF0F766EL),
                Triple("congres-instance", "Congrès / Instance", 0xFF1D4ED8L),
                Triple("convivialite-repas", "Convivialité / Repas", 0xFFB45309L)
            )
        }
        base + dynamicTypes
    }

    val filteredEvents = remember(uiState.upcomingEvents, uiState.selectedEventTypeSlug) {
        if (uiState.selectedEventTypeSlug == "all") {
            uiState.upcomingEvents
        } else {
            uiState.upcomingEvents.filter { it.typeSlug == uiState.selectedEventTypeSlug }
        }
    }

    val groupedByMonth = remember(filteredEvents) {
        filteredEvents.groupBy { event ->
            val month = event.monthGroupLabel.ifBlank { "AGENDA" }
            val year = event.yearLabel.ifBlank { "" }
            month to year
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.isCalendarLoading) {
            item {
                LinearProgressIndicator(
                    color = CgtRed,
                    trackColor = CgtRedSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(CgtRadius.Pill))
                )
            }
        }

        val statusMessage = uiState.calendarStatusMessage
        if (statusMessage != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(CgtRadius.Button),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = CgtRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Barre de filtres pilules avec points de couleur + bouton Passés + Actualiser
        item {
            CgtSiteCard(cornerRadius = CgtRadius.Card) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            eventTypeFilters.forEach { (slug, label, colorHex) ->
                                val isSelected = uiState.selectedEventTypeSlug == slug
                                Surface(
                                    shape = RoundedCornerShape(CgtRadius.Pill),
                                    color = if (isSelected) CgtRed else MaterialTheme.colorScheme.surface,
                                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(CgtRadius.Pill))
                                        .clickable { onSelectEventType(slug) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (slug != "all") {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else Color(colorHex))
                                            )
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !uiState.isCalendarLoading, onClick = onRefreshCalendar)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Actualiser l'agenda",
                                    tint = CgtRed,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.showPastEvents) {
                                "Tous les événements (${filteredEvents.size})"
                            } else {
                                "Événements à venir (${filteredEvents.size})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(CgtRadius.Pill),
                            color = if (uiState.showPastEvents) CgtDarkHeader else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (uiState.showPastEvents) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(CgtRadius.Pill))
                                .clickable { onToggleShowPastEvents(!uiState.showPastEvents) }
                        ) {
                            Text(
                                text = if (uiState.showPastEvents) "Inclure les passés ✓" else "Inclure les passés",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.showPastEvents) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filteredEvents.isEmpty() && !uiState.isCalendarLoading) {
            item {
                CgtSiteCard(cornerRadius = CgtRadius.Card) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Aucun événement à afficher pour ce filtre.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.selectedEventTypeSlug != "all") {
                                OutlinedButton(
                                    onClick = { onSelectEventType("all") },
                                    shape = RoundedCornerShape(CgtRadius.Button)
                                ) {
                                    Text("Tous les types")
                                }
                            }
                            if (!uiState.showPastEvents && uiState.allCalendarEvents.isNotEmpty()) {
                                Button(
                                    onClick = { onToggleShowPastEvents(true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                                    shape = RoundedCornerShape(CgtRadius.Button)
                                ) {
                                    Text("Voir les passés")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Groupement par mois avec en-tête MOIS + année + compteur à droite
        groupedByMonth.forEach { (monthYear, monthEvents) ->
            item(key = "header_${monthYear.first}_${monthYear.second}") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = monthYear.first,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.alignByBaseline()
                            )
                            if (monthYear.second.isNotBlank()) {
                                Text(
                                    text = monthYear.second,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.alignByBaseline()
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = monthEvents.size.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }

            items(monthEvents, key = { it.id }) { event ->
                val typeColor = Color(event.typeColorHex)
                val isSyndiquesOnly = event.audience == "syndiques" || event.audience == "syndique"

                CgtSiteCard(
                    cornerRadius = CgtRadius.Card,
                    modifier = Modifier
                        .clip(RoundedCornerShape(CgtRadius.Card))
                        .clickable { selectedEvent = event }
                ) {
                    // Bandeau cover supérieur (image réelle ou dégradé couleur du type) + bouton rond
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .background(typeColor)
                    ) {
                        RemoteCoverImage(
                            url = event.coverImageUrl,
                            contentDescription = event.title,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(typeColor, typeColor.copy(alpha = 0.82f))
                                        )
                                    )
                            )
                        }
                        Surface(
                            color = CgtDarkHeader.copy(alpha = 0.85f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.NorthEast,
                                    contentDescription = "Détail",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        // Ligne 1 : date en rouge à gauche + horaire à droite
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = event.cardDate.ifBlank { event.dateLabel },
                                style = MaterialTheme.typography.labelLarge,
                                color = CgtRed,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (event.timeLabel.isNotBlank()) {
                                Text(
                                    text = event.timeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        // Ligne 2 : Titre événement
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(Modifier.height(8.dp))

                        // Ligne 3 : Double badge pilule (Type coloré + Audience + Statut si reporté/annulé)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = typeColor,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = event.typeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = if (isSyndiquesOnly) CgtDarkHeader else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp),
                                border = if (isSyndiquesOnly) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = event.audienceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSyndiquesOnly) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (event.statusCode != "scheduled" && event.statusLabel.isNotBlank()) {
                                Surface(
                                    color = CgtStampDueOrange.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = event.statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CgtStampDueOrange,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        if (event.description.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = event.locationName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        val attachmentUrl = event.attachmentUrl
                        if (attachmentUrl != null) {
                            Spacer(Modifier.height(10.dp))
                            FilledTonalButton(
                                onClick = {
                                    shareTextContent(
                                        title = event.title,
                                        text = "${event.title}\n${event.attachmentLabel ?: "Document"} : $attachmentUrl"
                                    )
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = CgtRedSoft,
                                    contentColor = CgtRed
                                ),
                                shape = RoundedCornerShape(CgtRadius.Button),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = event.attachmentLabel ?: "Partager le tract",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    openLocationInMaps(
                                        query = event.gpsQuery,
                                        mapUrl = event.mapUrl
                                    )
                                },
                                shape = RoundedCornerShape(CgtRadius.Button),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Y aller", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    addEventToDeviceCalendar(
                                        title = event.title,
                                        description = event.description,
                                        location = event.gpsQuery,
                                        startEpochMillis = parseIsoDateTimeToEpochMillis(
                                            event.startUtc.ifBlank { event.dateStartIso }
                                        ),
                                        endEpochMillis = parseIsoDateTimeToEpochMillis(
                                            event.endUtc.ifBlank { event.dateEndIso }
                                        ),
                                        isAllDay = event.isAllDay,
                                        icsUrl = event.icsUrl
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                                shape = RoundedCornerShape(CgtRadius.Button),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Agenda", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Réglages Notifications & Topics Push en bas
        item {
            CgtSiteCard(cornerRadius = CgtRadius.Card) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = CgtRed)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Alertes & Notifications Push",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = if (uiState.calendarPushServerEnabled) CgtStampPaidGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(CgtRadius.Pill)
                        ) {
                            Text(
                                text = if (uiState.calendarPushServerEnabled) "FCM actif" else "FCM prêt",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.calendarPushServerEnabled) CgtStampPaidGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mobilisations & Agenda (FCM)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                text = if (uiState.calendarPushServerEnabled) {
                                    "Canal cgt_events • Abonnement aux topics ci-dessous"
                                } else {
                                    "Canal cgt_events prêt (en attente d'activation FCM sur cgt-fha.fr)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.topicMobilisationsSubscribed,
                            onCheckedChange = onToggleMobilisations
                        )
                    }

                    if (uiState.topicMobilisationsSubscribed) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Topics cgt_event_type suivis :",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        val pushTopicOptions = listOf("all" to "Tous les événements") +
                            uiState.calendarTypes.map { it.slug to it.name }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pushTopicOptions.forEach { (slug, label) ->
                                val active = slug in uiState.subscribedPushTopics
                                Surface(
                                    shape = RoundedCornerShape(CgtRadius.Pill),
                                    color = if (active) CgtRed else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(CgtRadius.Pill))
                                        .clickable { onTogglePushTopic(slug) }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    uiState.pushSyncMessage?.let { syncMsg ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = syncMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = CgtStampPaidGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Actualités & Tracts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Vérification locale périodique (WorkManager)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = uiState.topicActualitesSubscribed,
                            onCheckedChange = onToggleActualites
                        )
                    }
                }
            }
        }
    }

    val activeEvent = selectedEvent
    if (activeEvent != null) {
        val typeColor = Color(activeEvent.typeColorHex)
        val isSyndiquesOnly = activeEvent.audience == "syndiques" || activeEvent.audience == "syndique"
        ModalBottomSheet(
            onDismissRequest = { selectedEvent = null },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(CgtRadius.Card))
                        .background(typeColor)
                ) {
                    RemoteCoverImage(
                        url = activeEvent.coverImageUrl,
                        contentDescription = activeEvent.title,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(typeColor, typeColor.copy(alpha = 0.82f))
                                    )
                                )
                        )
                    }
                }

                Text(
                    text = activeEvent.fullDateLabel.ifBlank { activeEvent.dateLabel },
                    style = MaterialTheme.typography.labelLarge,
                    color = CgtRed,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = activeEvent.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = typeColor, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = activeEvent.typeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = if (isSyndiquesOnly) CgtDarkHeader else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp),
                        border = if (isSyndiquesOnly) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = activeEvent.audienceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSyndiquesOnly) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (activeEvent.description.isNotBlank()) {
                    Text(
                        text = activeEvent.description,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(CgtRadius.Button),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = CgtRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = activeEvent.locationName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (activeEvent.locationAddress.isNotBlank()) {
                                Text(
                                    text = activeEvent.locationAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                val attachmentUrl = activeEvent.attachmentUrl
                if (attachmentUrl != null) {
                    FilledTonalButton(
                        onClick = { runCatching { uriHandler.openUri(attachmentUrl) } },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CgtRedSoft,
                            contentColor = CgtRed
                        ),
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(activeEvent.attachmentLabel ?: "Ouvrir la pièce jointe", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            openLocationInMaps(
                                query = activeEvent.gpsQuery,
                                mapUrl = activeEvent.mapUrl
                            )
                        },
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Y aller (GPS)", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            addEventToDeviceCalendar(
                                title = activeEvent.title,
                                description = activeEvent.description,
                                location = activeEvent.gpsQuery,
                                startEpochMillis = parseIsoDateTimeToEpochMillis(
                                    activeEvent.startUtc.ifBlank { activeEvent.dateStartIso }
                                ),
                                endEpochMillis = parseIsoDateTimeToEpochMillis(
                                    activeEvent.endUtc.ifBlank { activeEvent.dateEndIso }
                                ),
                                isAllDay = activeEvent.isAllDay,
                                icsUrl = activeEvent.icsUrl
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mon agenda", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ============================================================================
// ONGLET 3 : MA CARTE (Swipe gauche/droite entre "Identité" et "Timbres")
// Aucune barre de sélection en haut — indicateur de swipe ergonomique en bas
// ============================================================================

@Composable
private fun MaCarteTabScreen(
    uiState: MainUiState,
    onSelectPage: (Int) -> Unit,
    onUpdateCard: (LocalMemberCardEntity) -> Unit,
    onSelectStampYear: (Int) -> Unit,
    onSaveStamp: (Int, Int, String, Double, PaymentMethod) -> Unit,
    onApplyAnnualContribution: (Int, Double, String, PaymentMethod) -> Unit,
    onClearStamp: (Int, Int) -> Unit,
    onUpdateStampReminder: (Boolean, Int) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = uiState.carnetPageIndex,
        pageCount = { 2 }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        if (uiState.carnetPageIndex != pagerState.currentPage) {
            onSelectPage(pagerState.currentPage)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> CarnetIdentitePage(
                    card = uiState.memberCard,
                    onUpdateCard = onUpdateCard
                )
                1 -> CarnetTimbresPage(
                    uiState = uiState,
                    onSelectStampYear = onSelectStampYear,
                    onSaveStamp = onSaveStamp,
                    onApplyAnnualContribution = onApplyAnnualContribution,
                    onClearStamp = onClearStamp,
                    onUpdateStampReminder = onUpdateStampReminder
                )
            }
        }

        // Indicateur de swipe discret en bas (zone du pouce, sans bandeau en haut)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp, top = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CarnetSwipePillItem(
                        label = "Identité",
                        selected = pagerState.currentPage == 0,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(0) }
                        }
                    )
                    CarnetSwipePillItem(
                        label = "Timbres",
                        selected = pagerState.currentPage == 1,
                        onClick = {
                            coroutineScope.launch { pagerState.animateScrollToPage(1) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CarnetSwipePillItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) CgtRed else Color.Transparent,
        label = "pillBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "pillText"
    )
    val horizontalPad by animateDpAsState(
        targetValue = if (selected) 18.dp else 14.dp,
        label = "pillPad"
    )

    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = horizontalPad, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarnetIdentitePage(
    card: LocalMemberCardEntity,
    onUpdateCard: (LocalMemberCardEntity) -> Unit
) {
    var showEditSheet by rememberSaveable { mutableStateOf(false) }
    var showFullScreen by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Carte de syndiqué virtuelle officielle avec le logo CGT entier
        CgtVirtualCardView(card = card)

        Spacer(Modifier.weight(1f))

        // Actions à portée de pouce en bas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { showEditSheet = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Modifier", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = { showFullScreen = true },
                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Plein écran", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showEditSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            EditMemberCardSheetContent(
                initialCard = card,
                onCancel = { showEditSheet = false },
                onSave = { updated ->
                    onUpdateCard(updated)
                    showEditSheet = false
                }
            )
        }
    }

    if (showFullScreen) {
        Dialog(
            onDismissRequest = { showFullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CgtVirtualCardView(card = card)
                    FilledTonalButton(
                        onClick = { showFullScreen = false },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Fermer le plein écran", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CgtVirtualCardView(card: LocalMemberCardEntity) {
    val fullName = remember(card.firstName, card.lastName) {
        val full = "${card.firstName} ${card.lastName}".trim()
        full.ifEmpty { "Nom & Prénom à renseigner" }
    }
    val localPhotoBitmap = remember(card.photoLocalUri) {
        card.photoLocalUri?.let { loadLocalFileImageBitmap(it) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CgtRed)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(CgtRed, CgtDarkRed)
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // En-tête : Titrage officiel + Photo locale (si présente) + Logo La CGT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CARNET DU (DE LA) SYNDIQUE(E)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Confédération Générale du Travail",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (localPhotoBitmap != null) {
                        Spacer(Modifier.width(8.dp))
                        Image(
                            bitmap = localPhotoBitmap,
                            contentDescription = "Photo du syndiqué (stockage local)",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Image(
                        painter = painterResource(Res.drawable.logo_cgt),
                        contentDescription = "Logo La CGT",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }

                // Bloc 1 : Organisation syndicale & Établissement
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CardFieldRow(label = "Syndicat", value = card.unionName)
                        CardFieldRow(label = "Section", value = card.sectionName)
                        CardFieldRow(label = "Fédération", value = card.federation)
                        CardFieldRow(label = "Établissement", value = card.establishment)
                        CardFieldRow(
                            label = "CP / Ville étab.",
                            value = "${card.establishmentPostalCode} ${card.establishmentCity}".trim()
                        )
                    }
                }

                // Bloc 2 : Identité & Coordonnées du syndiqué
                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(2.dp))
                        CardFieldRow(label = "Né(e) le", value = card.birthDate)
                        CardFieldRow(label = "Adresse", value = card.address)
                        CardFieldRow(
                            label = "CP / Ville",
                            value = "${card.postalCode} ${card.city}".trim()
                        )
                        CardFieldRow(label = "Catégorie pro.", value = card.professionalCategory)
                        CardFieldRow(label = "Date d'adhésion", value = card.membershipDate)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label :",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.78f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditMemberCardSheetContent(
    initialCard: LocalMemberCardEntity,
    onCancel: () -> Unit,
    onSave: (LocalMemberCardEntity) -> Unit
) {
    var unionName by rememberSaveable { mutableStateOf(initialCard.unionName) }
    var sectionName by rememberSaveable { mutableStateOf(initialCard.sectionName) }
    var federation by rememberSaveable { mutableStateOf(initialCard.federation) }
    var establishment by rememberSaveable { mutableStateOf(initialCard.establishment) }
    var establishmentPostalCode by rememberSaveable { mutableStateOf(initialCard.establishmentPostalCode) }
    var establishmentCity by rememberSaveable { mutableStateOf(initialCard.establishmentCity) }

    var lastName by rememberSaveable { mutableStateOf(initialCard.lastName) }
    var firstName by rememberSaveable { mutableStateOf(initialCard.firstName) }
    var birthDate by rememberSaveable { mutableStateOf(initialCard.birthDate) }
    var address by rememberSaveable { mutableStateOf(initialCard.address) }
    var postalCode by rememberSaveable { mutableStateOf(initialCard.postalCode) }
    var city by rememberSaveable { mutableStateOf(initialCard.city) }
    var professionalCategory by rememberSaveable { mutableStateOf(initialCard.professionalCategory) }
    var membershipDate by rememberSaveable { mutableStateOf(initialCard.membershipDate) }
    var memberNumberNi by rememberSaveable { mutableStateOf(initialCard.memberNumberNi) }
    var photoLocalUri by rememberSaveable { mutableStateOf(initialCard.photoLocalUri) }

    var federationExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Modifier ma carte",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = CgtRed
        )

        // Section 1 : Organisation syndicale & Établissement
        Text(
            text = "Organisation syndicale & Établissement",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = unionName,
            onValueChange = { unionName = it },
            label = { Text("Syndicat") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = sectionName,
            onValueChange = { sectionName = it },
            label = { Text("Section") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Liste déroulante officielle des Fédérations CGT (https://www.cgt.fr/federations)
        ExposedDropdownMenuBox(
            expanded = federationExpanded,
            onExpandedChange = { federationExpanded = !federationExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = federation,
                onValueChange = {},
                readOnly = true,
                label = { Text("Fédération CGT") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = federationExpanded)
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = federationExpanded,
                onDismissRequest = { federationExpanded = false }
            ) {
                CgtFederations.officialList.forEach { fedOption ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = fedOption,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (fedOption == federation) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            federation = fedOption
                            federationExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = establishment,
            onValueChange = { establishment = it },
            label = { Text("Établissement") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = establishmentPostalCode,
                onValueChange = { establishmentPostalCode = it },
                label = { Text("Code postal") },
                singleLine = true,
                modifier = Modifier.weight(0.4f)
            )
            OutlinedTextField(
                value = establishmentCity,
                onValueChange = { establishmentCity = it },
                label = { Text("Ville") },
                singleLine = true,
                modifier = Modifier.weight(0.6f)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // Section 2 : Identité & Coordonnées
        Text(
            text = "Identité & Coordonnées",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Nom") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Prénom") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = { Text("Né(e) le (JJ/MM/AAAA)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Adresse") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = postalCode,
                onValueChange = { postalCode = it },
                label = { Text("Code postal") },
                singleLine = true,
                modifier = Modifier.weight(0.4f)
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Ville") },
                singleLine = true,
                modifier = Modifier.weight(0.6f)
            )
        }

        OutlinedTextField(
            value = professionalCategory,
            onValueChange = { professionalCategory = it },
            label = { Text("Catégorie professionnelle") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = membershipDate,
            onValueChange = { membershipDate = it },
            label = { Text("Date d'adhésion (JJ/MM/AAAA)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = memberNumberNi,
            onValueChange = { memberNumberNi = it },
            label = { Text("Numéro d'identification syndiqué (NI — optionnel)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    launchMemberCardPhotoPicker { localPath ->
                        if (!localPath.isNullOrBlank()) {
                            photoLocalUri = localPath
                        }
                    }
                },
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (photoLocalUri.isNullOrBlank()) "Photo locale" else "Changer photo",
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!photoLocalUri.isNullOrBlank()) {
                OutlinedButton(
                    onClick = { photoLocalUri = null },
                    shape = RoundedCornerShape(CgtRadius.Button),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Retirer la photo", tint = CgtRed)
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Message RGPD placé juste avant le bouton de validation
        Surface(
            color = CgtStampPaidGreen.copy(alpha = 0.1f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = CgtStampPaidGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Confidentialité RGPD : ces données restent exclusivement stockées sur votre téléphone et ne sont jamais transmises à un serveur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Annuler", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    onSave(
                        initialCard.copy(
                            unionName = unionName.trim(),
                            sectionName = sectionName.trim(),
                            federation = federation,
                            establishment = establishment.trim(),
                            establishmentPostalCode = establishmentPostalCode.trim(),
                            establishmentCity = establishmentCity.trim(),
                            lastName = lastName.trim(),
                            firstName = firstName.trim(),
                            birthDate = birthDate.trim(),
                            address = address.trim(),
                            postalCode = postalCode.trim(),
                            city = city.trim(),
                            professionalCategory = professionalCategory.trim(),
                            membershipDate = membershipDate.trim(),
                            memberNumberNi = memberNumberNi.trim(),
                            photoLocalUri = photoLocalUri
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Enregistrer", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

private val shortMonthLabels = listOf(
    "Jan", "Fév", "Mar", "Avr", "Mai", "Juin",
    "Juil", "Août", "Sep", "Oct", "Nov", "Déc"
)

private val fullMonthLabels = listOf(
    "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
    "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
)

private fun formatEuros(amount: Double): String {
    val cents = (amount * 100.0).roundToInt()
    val whole = cents / 100
    val frac = kotlin.math.abs(cents % 100).toString().padStart(2, '0')
    return "$whole,$frac €"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarnetTimbresPage(
    uiState: MainUiState,
    onSelectStampYear: (Int) -> Unit,
    onSaveStamp: (Int, Int, String, Double, PaymentMethod) -> Unit,
    onApplyAnnualContribution: (Int, Double, String, PaymentMethod) -> Unit,
    onClearStamp: (Int, Int) -> Unit,
    onUpdateStampReminder: (Boolean, Int) -> Unit
) {
    val selectedYear = uiState.selectedStampYear
    val minAllowedYear = uiState.minStampYear
    val canGoPreviousYear = selectedYear > minAllowedYear
    val canGoNextYear = selectedYear < uiState.currentYear + 1

    val stamps = remember(selectedYear, uiState.stampsByYear) {
        uiState.stampsForYear(selectedYear)
    }
    val thirteenthStamp = remember(selectedYear, uiState.stampsByYear) {
        uiState.thirteenthStampForYear(selectedYear)
    }
    val allStampsForTax = remember(stamps, thirteenthStamp) {
        stamps + thirteenthStamp
    }

    val paidCount = remember(stamps) { stamps.count { it.isPaid } }
    val totalPaidIncluding13th = remember(allStampsForTax) { allStampsForTax.count { it.isPaid } }
    val totalCotise = remember(allStampsForTax) { allStampsForTax.filter { it.isPaid }.sumOf { it.amountEuros } }
    val creditImpot = totalCotise * 0.66
    val coutReel = totalCotise - creditImpot

    // Seule l'année en cours donne lieu à alerte de retard et notification (en tenant compte du mois d'adhésion éventuel)
    val overdueStamps = remember(
        stamps,
        selectedYear,
        uiState.currentYear,
        uiState.currentMonth,
        minAllowedYear,
        uiState.membershipMonthInMinYear
    ) {
        if (selectedYear != uiState.currentYear) {
            emptyList()
        } else {
            val firstActiveMonth = if (selectedYear == minAllowedYear) uiState.membershipMonthInMinYear else 1
            stamps.filter { stamp ->
                !stamp.isPaid &&
                    stamp.stampNumber >= firstActiveMonth &&
                    stamp.stampNumber < uiState.currentMonth
            }
        }
    }

    var editingStampNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var showAnnualContributionSheet by rememberSaveable { mutableStateOf(false) }
    var reminderDayExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Carte des 12 Timbres avec sélecteur d'année borné à l'année d'adhésion, vignettes hachurées et cotisation annuelle
        item {
            CgtSiteCard(cornerRadius = CgtRadius.Card) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // En-tête : Titre + Sélecteur d'année + Badge X/12
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mes 13 Timbres",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = CgtStampPaidGreen.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "$totalPaidIncluding13th / 13 pointés ($paidCount/12 mois)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CgtStampPaidGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Sélecteur d'année limité à l'année d'adhésion (< 2026 >)
                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    IconButton(
                                        onClick = { onSelectStampYear(selectedYear - 1) },
                                        enabled = canGoPreviousYear,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ChevronLeft,
                                            contentDescription = "Année précédente"
                                        )
                                    }
                                    Text(
                                        text = selectedYear.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    IconButton(
                                        onClick = { onSelectStampYear(selectedYear + 1) },
                                        enabled = canGoNextYear,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = "Année suivante"
                                        )
                                    }
                                }
                            }
                            if (!canGoPreviousYear) {
                                Text(
                                    text = "Adhésion : $minAllowedYear",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 2.dp, end = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Grille interactive des 12 mois (3 lignes x 4 colonnes)
                    val firstActiveMonth = if (selectedYear == minAllowedYear) uiState.membershipMonthInMinYear else 1
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stamps.chunked(4).forEach { rowStamps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowStamps.forEach { stamp ->
                                    val label = shortMonthLabels[stamp.stampNumber - 1]
                                    // Seule l'année en cours déclenche la vignette hachurée rouge de retard
                                    val isOverdue = !stamp.isPaid &&
                                        selectedYear == uiState.currentYear &&
                                        stamp.stampNumber >= firstActiveMonth &&
                                        stamp.stampNumber < uiState.currentMonth
                                    val isCurrentMonth = !stamp.isPaid &&
                                        selectedYear == uiState.currentYear &&
                                        stamp.stampNumber == uiState.currentMonth

                                    StampMonthTile(
                                        label = label,
                                        stamp = stamp,
                                        isOverdue = isOverdue,
                                        isCurrentMonth = isCurrentMonth,
                                        onClick = { editingStampNumber = stamp.stampNumber },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Vignette dédiée au 13e Timbre (FNI / Solidarité)
                    Surface(
                        color = if (thirteenthStamp.isPaid) CgtStampPaidGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(CgtRadius.Card),
                        border = BorderStroke(
                            1.dp,
                            if (thirteenthStamp.isPaid) CgtStampPaidGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CgtRadius.Card))
                            .clickable { editingStampNumber = 13 }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "13e Timbre — FNI / Solidarité",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (thirteenthStamp.isPaid) CgtStampPaidGreen else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (thirteenthStamp.isPaid) {
                                        "Pointé le ${thirteenthStamp.paymentDate.ifBlank { selectedYear.toString() }}"
                                    } else {
                                        "Optionnel — cliquez pour pointer ce timbre"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (thirteenthStamp.isPaid) "${thirteenthStamp.amountEuros.roundToInt()} €" else "À pointer",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (thirteenthStamp.isPaid) CgtStampPaidGreen else CgtRed,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Option pour appliquer une cotisation annuelle répartie sur les 12 mois
                    FilledTonalButton(
                        onClick = { showAnnualContributionSheet = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CgtRedSoft,
                            contentColor = CgtRed
                        ),
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(
                            Icons.Default.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Appliquer une cotisation annuelle ($selectedYear)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Message en rouge en bas des timbres (uniquement pour l'année en cours)
                    if (overdueStamps.isNotEmpty()) {
                        val overdueNames = overdueStamps.joinToString(", ") {
                            fullMonthLabels[it.stampNumber - 1]
                        }
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = CgtRed.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CgtRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = CgtRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Cotisation non acquittée pour : $overdueNames. Cliquez sur le mois concerné pour régulariser.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CgtRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Calculateur Fiscal (66 %) dynamique
        item {
            CgtSiteCard(cornerRadius = CgtRadius.Card) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Calculateur Fiscal 66 % ($selectedYear)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Cumul cotisé", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatEuros(totalCotise), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Crédit d'impôt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("- ${formatEuros(creditImpot)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CgtStampPaidGreen)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Coût réel", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatEuros(coutReel), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = CgtRed)
                        }
                    }
                }
            }
        }

        // 3. Carte Notification de rappel des cotisations (active uniquement pour l'année en cours)
        item {
            CgtSiteCard(cornerRadius = CgtRadius.Card) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = CgtRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Rappel de cotisation (${uiState.currentYear})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Seule l'année en cours donne lieu à notification et rappel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.memberCard.monthlyReminderEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateStampReminder(enabled, uiState.memberCard.reminderDayOfMonth)
                            }
                        )
                    }

                    if (uiState.memberCard.monthlyReminderEnabled) {
                        Spacer(Modifier.height(12.dp))
                        ExposedDropdownMenuBox(
                            expanded = reminderDayExpanded,
                            onExpandedChange = { reminderDayExpanded = !reminderDayExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = "Le ${uiState.memberCard.reminderDayOfMonth} de chaque mois",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jour du rappel mensuel") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = reminderDayExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = reminderDayExpanded,
                                onDismissRequest = { reminderDayExpanded = false }
                            ) {
                                (1..28).forEach { day ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Le $day du mois",
                                                fontWeight = if (day == uiState.memberCard.reminderDayOfMonth) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            onUpdateStampReminder(true, day)
                                            reminderDayExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Feuille modale pour remplir ou modifier un timbre individuel (1..13) au clic
    val activeStampNumber = editingStampNumber
    if (activeStampNumber != null) {
        val currentStamp = allStampsForTax.first { it.stampNumber == activeStampNumber }
        ModalBottomSheet(
            onDismissRequest = { editingStampNumber = null },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            StampEditSheetContent(
                year = selectedYear,
                monthName = if (activeStampNumber == 13) "13e Timbre (FNI / Solidarité)" else fullMonthLabels[activeStampNumber - 1],
                stamp = currentStamp,
                defaultTodayDate = uiState.todayDateLabel,
                defaultAmountEuros = uiState.memberCard.monthlyContributionEuros,
                defaultPaymentMethod = uiState.memberCard.paymentMethod,
                onCancel = { editingStampNumber = null },
                onClear = {
                    onClearStamp(selectedYear, activeStampNumber)
                    editingStampNumber = null
                },
                onSave = { dateStr, amount, method ->
                    onSaveStamp(selectedYear, activeStampNumber, dateStr, amount, method)
                    editingStampNumber = null
                }
            )
        }
    }

    // Feuille modale pour appliquer une cotisation annuelle répartie sur les 12 mois
    if (showAnnualContributionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAnnualContributionSheet = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AnnualContributionSheetContent(
                year = selectedYear,
                defaultTodayDate = uiState.todayDateLabel,
                defaultAnnualAmountEuros = uiState.memberCard.monthlyContributionEuros * 12.0,
                defaultPaymentMethod = uiState.memberCard.paymentMethod,
                onCancel = { showAnnualContributionSheet = false },
                onApply = { annualAmount, dateStr, method ->
                    onApplyAnnualContribution(selectedYear, annualAmount, dateStr, method)
                    showAnnualContributionSheet = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnualContributionSheetContent(
    year: Int,
    defaultTodayDate: String,
    defaultAnnualAmountEuros: Double,
    defaultPaymentMethod: PaymentMethod,
    onCancel: () -> Unit,
    onApply: (Double, String, PaymentMethod) -> Unit
) {
    var annualAmountText by rememberSaveable {
        val initial = if (defaultAnnualAmountEuros > 0.0) defaultAnnualAmountEuros else 180.0
        mutableStateOf(if (initial % 1.0 == 0.0) initial.toInt().toString() else initial.toString())
    }
    var paymentDate by rememberSaveable { mutableStateOf(defaultTodayDate) }
    var paymentMethod by rememberSaveable { mutableStateOf(defaultPaymentMethod) }
    var methodExpanded by remember { mutableStateOf(false) }

    val parsedAnnual = annualAmountText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val monthlySplit = parsedAnnual / 12.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Cotisation annuelle — $year",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = CgtRed
        )

        Text(
            text = "Saisissez le montant total réglé pour l'année $year : il sera automatiquement réparti sur les 12 mois.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = annualAmountText,
            onValueChange = { annualAmountText = it },
            label = { Text("Montant annuel total (€)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Surface(
            color = CgtStampPaidGreen.copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Répartition sur 12 mois :",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${formatEuros(monthlySplit)} / mois",
                    style = MaterialTheme.typography.titleSmall,
                    color = CgtStampPaidGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        OutlinedTextField(
            value = paymentDate,
            onValueChange = { paymentDate = it },
            label = { Text("Date du règlement (JJ/MM/AAAA)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = methodExpanded,
            onExpandedChange = { methodExpanded = !methodExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = paymentMethod.label,
                onValueChange = {},
                readOnly = true,
                label = { Text("Mode de règlement") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded)
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = methodExpanded,
                onDismissRequest = { methodExpanded = false }
            ) {
                PaymentMethod.entries.forEach { method ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = method.label,
                                fontWeight = if (method == paymentMethod) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            paymentMethod = method
                            methodExpanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Annuler", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    val validAnnual = if (parsedAnnual > 0.0) parsedAnnual else defaultAnnualAmountEuros
                    onApply(
                        validAnnual,
                        paymentDate.ifBlank { defaultTodayDate },
                        paymentMethod
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Valider les 12 mois", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StampMonthTile(
    label: String,
    stamp: LocalStampEntity,
    isOverdue: Boolean,
    isCurrentMonth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        stamp.isPaid -> CgtStampPaidGreen.copy(alpha = 0.14f)
        isOverdue -> CgtRed.copy(alpha = 0.08f)
        isCurrentMonth -> CgtStampDueOrange.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = when {
        stamp.isPaid -> CgtStampPaidGreen
        isOverdue -> CgtRed
        isCurrentMonth -> CgtStampDueOrange
        else -> CgtStampFutureGrey
    }
    val border = when {
        isOverdue -> BorderStroke(1.5.dp, CgtRed)
        stamp.isPaid -> BorderStroke(1.dp, CgtStampPaidGreen.copy(alpha = 0.4f))
        else -> null
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = border,
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (isOverdue) {
                    // Vignette hachurée en rouge pour un mois dépassé non acquitté
                    Modifier.drawBehind {
                        val step = 9.dp.toPx()
                        val stroke = 1.5.dp.toPx()
                        val hatchColor = CgtRed.copy(alpha = 0.22f)
                        var x = -size.height
                        while (x < size.width + size.height) {
                            drawLine(
                                color = hatchColor,
                                start = Offset(x, size.height),
                                end = Offset(x + size.height, 0f),
                                strokeWidth = stroke
                            )
                            x += step
                        }
                    }
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
            if (stamp.isPaid) {
                Text(
                    text = "${stamp.amountEuros.roundToInt()} €",
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                )
            } else if (isOverdue) {
                Text(
                    text = "À régler",
                    style = MaterialTheme.typography.labelSmall,
                    color = CgtRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StampEditSheetContent(
    year: Int,
    monthName: String,
    stamp: LocalStampEntity,
    defaultTodayDate: String,
    defaultAmountEuros: Double,
    defaultPaymentMethod: PaymentMethod,
    onCancel: () -> Unit,
    onClear: () -> Unit,
    onSave: (String, Double, PaymentMethod) -> Unit
) {
    // Pré-rempli avec la date d'aujourd'hui si non encore payé, ou la date enregistrée si déjà rempli
    var paymentDate by rememberSaveable {
        mutableStateOf(if (stamp.isPaid && stamp.paymentDate.isNotBlank()) stamp.paymentDate else defaultTodayDate)
    }
    var amountText by rememberSaveable {
        val initialAmount = if (stamp.isPaid) stamp.amountEuros else defaultAmountEuros
        mutableStateOf(
            if (initialAmount % 1.0 == 0.0) initialAmount.toInt().toString() else initialAmount.toString()
        )
    }
    var paymentMethod by rememberSaveable {
        mutableStateOf(if (stamp.isPaid) stamp.paymentMethod else defaultPaymentMethod)
    }
    var methodExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Timbre — $monthName $year",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = CgtRed
        )

        OutlinedTextField(
            value = paymentDate,
            onValueChange = { paymentDate = it },
            label = { Text("Date du règlement (JJ/MM/AAAA)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Montant de la cotisation (€)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = methodExpanded,
            onExpandedChange = { methodExpanded = !methodExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = paymentMethod.label,
                onValueChange = {},
                readOnly = true,
                label = { Text("Mode de règlement") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded)
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = methodExpanded,
                onDismissRequest = { methodExpanded = false }
            ) {
                PaymentMethod.entries.forEach { method ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = method.label,
                                fontWeight = if (method == paymentMethod) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            paymentMethod = method
                            methodExpanded = false
                        }
                    )
                }
            }
        }

        if (stamp.isPaid) {
            TextButton(
                onClick = onClear,
                colors = ButtonDefaults.textButtonColors(contentColor = CgtRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Supprimer ce pointage (marquer non payé)", fontWeight = FontWeight.SemiBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Annuler", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    val parsedAmount = amountText.replace(',', '.').toDoubleOrNull() ?: defaultAmountEuros
                    onSave(
                        paymentDate.ifBlank { defaultTodayDate },
                        parsedAmount,
                        paymentMethod
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Valider", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ============================================================================
// ONGLET 4 : UL FHA (Hub Contact 3 cartes + Bloc sombre Nos Locaux & Permanences)
// ============================================================================

@Composable
private fun UlFhaTabScreen(
    uiState: MainUiState,
    onOpenForm: (ActiveFormType) -> Unit
) {
    val uriHandler = LocalUriHandler.current

    val openMapsDestination: () -> Unit = {
        val encodedDestination = "Espace+Sabart,+10+Avenue+de+l%27Ayroule,+09400+Tarascon-sur-Ari%C3%A8ge"
        runCatching {
            uriHandler.openUri("geo:0,0?q=$encodedDestination")
        }.onFailure {
            runCatching {
                uriHandler.openUri("https://www.google.com/maps/dir/?api=1&destination=$encodedDestination")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3 cartes du Hub Contact (branchées sur cgt-wp-forms)
        item {
            ContactHubActionCard(
                icon = Icons.Default.PersonAdd,
                title = "Je souhaite me syndiquer",
                subtitle = "Rejoindre la CGT en Haute-Ariège",
                onClick = { onOpenForm(ActiveFormType.ADHESION) }
            )
        }
        item {
            ContactHubActionCard(
                icon = Icons.Default.MailOutline,
                title = "Je souhaite contacter l'Union Locale",
                subtitle = "Une question, une info, un échange avec l'UL",
                onClick = { onOpenForm(ActiveFormType.CONTACT) }
            )
        }
        item {
            ContactHubActionCard(
                icon = Icons.Default.Shield,
                title = "J'ai besoin d'aide",
                subtitle = "Défense salarié, problème au travail, permanence",
                onClick = { onOpenForm(ActiveFormType.PERMANENCE) }
            )
        }

        // Bloc sombre "Nos Locaux & Permanences" calqué sur le footer officiel du site
        item {
            Spacer(Modifier.height(4.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(CgtRadius.Panel),
                color = CgtDarkHeader,
                shadowElevation = 3.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(CgtRed)
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Image(
                            painter = painterResource(Res.drawable.banniere_ul_blanc),
                            contentDescription = "Union Locale CGT Foix Haute-Ariège",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(32.dp)
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "L'Union Locale CGT de Foix et de la Haute-Ariège rassemble tous les syndicats CGT de son périmètre et rattache directement les salarié·e·s isolé·e·s au sein de son syndicat multiprofessionnel (Multipros).",
                            style = MaterialTheme.typography.bodySmall,
                            color = CgtDarkHeaderMuted,
                            lineHeight = 18.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawRect(
                                        color = CgtRed,
                                        topLeft = Offset.Zero,
                                        size = androidx.compose.ui.geometry.Size(2.dp.toPx(), size.height)
                                    )
                                }
                                .padding(start = 10.dp)
                        ) {
                            Text(
                                text = "Une lutte dans votre entreprise, une info à partager ? Contactez l'UL",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            color = Color.White.copy(alpha = 0.12f)
                        )

                        Text(
                            text = "NOS LOCAUX & PERMANENCES",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        FooterInfoRow(
                            icon = Icons.Default.Place,
                            text = uiState.ulInfo.address
                        )
                        FooterInfoRow(
                            icon = Icons.Default.Phone,
                            text = uiState.ulInfo.phoneDisplay,
                            onClick = { runCatching { uriHandler.openUri("tel:${uiState.ulInfo.phone}") } }
                        )
                        FooterInfoRow(
                            icon = Icons.Default.MailOutline,
                            text = uiState.ulInfo.email,
                            onClick = { runCatching { uriHandler.openUri("mailto:${uiState.ulInfo.email}") } }
                        )
                        FooterInfoRow(
                            icon = Icons.Default.MailOutline,
                            text = "Permanence : ${uiState.ulInfo.permanenceEmail}",
                            onClick = { runCatching { uriHandler.openUri("mailto:${uiState.ulInfo.permanenceEmail}") } }
                        )
                        FooterInfoRow(
                            icon = Icons.Default.Schedule,
                            text = uiState.ulInfo.openingHours.joinToString("\n")
                        )
                        FooterInfoRow(
                            icon = Icons.Default.Public,
                            text = "Page Facebook officielle de l'UL",
                            onClick = { runCatching { uriHandler.openUri(uiState.ulInfo.facebookUrl) } }
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = openMapsDestination,
                                shape = RoundedCornerShape(CgtRadius.Button),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Plan GPS", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    runCatching { uriHandler.openUri("tel:${uiState.ulInfo.phone}") }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                                shape = RoundedCornerShape(CgtRadius.Button),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Appeler", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactHubActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    CgtSiteCard(
        cornerRadius = CgtRadius.Card,
        modifier = Modifier
            .clip(RoundedCornerShape(CgtRadius.Card))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CgtIconCircleBadge(icon = icon)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FooterInfoRow(
    icon: ImageVector,
    text: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CgtRed,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (onClick != null) Color.White else CgtDarkHeaderMuted,
            fontWeight = if (onClick != null) FontWeight.SemiBold else FontWeight.Normal,
            lineHeight = 18.sp
        )
    }
}

// ============================================================================
// ONGLET 5 : OUTILS (Encart TPE/Urgence à barre rouge + Livret + Boîte à outils)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OutilsTabScreen(
    uiState: MainUiState,
    onOpenPermanenceForm: () -> Unit,
    onOpenContactForm: () -> Unit,
    onUnlockMilitant: (String) -> Unit,
    onClearMilitantError: () -> Unit,
    onLockMilitant: () -> Unit,
    onOpenAgendaTrainings: () -> Unit
) {
    var showUrgenceSheet by rememberSaveable { mutableStateOf(false) }
    var showLivretSheet by rememberSaveable { mutableStateOf(false) }
    var showMilitantSheet by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Encart Urgence / Salariés isolés & TPE fidèle à .cgt-tpe-box (barre rouge 5.dp à gauche)
        item {
            CgtAccentLeftPanel {
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(
                        color = CgtRedSoft,
                        shape = RoundedCornerShape(CgtRadius.Pill)
                    ) {
                        Text(
                            text = "URGENCE & DÉFENSE SALARIÉ",
                            style = MaterialTheme.typography.labelSmall,
                            color = CgtRed,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Problème avec mon employeur ? Vous n'êtes pas seul·e",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Convocation, sanction, salaire impayé, accident ou harcèlement : adoptez les premiers réflexes et contactez nos conseillers du salarié en Ariège (09).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(10.dp))

                    listOf(
                        "Check-list des premiers réflexes juridiques (hors-ligne)",
                        "Annuaire des Conseillers du Salarié CGT 09",
                        "Lien direct vers la demande de permanence"
                    ).forEach { point ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = CgtRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = { showUrgenceSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Voir les premiers réflexes & Conseillers 09",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onOpenPermanenceForm,
                        shape = RoundedCornerShape(CgtRadius.Button),
                        border = BorderStroke(1.dp, CgtRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CgtRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Demander un RDV permanence juridique",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Livret du Syndiqué & Fiches « Mes Droits » (100 % Hors-Ligne)
        item {
            CgtSiteCard(
                cornerRadius = CgtRadius.Card,
                modifier = Modifier
                    .clip(RoundedCornerShape(CgtRadius.Card))
                    .clickable { showLivretSheet = true }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CgtIconCircleBadge(icon = Icons.AutoMirrored.Filled.MenuBook)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = CgtRedSoft,
                                shape = RoundedCornerShape(CgtRadius.Pill)
                            ) {
                                Text(
                                    text = "100 % HORS-LIGNE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CgtRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Livret & Fiches « Mes Droits »",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Contrat de travail, salaires, congés, maladie, accident du travail, harcèlement, licenciement, lexique CGT / Multipros et fonctionnement de l'Union Locale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. Boîte à outils Militants & Élus / Formation Syndicale (CFESES)
        item {
            CgtSiteCard(cornerRadius = CgtRadius.Card) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CgtIconCircleBadge(icon = Icons.Default.Security)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Boîte à outils Élus & Militants",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (uiState.isMilitantUnlocked) {
                                Surface(
                                    color = CgtStampPaidGreen.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(CgtRadius.Pill),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "DÉVERROUILLÉ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CgtStampPaidGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "CSE / DS, formations CFESES & alerte terrain",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Modèles de courriers (bons de délégation, ordre du jour CSE, inspection du travail), droit légal à la formation syndicale (CFESES) et remontée d'alerte terrain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { showMilitantSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                        shape = RoundedCornerShape(CgtRadius.Button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isMilitantUnlocked) {
                                "Ouvrir la boîte à outils militant"
                            } else {
                                "Déverrouiller avec le Code Militant UL"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showUrgenceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUrgenceSheet = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            UrgenceJuridiqueSheetContent(
                checklist = uiState.emergencyChecklist,
                conseillers = uiState.conseillersSalarie,
                ulInfo = uiState.ulInfo,
                onOpenPermanenceForm = onOpenPermanenceForm,
                onDismiss = { showUrgenceSheet = false }
            )
        }
    }

    if (showLivretSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLivretSheet = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LivretDroitsSheetContent(
                sheets = uiState.livretSheets,
                onDismiss = { showLivretSheet = false }
            )
        }
    }

    if (showMilitantSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMilitantSheet = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            EspaceMilitantSheetContent(
                isUnlocked = uiState.isMilitantUnlocked,
                unlockError = uiState.militantUnlockError,
                templates = uiState.militantTemplates,
                trainings = uiState.cfesesTrainings,
                onUnlock = onUnlockMilitant,
                onClearError = onClearMilitantError,
                onLock = onLockMilitant,
                onOpenAgendaTrainings = onOpenAgendaTrainings,
                onOpenContactFieldReport = onOpenContactForm,
                onDismiss = { showMilitantSheet = false }
            )
        }
    }
}