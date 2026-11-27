package com.example.cgtfoixhauteariege.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Les 5 onglets principaux de la barre de navigation inférieure (Material 3 NavigationBar).
 */
enum class CgtMainTab(val title: String) {
    ACTUS("Actus"),
    AGENDA("Agenda"),
    CARNET("Ma carte"),
    UL_CONTACT("UL FHA"),
    OUTILS("Outils")
}

/**
 * Filtres par secteurs syndicaux (Onglet 1 : Actus & Luttes).
 */
enum class SectorFilter(val slug: String, val label: String) {
    ALL("all", "Toutes les luttes / Interpro"),
    SERVICES_PUBLICS("services_publics", "Services Publics"),
    INDUSTRIE("industrie", "Industrie"),
    SANTE_SOCIAL("sante_social", "Santé & Action Sociale"),
    COMMERCE_SERVICES("commerce_services", "Commerce & Services"),
    RETRAITES("retraites", "Retraités")
}

// ============================================================================
// MODÈLES 100 % LOCAUX (RGPD : JAMAIS TRANSMIS AU SERVEUR WORDPRESS)
// ============================================================================

@Serializable
enum class PaymentMethod(val label: String) {
    PRELEVEMENT("Prélèvement automatique"),
    VIREMENT("Virement"),
    CHEQUE("Chèque"),
    ESPECES("Espèces")
}

@Serializable
data class LocalMemberCardEntity(
    // Organisation & Établissement
    val unionName: String = "",
    val sectionName: String = "",
    val federation: String = "",
    val establishment: String = "",
    val establishmentPostalCode: String = "",
    val establishmentCity: String = "",
    // Coordonnées & Identité du syndiqué
    val lastName: String = "",
    val firstName: String = "",
    val birthDate: String = "",
    val address: String = "",
    val postalCode: String = "",
    val city: String = "",
    val professionalCategory: String = "",
    val membershipDate: String = "",
    // Options locales complémentaires
    val memberNumberNi: String = "",
    val photoLocalUri: String? = null,
    val monthlyContributionEuros: Double = 15.0,
    val paymentMethod: PaymentMethod = PaymentMethod.PRELEVEMENT,
    val monthlyReminderEnabled: Boolean = true,
    val reminderDayOfMonth: Int = 10
)

@Serializable
data class LocalStampEntity(
    val year: Int,
    val stampNumber: Int, // 1..12 (Janvier à Décembre)
    val isPaid: Boolean = false,
    val paymentDate: String = "", // JJ/MM/AAAA
    val amountEuros: Double = 15.0,
    val paymentMethod: PaymentMethod = PaymentMethod.PRELEVEMENT
)

/**
 * Liste officielle des organisations professionnelles de la CGT (source : https://www.cgt.fr/federations).
 */
object CgtFederations {
    val officialList: List<String> = listOf(
        "Fédération des Activités Postales et de Télécommunications (FAPT)",
        "Fédération CGT Agro-alimentaire et Forestière (FNAF)",
        "Fédération CGT du Spectacle, Audiovisuel et Action Culturelle (FNSAC)",
        "Fédération CGT des Personnels des Banques et Assurances",
        "Fédération CGT des Cheminots",
        "Fédération CGT du Commerce, Distribution, Services",
        "Fédération CGT de la Construction, Bois et Ameublement (FNSCBA)",
        "Fédération de l'Éducation, de la Recherche et de la Culture CGT (FERC)",
        "Fédération CGT de l'Équipement et Environnement",
        "Fédération CGT des Finances",
        "Fédération Nationale des Industries Chimiques CGT (FNIC)",
        "Union Syndicale de l'Intérim (USI-CGT)",
        "Syndicat National des Journalistes CGT (SNJ-CGT)",
        "Fédération CGT des Travailleurs des Industries du Livre, Papier et de la Communication (FILPAC)",
        "Fédération CGT des Syndicats Maritimes",
        "Fédération CGT des Travailleurs de la Métallurgie (FTM)",
        "Fédération CGT des Mines et de l'Énergie (FNME)",
        "Fédération CGT des Officiers de la Marine Marchande",
        "Fédération CGT des Organismes Sociaux",
        "Fédération CGT Police",
        "Fédération CGT des Ports et Docks",
        "Fédération CGT Santé et Action Sociale",
        "Fédération CGT des Services Publics (Collectivités Territoriales)",
        "Fédération CGT des Sociétés d'Étude, de Conseil et de Prévention (FSETUD)",
        "Fédération CGT Textile Habillement Cuir Blanchisserie (THCB)",
        "Fédération CGT des Transports",
        "Fédération CGT des Travailleurs de l'État (FNTE)",
        "Union Fédérale des Syndicats de l'État (UFSE)",
        "Fédération CGT des Travailleurs du Verre et de la Céramique"
    )
}

// ============================================================================
// MODÈLES UI / HORS-LIGNE TRANSITOIRES DU PROTOTYPE
// (Avant branchement Ktor des Phases 2 & 3 sur wp/v2, cgt-calendar/v1 et
// ul-cgt/v1 conformément à cgt-mobile-app/api-contract.json)
// ============================================================================

@Serializable
data class SyncManifestResponse(
    @SerialName("last_livret_update") val lastLivretUpdate: Long = 0L,
    @SerialName("last_ul_info_update") val lastUlInfoUpdate: Long = 0L,
    @SerialName("last_agenda_update") val lastAgendaUpdate: Long = 0L
)

@Serializable
data class FeedResponse(
    val page: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
    val category: String = "all",
    val articles: List<ArticleDto> = emptyList(),
    @SerialName("upcoming_events") val upcomingEvents: List<EventDto> = emptyList()
)

@Serializable
data class ArticleDto(
    val id: Int,
    val title: String,
    val excerpt: String,
    val content: String,
    @SerialName("date_iso") val dateIso: String,
    @SerialName("date_label") val dateLabel: String,
    val sector: String = "all",
    @SerialName("sector_label") val sectorLabel: String = "Toutes les luttes / Interpro",
    @SerialName("featured_image_url") val featuredImageUrl: String? = null,
    @SerialName("tract_pdf_url") val tractPdfUrl: String? = null,
    @SerialName("web_url") val webUrl: String = "",
    @SerialName("category_ids") val categoryIds: List<Int> = emptyList()
)

@Serializable
data class EventDto(
    val id: Int,
    val title: String,
    val description: String,
    @SerialName("date_start_iso") val dateStartIso: String,
    @SerialName("date_end_iso") val dateEndIso: String = "",
    @SerialName("date_label") val dateLabel: String,
    @SerialName("location_name") val locationName: String,
    @SerialName("gps_query") val gpsQuery: String,
    val audience: String = "public",
    @SerialName("month_group_label") val monthGroupLabel: String = "",
    @SerialName("year_label") val yearLabel: String = "2026",
    @SerialName("card_date") val cardDate: String = "",
    @SerialName("time_label") val timeLabel: String = "",
    @SerialName("type_slug") val typeSlug: String = "greve-manifestation",
    @SerialName("type_label") val typeLabel: String = "Grève / Manifestation",
    @SerialName("type_color_hex") val typeColorHex: Long = 0xFFD20012,
    @SerialName("audience_label") val audienceLabel: String = "Public",
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("map_url") val mapUrl: String = "",
    @SerialName("ics_url") val icsUrl: String = "",
    @SerialName("web_url") val webUrl: String = "",
    @SerialName("attachment_url") val attachmentUrl: String? = null,
    @SerialName("attachment_label") val attachmentLabel: String? = null,
    @SerialName("status_code") val statusCode: String = "scheduled",
    @SerialName("status_label") val statusLabel: String = "Maintenu",
    @SerialName("start_utc") val startUtc: String = "",
    @SerialName("end_utc") val endUtc: String = "",
    @SerialName("is_all_day") val isAllDay: Boolean = false,
    @SerialName("full_date_label") val fullDateLabel: String = "",
    @SerialName("location_address") val locationAddress: String = ""
)

@Serializable
data class LivretDataResponse(
    @SerialName("ul_info") val ulInfo: UlInfoDto = UlInfoDto(),
    @SerialName("emergency_checklist") val emergencyChecklist: List<EmergencyStepDto> = emptyList(),
    @SerialName("conseillers_salarie") val conseillersSalarie: List<ConseillerDto> = emptyList(),
    val sheets: List<SheetDto> = emptyList()
)

@Serializable
data class UlInfoDto(
    val name: String = "UL CGT Foix & Haute-Ariège",
    val address: String = "Espace Sabart, 10 Av. de l'Ayroule, 09400 Tarascon-sur-Ariège",
    @SerialName("gps_query") val gpsQuery: String = "Espace Sabart, 10 Avenue de l'Ayroule, 09400 Tarascon-sur-Ariège",
    val phone: String = "0760496469",
    @SerialName("phone_display") val phoneDisplay: String = "07 60 49 64 69",
    @SerialName("emergency_phone") val emergencyPhone: String = "0760496469",
    @SerialName("emergency_phone_display") val emergencyPhoneDisplay: String = "07 60 49 64 69",
    val email: String = "union-locale@cgt-fha.fr",
    @SerialName("permanence_email") val permanenceEmail: String = "permanence@cgt-fha.fr",
    @SerialName("opening_hours") val openingHours: List<String> = listOf(
        "Tous les mercredis : 9h-12h et 14h-17h à Foix",
        "1er et 3ème mercredi du mois : 16h-18h à Tarascon-sur-Ariège"
    ),
    @SerialName("legal_permanences") val legalPermanences: String = "Permanences : tous les mercredis 9h-12h / 14h-17h à Foix, et les 1er et 3ème mercredis du mois 16h-18h à Tarascon-sur-Ariège.",
    @SerialName("facebook_url") val facebookUrl: String = "https://www.facebook.com/profile.php?id=61552410568856"
)

@Serializable
data class EmergencyStepDto(
    val step: Int,
    val title: String,
    val detail: String
)

@Serializable
data class ConseillerDto(
    val id: String,
    val name: String,
    val role: String,
    @SerialName("sector_or_city") val sectorOrCity: String,
    val phone: String
)

@Serializable
data class SheetDto(
    val id: Int,
    val title: String,
    val category: String,
    val summary: String,
    val content: String,
    @SerialName("pdf_url") val pdfUrl: String? = null,
    val order: Int = 1,
    @SerialName("updated_at") val updatedAt: Long = 0L
)

@Serializable
data class VerifyMilitantRequest(
    val code: String
)

@Serializable
data class VerifyMilitantResponse(
    val valid: Boolean,
    val message: String = "",
    @SerialName("fcm_topic") val fcmTopic: String? = null,
    @SerialName("militant_sheets") val militantSheets: List<SheetDto> = emptyList(),
    val trainings: List<TrainingDto> = emptyList()
)

@Serializable
data class TrainingDto(
    val id: Int,
    val title: String,
    @SerialName("date_label") val dateLabel: String,
    @SerialName("deadline_cfeses") val deadlineCfeses: String,
    val location: String,
    val description: String
)

@Serializable
data class SubmitFormRequest(
    val type: String,
    val payload: Map<String, String>
)

@Serializable
data class SubmitFormResponse(
    val success: Boolean,
    val message: String
)
