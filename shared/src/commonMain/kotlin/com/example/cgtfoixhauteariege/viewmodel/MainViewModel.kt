package com.example.cgtfoixhauteariege.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cgtfoixhauteariege.data.CalendarRepository
import com.example.cgtfoixhauteariege.data.FormsRepository
import com.example.cgtfoixhauteariege.data.LocalCacheStore
import com.example.cgtfoixhauteariege.data.LocalMemberStorage
import com.example.cgtfoixhauteariege.data.NewsRepository
import com.example.cgtfoixhauteariege.data.OfflineLivretData
import com.example.cgtfoixhauteariege.data.PushBridge
import com.example.cgtfoixhauteariege.data.PushRepository
import com.example.cgtfoixhauteariege.deleteLocalFileIfExists
import com.example.cgtfoixhauteariege.getCurrentLocalDate
import com.example.cgtfoixhauteariege.model.*
import com.example.cgtfoixhauteariege.network.AdhesionFormRequest
import com.example.cgtfoixhauteariege.network.ContactFormRequest
import com.example.cgtfoixhauteariege.network.EventTypeDto
import com.example.cgtfoixhauteariege.network.FormSubmissionResult
import com.example.cgtfoixhauteariege.network.FormSuccessResponse
import com.example.cgtfoixhauteariege.network.PermanenceFormPayload
import com.example.cgtfoixhauteariege.network.WpCategoryDto
import com.example.cgtfoixhauteariege.scheduleNewsBackgroundAlerts
import com.example.cgtfoixhauteariege.scheduleStampMonthlyReminder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveFormType {
    CONTACT,
    ADHESION,
    PERMANENCE
}

data class FormSubmitUiState(
    val isSubmitting: Boolean = false,
    val successResponse: FormSuccessResponse? = null,
    val globalError: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

data class MainUiState(
    val selectedTab: CgtMainTab = CgtMainTab.ACTUS,
    val selectedSector: SectorFilter = SectorFilter.ALL,
    val wpCategories: List<WpCategoryDto> = emptyList(),
    val selectedCategoryId: Int? = null,
    val isNewsLoading: Boolean = false,
    val isNewsLoadingMore: Boolean = false,
    val newsPage: Int = 1,
    val newsTotalPages: Int = 1,
    val newsStatusMessage: String? = null,
    val selectedEventTypeSlug: String = "all",
    val calendarTypes: List<EventTypeDto> = emptyList(),
    val allCalendarEvents: List<EventDto> = defaultDemoEvents(),
    val showPastEvents: Boolean = false,
    val calendarServerUtc: String = "",
    val isCalendarLoading: Boolean = false,
    val calendarStatusMessage: String? = null,
    val carnetPageIndex: Int = 0, // 0 = Identité, 1 = Timbres (swipe gauche/droite)
    val memberCard: LocalMemberCardEntity = LocalMemberCardEntity(
        unionName = "UL CGT Foix & Haute-Ariège",
        federation = CgtFederations.officialList.first(),
        establishmentCity = "Foix",
        establishmentPostalCode = "09000"
    ),
    val currentYear: Int = 2026,
    val currentMonth: Int = 10, // Octobre
    val todayDateLabel: String = "16/10/2026",
    val selectedStampYear: Int = 2026,
    val stampsByYear: Map<Int, List<LocalStampEntity>> = mapOf(
        2026 to defaultDemoStampsForYear(2026, 10)
    ),
    val topicMobilisationsSubscribed: Boolean = true,
    val topicActualitesSubscribed: Boolean = true,
    val topicMilitantsSubscribed: Boolean = false,
    val calendarPushServerEnabled: Boolean = false,
    val calendarPushRequiresAppKey: Boolean = false,
    val subscribedPushTopics: Set<String> = setOf("all"),
    val pushSyncMessage: String? = null,
    val isMilitantUnlocked: Boolean = false,
    val militantUnlockError: String? = null,
    val emergencyChecklist: List<EmergencyStepDto> = OfflineLivretData.emergencyChecklist,
    val conseillersSalarie: List<ConseillerDto> = OfflineLivretData.conseillersSalarie09,
    val livretSheets: List<SheetDto> = OfflineLivretData.livretSheets,
    val militantTemplates: List<SheetDto> = OfflineLivretData.militantTemplates,
    val cfesesTrainings: List<TrainingDto> = OfflineLivretData.cfesesTrainings,
    val articles: List<ArticleDto> = defaultDemoArticles(),
    val upcomingEvents: List<EventDto> = defaultDemoEvents(),
    val ulInfo: UlInfoDto = UlInfoDto(),
    val activeFormSheet: ActiveFormType? = null,
    val formSubmitState: FormSubmitUiState = FormSubmitUiState(),
    val isFormsApiKeyConfigured: Boolean = false
) {
    /**
     * Année minimale autorisée pour le retour en arrière dans les timbres :
     * extraite de la date d'adhésion (JJ/MM/AAAA), ou par défaut l'année en cours.
     */
    val minStampYear: Int
        get() {
            val regex = Regex("""\b(19\d{2}|20\d{2})\b""")
            val match = regex.find(memberCard.membershipDate)
            val parsedYear = match?.value?.toIntOrNull()
            return if (parsedYear != null && parsedYear in 1950..currentYear) {
                parsedYear
            } else {
                currentYear
            }
        }

    /**
     * Si l'adhésion a eu lieu durant l'année [minStampYear], retourne le mois d'adhésion (1..12).
     */
    val membershipMonthInMinYear: Int
        get() {
            val parts = memberCard.membershipDate.trim().split("/", "-", ".")
            if (parts.size >= 3) {
                val m = parts[1].toIntOrNull()
                val y = parts[2].take(4).toIntOrNull()
                if (m != null && m in 1..12 && y == minStampYear) {
                    return m
                }
            }
            return 1
        }

    /**
     * Retourne les 12 timbres mensuels (1..12) pour [year].
     */
    fun stampsForYear(year: Int): List<LocalStampEntity> {
        val existing = stampsByYear[year].orEmpty().associateBy { it.stampNumber }
        return (1..12).map { month ->
            existing[month] ?: LocalStampEntity(
                year = year,
                stampNumber = month,
                isPaid = false,
                paymentDate = "",
                amountEuros = memberCard.monthlyContributionEuros,
                paymentMethod = memberCard.paymentMethod
            )
        }
    }

    /**
     * Retourne le 13e timbre (FNI / Solidarité) pour [year].
     */
    fun thirteenthStampForYear(year: Int): LocalStampEntity {
        val existing = stampsByYear[year].orEmpty().firstOrNull { it.stampNumber == 13 }
        return existing ?: LocalStampEntity(
            year = year,
            stampNumber = 13,
            isPaid = false,
            paymentDate = "",
            amountEuros = memberCard.monthlyContributionEuros,
            paymentMethod = memberCard.paymentMethod
        )
    }

    /**
     * Retourne l'ensemble des timbres (1..13) pour [year] pour le calcul fiscal 66 %.
     */
    fun allStampsIncluding13th(year: Int): List<LocalStampEntity> =
        stampsForYear(year) + thirteenthStampForYear(year)
}

class MainViewModel : ViewModel() {

    private val cacheStore = LocalCacheStore()
    private val memberStorage = LocalMemberStorage()
    private val newsRepository = NewsRepository(cacheStore)
    private val calendarRepository = CalendarRepository(cacheStore)
    private val formsRepository = FormsRepository()
    private val pushRepository = PushRepository()

    private val _uiState = MutableStateFlow(createInitialUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        hydrateFromLocalCache()
        val state = _uiState.value
        scheduleStampMonthlyReminder(
            enabled = state.memberCard.monthlyReminderEnabled,
            dayOfMonth = state.memberCard.reminderDayOfMonth
        )
        scheduleNewsBackgroundAlerts(enabled = state.topicActualitesSubscribed)
        observePushBridge()
        refreshNews()
        refreshCalendar(forceFullRefresh = false)
    }

    private fun observePushBridge() {
        viewModelScope.launch {
            PushBridge.latestToken.collect { token ->
                if (!token.isNullOrBlank()) {
                    memberStorage.saveFcmToken(token)
                    syncPushSubscriptionIfTokenPresent()
                }
            }
        }
        viewModelScope.launch {
            PushBridge.openedPushEventId.collect { eventId ->
                if (eventId != null) {
                    selectTab(CgtMainTab.AGENDA)
                    refreshCalendar(forceFullRefresh = true)
                    PushBridge.consumeOpenedPushEvent()
                }
            }
        }
    }

    private fun createInitialUiState(): MainUiState {
        val now = getCurrentLocalDate()
        val todayLabel = "${now.day.toString().padStart(2, '0')}/${now.month.toString().padStart(2, '0')}/${now.year}"
        val savedCard = memberStorage.loadMemberCard() ?: LocalMemberCardEntity(
            unionName = "UL CGT Foix & Haute-Ariège",
            federation = CgtFederations.officialList.first(),
            establishmentCity = "Foix",
            establishmentPostalCode = "09000"
        )
        val savedStamps = memberStorage.loadStampsByYear() ?: mapOf(
            now.year to defaultDemoStampsForYear(now.year, now.month)
        )
        val unlocked = memberStorage.loadMilitantUnlocked()
        val newsAlerts = memberStorage.loadNewsAlertsEnabled()
        val calendarPush = memberStorage.loadCalendarPushEnabled()
        val pushTopics = memberStorage.loadPushTopics()

        return MainUiState(
            memberCard = savedCard,
            currentYear = now.year,
            currentMonth = now.month,
            todayDateLabel = todayLabel,
            selectedStampYear = now.year,
            stampsByYear = savedStamps,
            topicMobilisationsSubscribed = calendarPush,
            topicActualitesSubscribed = newsAlerts,
            topicMilitantsSubscribed = unlocked && "syndique" in pushTopics,
            subscribedPushTopics = pushTopics,
            isMilitantUnlocked = unlocked,
            isFormsApiKeyConfigured = formsRepository.isApiKeyConfigured()
        )
    }

    private fun hydrateFromLocalCache() {
        val cachedCategories = newsRepository.loadCachedCategories()
        val cachedArticles = newsRepository.loadCachedArticles()
        val cachedTypes = calendarRepository.loadCachedTypes()
        val cachedEvents = calendarRepository.loadCachedEvents()
        val cachedServerUtc = calendarRepository.loadCachedServerUtc()

        _uiState.update { state ->
            val eventsSource = cachedEvents.ifEmpty { state.allCalendarEvents }
            state.copy(
                wpCategories = cachedCategories.ifEmpty { state.wpCategories },
                articles = cachedArticles.ifEmpty { state.articles },
                calendarTypes = cachedTypes.ifEmpty { state.calendarTypes },
                allCalendarEvents = eventsSource,
                calendarServerUtc = cachedServerUtc,
                upcomingEvents = filterCalendarEventsByTime(
                    events = eventsSource,
                    showPastEvents = state.showPastEvents,
                    serverUtc = cachedServerUtc
                )
            )
        }
    }

    fun refreshNews() {
        val activeCategoryId = _uiState.value.selectedCategoryId
        _uiState.update { it.copy(isNewsLoading = true, newsStatusMessage = null) }

        viewModelScope.launch {
            val catsResult = newsRepository.fetchCategories()
            val postsResult = newsRepository.fetchPosts(page = 1, categoryId = activeCategoryId)

            _uiState.update { state ->
                val updatedCats = catsResult.getOrNull() ?: state.wpCategories
                postsResult.fold(
                    onSuccess = { pageData ->
                        state.copy(
                            wpCategories = updatedCats,
                            articles = pageData.articles,
                            newsPage = pageData.page,
                            newsTotalPages = pageData.totalPages,
                            isNewsLoading = false,
                            newsStatusMessage = null
                        )
                    },
                    onFailure = {
                        val fallbackArticles = filterCachedArticlesByCategory(
                            cached = newsRepository.loadCachedArticles().ifEmpty { state.articles },
                            categoryId = activeCategoryId
                        )
                        state.copy(
                            wpCategories = updatedCats,
                            articles = fallbackArticles,
                            isNewsLoading = false,
                            newsStatusMessage = "Mode hors-ligne : affichage des derniers articles enregistrés."
                        )
                    }
                )
            }
        }
    }

    fun selectCategory(categoryId: Int?) {
        if (_uiState.value.selectedCategoryId == categoryId && !_uiState.value.isNewsLoading) return
        _uiState.update {
            it.copy(
                selectedCategoryId = categoryId,
                newsPage = 1,
                newsTotalPages = 1
            )
        }
        refreshNews()
    }

    fun loadMoreNews() {
        val current = _uiState.value
        if (current.isNewsLoading || current.isNewsLoadingMore || current.newsPage >= current.newsTotalPages) {
            return
        }
        val nextPage = current.newsPage + 1
        val categoryId = current.selectedCategoryId
        _uiState.update { it.copy(isNewsLoadingMore = true) }

        viewModelScope.launch {
            val result = newsRepository.fetchPosts(page = nextPage, categoryId = categoryId)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { pageData ->
                        state.copy(
                            articles = (state.articles + pageData.articles).distinctBy { it.id },
                            newsPage = pageData.page,
                            newsTotalPages = pageData.totalPages,
                            isNewsLoadingMore = false
                        )
                    },
                    onFailure = {
                        state.copy(
                            isNewsLoadingMore = false,
                            newsStatusMessage = "Impossible de charger plus d'articles (réseau indisponible)."
                        )
                    }
                )
            }
        }
    }

    fun refreshCalendar(forceFullRefresh: Boolean = true) {
        _uiState.update { it.copy(isCalendarLoading = true, calendarStatusMessage = null) }

        viewModelScope.launch {
            val syncResult = calendarRepository.syncCalendar(forceFullRefresh = forceFullRefresh)
            _uiState.update { state ->
                syncResult.fold(
                    onSuccess = { data ->
                        state.copy(
                            calendarTypes = data.types.ifEmpty { state.calendarTypes },
                            allCalendarEvents = data.allEvents,
                            calendarServerUtc = data.serverUtc,
                            calendarPushServerEnabled = data.pushEnabled,
                            calendarPushRequiresAppKey = data.requiresAppKey,
                            upcomingEvents = filterCalendarEventsByTime(
                                events = data.allEvents,
                                showPastEvents = state.showPastEvents,
                                serverUtc = data.serverUtc
                            ),
                            isCalendarLoading = false,
                            calendarStatusMessage = null
                        )
                    },
                    onFailure = {
                        val cached = calendarRepository.loadCachedEvents()
                        val eventsSource = cached.ifEmpty { state.allCalendarEvents }
                        state.copy(
                            allCalendarEvents = eventsSource,
                            upcomingEvents = filterCalendarEventsByTime(
                                events = eventsSource,
                                showPastEvents = state.showPastEvents,
                                serverUtc = state.calendarServerUtc
                            ),
                            isCalendarLoading = false,
                            calendarStatusMessage = "Mode hors-ligne : affichage du dernier agenda enregistré."
                        )
                    }
                )
            }
            if (syncResult.isSuccess) {
                syncPushSubscriptionIfTokenPresent()
            }
        }
    }

    fun toggleShowPastEvents(show: Boolean) {
        _uiState.update { state ->
            state.copy(
                showPastEvents = show,
                upcomingEvents = filterCalendarEventsByTime(
                    events = state.allCalendarEvents,
                    showPastEvents = show,
                    serverUtc = state.calendarServerUtc
                )
            )
        }
    }

    fun selectTab(tab: CgtMainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectEventType(slug: String) {
        _uiState.update { it.copy(selectedEventTypeSlug = slug) }
    }

    fun selectCarnetPage(index: Int) {
        _uiState.update { it.copy(carnetPageIndex = index.coerceIn(0, 1)) }
    }

    fun updateMemberCard(updatedCard: LocalMemberCardEntity) {
        val oldPhoto = _uiState.value.memberCard.photoLocalUri
        if (!oldPhoto.isNullOrBlank() && oldPhoto != updatedCard.photoLocalUri) {
            deleteLocalFileIfExists(oldPhoto)
        }
        _uiState.update { state ->
            val updatedState = state.copy(memberCard = updatedCard)
            val minYear = updatedState.minStampYear
            if (updatedState.selectedStampYear < minYear) {
                updatedState.copy(selectedStampYear = minYear)
            } else {
                updatedState
            }
        }
        memberStorage.saveMemberCard(_uiState.value.memberCard)
    }

    fun selectStampYear(year: Int) {
        _uiState.update { state ->
            val clampedYear = year.coerceIn(state.minStampYear, state.currentYear + 1)
            val existing = state.stampsByYear[clampedYear] ?: state.allStampsIncluding13th(clampedYear)
            state.copy(
                selectedStampYear = clampedYear,
                stampsByYear = state.stampsByYear + (clampedYear to existing)
            )
        }
        memberStorage.saveStampsByYear(_uiState.value.stampsByYear)
    }

    fun saveStamp(
        year: Int,
        stampNumber: Int,
        paymentDate: String,
        amountEuros: Double,
        paymentMethod: PaymentMethod
    ) {
        _uiState.update { state ->
            val currentList = state.allStampsIncluding13th(year)
            val updatedList = currentList.map { stamp ->
                if (stamp.stampNumber == stampNumber) {
                    stamp.copy(
                        isPaid = true,
                        paymentDate = paymentDate.trim(),
                        amountEuros = amountEuros,
                        paymentMethod = paymentMethod
                    )
                } else {
                    stamp
                }
            }
            state.copy(
                stampsByYear = state.stampsByYear + (year to updatedList),
                memberCard = state.memberCard.copy(
                    monthlyContributionEuros = if (stampNumber in 1..12) amountEuros else state.memberCard.monthlyContributionEuros,
                    paymentMethod = paymentMethod
                )
            )
        }
        memberStorage.saveStampsByYear(_uiState.value.stampsByYear)
        memberStorage.saveMemberCard(_uiState.value.memberCard)
    }

    /**
     * Applique une cotisation annuelle globale répartie équitablement sur les 12 mois de l'année
     * (en conservant l'état du 13e timbre FNI).
     */
    fun applyAnnualContribution(
        year: Int,
        annualAmountEuros: Double,
        paymentDate: String,
        paymentMethod: PaymentMethod
    ) {
        _uiState.update { state ->
            val monthlyAmount = kotlin.math.round((annualAmountEuros / 12.0) * 100.0) / 100.0
            val existing13th = state.thirteenthStampForYear(year)
            val updatedList = (1..12).map { month ->
                LocalStampEntity(
                    year = year,
                    stampNumber = month,
                    isPaid = true,
                    paymentDate = paymentDate.trim(),
                    amountEuros = monthlyAmount,
                    paymentMethod = paymentMethod
                )
            } + existing13th
            state.copy(
                stampsByYear = state.stampsByYear + (year to updatedList),
                memberCard = state.memberCard.copy(
                    monthlyContributionEuros = monthlyAmount,
                    paymentMethod = paymentMethod
                )
            )
        }
        memberStorage.saveStampsByYear(_uiState.value.stampsByYear)
        memberStorage.saveMemberCard(_uiState.value.memberCard)
    }

    fun clearStamp(year: Int, stampNumber: Int) {
        _uiState.update { state ->
            val currentList = state.allStampsIncluding13th(year)
            val updatedList = currentList.map { stamp ->
                if (stamp.stampNumber == stampNumber) {
                    stamp.copy(
                        isPaid = false,
                        paymentDate = ""
                    )
                } else {
                    stamp
                }
            }
            state.copy(
                stampsByYear = state.stampsByYear + (year to updatedList)
            )
        }
        memberStorage.saveStampsByYear(_uiState.value.stampsByYear)
    }

    fun updateStampReminder(enabled: Boolean, dayOfMonth: Int) {
        val safeDay = dayOfMonth.coerceIn(1, 28)
        _uiState.update { state ->
            state.copy(
                memberCard = state.memberCard.copy(
                    monthlyReminderEnabled = enabled,
                    reminderDayOfMonth = safeDay
                )
            )
        }
        memberStorage.saveMemberCard(_uiState.value.memberCard)
        scheduleStampMonthlyReminder(enabled, safeDay)
    }

    fun toggleTopicMobilisations(enabled: Boolean) {
        _uiState.update { it.copy(topicMobilisationsSubscribed = enabled, pushSyncMessage = null) }
        val state = _uiState.value
        memberStorage.savePushPreferences(
            newsAlertsEnabled = state.topicActualitesSubscribed,
            calendarPushEnabled = enabled,
            topics = state.subscribedPushTopics
        )
        syncPushSubscriptionIfTokenPresent()
    }

    fun toggleTopicActualites(enabled: Boolean) {
        _uiState.update { it.copy(topicActualitesSubscribed = enabled) }
        val state = _uiState.value
        memberStorage.savePushPreferences(
            newsAlertsEnabled = enabled,
            calendarPushEnabled = state.topicMobilisationsSubscribed,
            topics = state.subscribedPushTopics
        )
        scheduleNewsBackgroundAlerts(enabled)
    }

    fun toggleCalendarPushTopic(topicSlug: String) {
        _uiState.update { state ->
            val nextTopics = if (topicSlug == "all") {
                setOf("all")
            } else {
                val withoutAll = state.subscribedPushTopics - "all"
                val toggled = if (topicSlug in withoutAll) withoutAll - topicSlug else withoutAll + topicSlug
                toggled.ifEmpty { setOf("all") }
            }
            state.copy(subscribedPushTopics = nextTopics, pushSyncMessage = null)
        }
        val state = _uiState.value
        memberStorage.savePushPreferences(
            newsAlertsEnabled = state.topicActualitesSubscribed,
            calendarPushEnabled = state.topicMobilisationsSubscribed,
            topics = state.subscribedPushTopics
        )
        syncPushSubscriptionIfTokenPresent()
    }

    private fun syncPushSubscriptionIfTokenPresent() {
        val token = memberStorage.loadFcmToken()
        val state = _uiState.value
        if (token.isNullOrBlank() || !state.calendarPushServerEnabled) return

        viewModelScope.launch {
            val result = if (state.topicMobilisationsSubscribed) {
                pushRepository.registerDevice(
                    pushToken = token,
                    topics = state.subscribedPushTopics.toList(),
                    requiresAppKey = state.calendarPushRequiresAppKey
                ).map { "Appareil enregistré sur cgt-fha.fr (${it.topics.joinToString(", ")})" }
            } else {
                pushRepository.unregisterDevice(
                    pushToken = token,
                    requiresAppKey = state.calendarPushRequiresAppKey
                ).map { "Notifications Push agenda désactivées sur le serveur." }
            }
            _uiState.update { current ->
                current.copy(
                    pushSyncMessage = result.getOrElse { "Synchronisation Push différée (réseau ou config)." }
                )
            }
        }
    }

    fun unlockMilitantSpace(rawCode: String) {
        val normalized = rawCode.trim().uppercase()
        if (normalized in OfflineLivretData.validMilitantCodes) {
            _uiState.update { state ->
                state.copy(
                    isMilitantUnlocked = true,
                    topicMilitantsSubscribed = true,
                    militantUnlockError = null
                )
            }
            memberStorage.saveMilitantUnlocked(true)
        } else {
            _uiState.update {
                it.copy(militantUnlockError = "Code militant non reconnu. Demandez le code UL auprès de la permanence.")
            }
        }
    }

    fun clearMilitantError() {
        _uiState.update { it.copy(militantUnlockError = null) }
    }

    fun lockMilitantSpace() {
        _uiState.update {
            it.copy(
                isMilitantUnlocked = false,
                topicMilitantsSubscribed = false,
                militantUnlockError = null
            )
        }
        memberStorage.saveMilitantUnlocked(false)
    }

    fun openAgendaFilteredByType(typeSlug: String) {
        _uiState.update {
            it.copy(
                selectedTab = CgtMainTab.AGENDA,
                selectedEventTypeSlug = typeSlug
            )
        }
    }

    fun openForm(type: ActiveFormType) {
        _uiState.update {
            it.copy(
                activeFormSheet = type,
                formSubmitState = FormSubmitUiState(),
                isFormsApiKeyConfigured = formsRepository.isApiKeyConfigured()
            )
        }
    }

    fun closeForm() {
        _uiState.update {
            it.copy(
                activeFormSheet = null,
                formSubmitState = FormSubmitUiState()
            )
        }
    }

    fun clearFormFieldError(fieldKey: String) {
        _uiState.update { state ->
            if (!state.formSubmitState.fieldErrors.containsKey(fieldKey)) {
                state
            } else {
                state.copy(
                    formSubmitState = state.formSubmitState.copy(
                        fieldErrors = state.formSubmitState.fieldErrors - fieldKey
                    )
                )
            }
        }
    }

    fun submitContactForm(request: ContactFormRequest) {
        val localErrors = mutableMapOf<String, String>()
        if (request.lastName.isBlank()) localErrors["last_name"] = "Le nom est obligatoire."
        if (request.firstName.isBlank()) localErrors["first_name"] = "Le prénom est obligatoire."
        if (!request.email.contains("@")) localErrors["email"] = "Veuillez saisir une adresse e-mail valide."
        if (request.subject.isBlank()) localErrors["subject"] = "Le sujet est obligatoire."
        if (request.message.isBlank()) localErrors["message"] = "Le message est obligatoire."
        if (!request.rgpdConsent) localErrors["rgpd_consent"] = "Votre consentement au traitement de la demande est obligatoire."

        if (localErrors.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    formSubmitState = FormSubmitUiState(
                        globalError = "Certains champs nécessitent votre attention.",
                        fieldErrors = localErrors
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(formSubmitState = FormSubmitUiState(isSubmitting = true))
        }
        viewModelScope.launch {
            val result = formsRepository.submitContact(request)
            applyFormSubmissionResult(result)
        }
    }

    fun submitAdhesionForm(request: AdhesionFormRequest) {
        val localErrors = mutableMapOf<String, String>()
        if (request.lastName.isBlank()) localErrors["last_name"] = "Le nom est obligatoire."
        if (request.firstName.isBlank()) localErrors["first_name"] = "Le prénom est obligatoire."
        if (request.addressStreet.isBlank()) localErrors["address_street"] = "L'adresse est obligatoire."
        if (request.addressZip.isBlank()) localErrors["address_zip"] = "Le code postal est obligatoire."
        if (request.addressCity.isBlank()) localErrors["address_city"] = "La commune est obligatoire."
        if (!request.email.contains("@")) localErrors["email"] = "Veuillez saisir un e-mail personnel valide."
        if (request.phone.filter { it.isDigit() }.length !in 6..15) {
            localErrors["phone"] = "Téléphone invalide (6 à 15 chiffres)."
        }
        val needsCompany = request.statusPro in setOf("salarie_prive", "fonction_publique", "etudiant_apprenti")
        if (needsCompany && request.companyName.isBlank()) {
            localErrors["company_name"] = "L'entreprise ou l'administration est obligatoire pour ce statut."
        }
        if (!request.rgpdConsent) localErrors["rgpd_consent"] = "Votre consentement est obligatoire."

        if (localErrors.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    formSubmitState = FormSubmitUiState(
                        globalError = "Certains champs nécessitent votre attention.",
                        fieldErrors = localErrors
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(formSubmitState = FormSubmitUiState(isSubmitting = true))
        }
        viewModelScope.launch {
            val result = formsRepository.submitAdhesion(request)
            applyFormSubmissionResult(result)
        }
    }

    fun submitPermanenceForm(payload: PermanenceFormPayload) {
        val localErrors = mutableMapOf<String, String>()
        if (payload.lastName.isBlank()) localErrors["last_name"] = "Le nom est obligatoire."
        if (payload.firstName.isBlank()) localErrors["first_name"] = "Le prénom est obligatoire."
        if (payload.phone.filter { it.isDigit() }.length !in 6..15) {
            localErrors["phone"] = "Téléphone invalide (6 à 15 chiffres)."
        }
        if (!payload.email.contains("@")) localErrors["email"] = "Veuillez saisir un e-mail personnel valide."
        if (payload.companyName.isBlank()) localErrors["company_name"] = "Le nom de l'entreprise ou structure est obligatoire."
        if (payload.message.isBlank()) localErrors["message"] = "Merci d'exposer brièvement votre situation."
        if (!payload.volunteerAck) localErrors["volunteer_ack"] = "Merci de confirmer avoir pris connaissance de l'encart bénévolat."
        if (!payload.rgpdConsent) localErrors["rgpd_consent"] = "Votre consentement est obligatoire."

        formsRepository.validateAttachments(payload.attachments)?.let { pjError ->
            localErrors["attachments"] = pjError
        }

        if (localErrors.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    formSubmitState = FormSubmitUiState(
                        globalError = "Certains champs nécessitent votre attention.",
                        fieldErrors = localErrors
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(formSubmitState = FormSubmitUiState(isSubmitting = true))
        }
        viewModelScope.launch {
            val result = formsRepository.submitPermanence(payload)
            applyFormSubmissionResult(result)
        }
    }

    private fun applyFormSubmissionResult(result: FormSubmissionResult) {
        _uiState.update { state ->
            val nextFormState = when (result) {
                is FormSubmissionResult.Success -> FormSubmitUiState(
                    isSubmitting = false,
                    successResponse = result.response
                )
                is FormSubmissionResult.ValidationError -> FormSubmitUiState(
                    isSubmitting = false,
                    globalError = result.message,
                    fieldErrors = result.fieldErrors
                )
                is FormSubmissionResult.ApiError -> FormSubmitUiState(
                    isSubmitting = false,
                    globalError = result.message
                )
                is FormSubmissionResult.NetworkError -> FormSubmitUiState(
                    isSubmitting = false,
                    globalError = result.message
                )
            }
            state.copy(formSubmitState = nextFormState)
        }
    }

    private fun filterCachedArticlesByCategory(
        cached: List<ArticleDto>,
        categoryId: Int?
    ): List<ArticleDto> {
        if (categoryId == null) return cached
        val filtered = cached.filter { categoryId in it.categoryIds }
        return filtered.ifEmpty { cached }
    }

    private fun filterCalendarEventsByTime(
        events: List<EventDto>,
        showPastEvents: Boolean,
        serverUtc: String
    ): List<EventDto> {
        if (showPastEvents || serverUtc.isBlank()) return events
        return events.filter { event ->
            val refUtc = event.endUtc.ifBlank { event.startUtc.ifBlank { event.dateStartIso } }
            refUtc.isBlank() || refUtc >= serverUtc
        }
    }
}

private fun defaultDemoStampsForYear(year: Int, currentMonth: Int): List<LocalStampEntity> = (1..13).map { stampNum ->
    val paid = stampNum in 1..(currentMonth - 1).coerceAtLeast(0)
    val monthStr = stampNum.coerceAtMost(12).toString().padStart(2, '0')
    LocalStampEntity(
        year = year,
        stampNumber = stampNum,
        isPaid = paid,
        paymentDate = if (paid) "05/$monthStr/$year" else "",
        amountEuros = 15.0,
        paymentMethod = PaymentMethod.PRELEVEMENT
    )
}

private fun defaultDemoArticles(): List<ArticleDto> = listOf(
    ArticleDto(
        id = 101,
        title = "Près de 150 personnes mobilisées à Foix avec les grévistes d'Ariège Assistance : un premier rapport de force payant !",
        excerpt = "Ce jeudi 5 novembre, la colère des salarié·e·s de l'aide à domicile s'est fait entendre avec force dans les rues de Foix pour nos salaires et nos conditions de travail.",
        content = "Rendez-vous sur les Allées de Villote à Foix pour porter nos cahiers revendicatifs : augmentation générale des salaires, indexation sur les prix, défense des services publics et de l'industrie ariégeoise.",
        dateIso = "2026-11-17T09:00:00+01:00",
        dateLabel = "17.11.2026",
        sector = "all",
        sectorLabel = "Grève / Manifestation",
        tractPdfUrl = "https://cgt-fha.fr/wp-content/uploads/2026/11/tract-interpro-cgt-foix-09.pdf",
        webUrl = "https://cgt-fha.fr/mobilisation-interprofessionnelle-salaires-services-publics/"
    ),
    ArticleDto(
        id = 102,
        title = "Face aux tentatives d'intimidation au CHIVA : la solidarité syndicale fait bloc !",
        excerpt = "Le syndicat CGT dénonce le manque d'effectifs chronique au Centre Hospitalier Intercommunal des Vallées de l'Ariège et appelle au renforcement immédiat des équipes.",
        content = "Les agents hospitaliers et salariés du secteur sanitaire, social et médico-social de l'Ariège tirent la sonnette d'alarme.",
        dateIso = "2026-06-15T14:30:00+02:00",
        dateLabel = "15.06.2026",
        sector = "sante_social",
        sectorLabel = "Vie syndicale",
        tractPdfUrl = "https://cgt-fha.fr/wp-content/uploads/2026/06/tract-sante-action-sociale-09.pdf",
        webUrl = "https://cgt-fha.fr/chiva-medico-social-urgence-embauches/"
    ),
    ArticleDto(
        id = 103,
        title = "Linde AMT Mercus & Industrie en Haute-Ariège : défendre nos savoir-faire, nos salaires et nos emplois",
        excerpt = "De Sabart à Tarascon-sur-Ariège jusqu'au bassin industriel de Foix, la CGT revendique de véritables augmentations générales lors des NAO.",
        content = "Les carnets de commandes sont pleins, les richesses doivent revenir aux travailleurs !",
        dateIso = "2026-06-02T10:00:00+02:00",
        dateLabel = "02.06.2026",
        sector = "industrie",
        sectorLabel = "Industrie",
        tractPdfUrl = "https://cgt-fha.fr/wp-content/uploads/2026/06/tract-industrie-metallurgie-09.pdf",
        webUrl = "https://cgt-fha.fr/industrie-haute-ariege-salaires-emplois/"
    )
)

private fun defaultDemoEvents(): List<EventDto> = listOf(
    EventDto(
        id = 201,
        title = "S'impliquer dans la CGT",
        description = "Formation syndicale d'accueil et de découverte de l'organisation syndicale à la Bourse du Travail / UL CGT de Foix.",
        dateStartIso = "2026-11-27T09:00:00+01:00",
        dateEndIso = "2026-11-27T17:00:00+01:00",
        dateLabel = "27 Novembre • 09h00 – 17h00",
        locationName = "Bourse du Travail / UL CGT Foix",
        gpsQuery = "Bourse du Travail, 09000 Foix",
        audience = "syndiques",
        monthGroupLabel = "NOVEMBRE",
        yearLabel = "2026",
        cardDate = "27 Novembre",
        timeLabel = "09h00 – 17h00",
        typeSlug = "formation-syndicale",
        typeLabel = "Formation syndicale",
        typeColorHex = 0xFF0F766E,
        audienceLabel = "Syndiqué·e·s"
    ),
    EventDto(
        id = 202,
        title = "1er décembre : nos salaires n'augmenteront qu'avec la grève et la mobilisation !",
        description = "Rassemblement unitaire et cortège interprofessionnel pour l'augmentation générale des salaires, des pensions et la défense des services publics.",
        dateStartIso = "2026-12-01T10:30:00+01:00",
        dateEndIso = "2026-12-01T17:00:00+01:00",
        dateLabel = "1 Décembre • Journée entière",
        locationName = "Allées de Villote, 09000 Foix",
        gpsQuery = "Allées de Villote, 09000 Foix",
        audience = "public",
        monthGroupLabel = "DÉCEMBRE",
        yearLabel = "2026",
        cardDate = "1 Décembre",
        timeLabel = "Journée entière",
        typeSlug = "greve-manifestation",
        typeLabel = "Grève / Manifestation",
        typeColorHex = 0xFFD20012,
        audienceLabel = "Public"
    ),
    EventDto(
        id = 203,
        title = "Élections fonction publique",
        description = "Mobilisation et campagne pour le vote CGT dans les trois versants de la Fonction publique en Haute-Ariège.",
        dateStartIso = "2026-12-03T08:00:00+01:00",
        dateEndIso = "2026-12-10T18:00:00+01:00",
        dateLabel = "3 – 10 Décembre • Journée entière",
        locationName = "Foix & Haute-Ariège",
        gpsQuery = "Foix, 09000",
        audience = "public",
        monthGroupLabel = "DÉCEMBRE",
        yearLabel = "2026",
        cardDate = "3 – 10 Décembre",
        timeLabel = "Journée entière",
        typeSlug = "congres-instance",
        typeLabel = "Congrès / Instance",
        typeColorHex = 0xFF1D4ED8,
        audienceLabel = "Public"
    ),
    EventDto(
        id = 204,
        title = "Repas de fin d'année de l'UL CGT",
        description = "Moment fraternel et convivial entre syndiqué·e·s de Foix et de la Haute-Ariège à l'Espace Sabart.",
        dateStartIso = "2026-12-19T19:00:00+01:00",
        dateEndIso = "2026-12-19T23:00:00+01:00",
        dateLabel = "19 Décembre • 19h00 – 23h00",
        locationName = "Espace Sabart, 10 Av. de l'Ayroule, 09400 Tarascon-sur-Ariège",
        gpsQuery = "Espace Sabart, 10 Avenue de l'Ayroule, 09400 Tarascon-sur-Ariège",
        audience = "syndiques",
        monthGroupLabel = "DÉCEMBRE",
        yearLabel = "2026",
        cardDate = "19 Décembre",
        timeLabel = "19h00 – 23h00",
        typeSlug = "convivialite-repas",
        typeLabel = "Convivialité / Repas",
        typeColorHex = 0xFFB45309,
        audienceLabel = "Syndiqué·e·s"
    )
)
