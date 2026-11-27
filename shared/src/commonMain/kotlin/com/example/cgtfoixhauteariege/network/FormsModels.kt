package com.example.cgtfoixhauteariege.network

import com.example.cgtfoixhauteariege.SelectedAttachment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val MAX_PERMANENCE_ATTACHMENTS = 5
const val MAX_ATTACHMENT_FILE_BYTES = 3 * 1024 * 1024
const val MAX_ATTACHMENT_TOTAL_BYTES = 10 * 1024 * 1024
val ALLOWED_ATTACHMENT_EXTENSIONS = setOf("pdf", "jpg", "jpeg", "png", "docx", "odt")

@Serializable
data class ContactFormRequest(
    @SerialName("last_name") val lastName: String,
    @SerialName("first_name") val firstName: String,
    val email: String,
    val phone: String = "",
    val subject: String,
    val message: String,
    @SerialName("send_copy") val sendCopy: Boolean = false,
    @SerialName("rgpd_consent") val rgpdConsent: Boolean
)

@Serializable
data class AdhesionFormRequest(
    @SerialName("last_name") val lastName: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("birth_date") val birthDate: String = "",
    @SerialName("address_street") val addressStreet: String,
    @SerialName("address_zip") val addressZip: String,
    @SerialName("address_city") val addressCity: String,
    val email: String,
    val phone: String,
    @SerialName("status_pro") val statusPro: String,
    @SerialName("company_name") val companyName: String = "",
    @SerialName("work_city") val workCity: String = "",
    @SerialName("job_sector") val jobSector: String = "",
    @SerialName("has_cgt_union") val hasCgtUnion: String = "ne_sais_pas",
    @SerialName("dues_mode") val duesMode: String = "salaire",
    @SerialName("monthly_net_salary") val monthlyNetSalary: Double? = null,
    @SerialName("estimated_dues") val estimatedDues: Double? = null,
    @SerialName("net_cost_after_tax") val netCostAfterTax: Double? = null,
    @SerialName("payment_mode") val paymentMode: String,
    val notes: String = "",
    @SerialName("send_copy") val sendCopy: Boolean = false,
    @SerialName("rgpd_consent") val rgpdConsent: Boolean
)

@Serializable
data class PermanenceJsonRequest(
    @SerialName("last_name") val lastName: String,
    @SerialName("first_name") val firstName: String,
    val phone: String,
    val email: String,
    val city: String = "",
    @SerialName("company_name") val companyName: String,
    @SerialName("company_size") val companySize: String,
    @SerialName("has_cse") val hasCse: String = "ne_sais_pas",
    @SerialName("is_unionized") val isUnionized: String = "non",
    val topic: String,
    @SerialName("is_urgent") val isUrgent: String = "non",
    @SerialName("urgent_date") val urgentDate: String = "",
    val message: String,
    @SerialName("volunteer_ack") val volunteerAck: Boolean,
    @SerialName("send_copy") val sendCopy: Boolean = false,
    @SerialName("rgpd_consent") val rgpdConsent: Boolean
)

data class PermanenceFormPayload(
    val lastName: String,
    val firstName: String,
    val phone: String,
    val email: String,
    val city: String = "",
    val companyName: String,
    val companySize: String,
    val hasCse: String = "ne_sais_pas",
    val isUnionized: String = "non",
    val topic: String,
    val isUrgent: String = "non",
    val urgentDate: String = "",
    val message: String,
    val volunteerAck: Boolean,
    val sendCopy: Boolean = false,
    val rgpdConsent: Boolean,
    val attachments: List<SelectedAttachment> = emptyList()
) {
    fun toJsonRequest(): PermanenceJsonRequest = PermanenceJsonRequest(
        lastName = lastName,
        firstName = firstName,
        phone = phone,
        email = email,
        city = city,
        companyName = companyName,
        companySize = companySize,
        hasCse = hasCse,
        isUnionized = isUnionized,
        topic = topic,
        isUrgent = isUrgent,
        urgentDate = urgentDate,
        message = message,
        volunteerAck = volunteerAck,
        sendCopy = sendCopy,
        rgpdConsent = rgpdConsent
    )
}

@Serializable
data class FormSuccessResponse(
    val success: Boolean = true,
    val reference: String = "",
    @SerialName("form_type") val formType: String = "",
    val source: String = "mobile_app",
    @SerialName("submission_id") val submissionId: Int = 0,
    @SerialName("mail_sent") val mailSent: Boolean = false,
    @SerialName("copy_sent") val copySent: Boolean = false,
    @SerialName("attachments_count") val attachmentsCount: Int = 0,
    @SerialName("attachment_names") val attachmentNames: List<String> = emptyList(),
    val message: String = ""
)

@Serializable
data class FormErrorDataDto(
    val status: Int = 0,
    val errors: Map<String, String> = emptyMap()
)

@Serializable
data class FormErrorResponse(
    val code: String = "",
    val message: String = "",
    val data: FormErrorDataDto? = null
)

sealed class FormSubmissionResult {
    data class Success(val response: FormSuccessResponse) : FormSubmissionResult()
    data class ValidationError(
        val message: String,
        val fieldErrors: Map<String, String>
    ) : FormSubmissionResult()

    data class ApiError(
        val statusCode: Int,
        val code: String,
        val message: String
    ) : FormSubmissionResult()

    data class NetworkError(val message: String) : FormSubmissionResult()
}

private val frDateRegex = Regex("""^(\d{2})/(\d{2})/(\d{4})$""")

/**
 * Convertit JJ/MM/AAAA vers AAAA-MM-JJ (format attendu par cgt-wp-forms) ou retourne tel quel.
 */
fun normalizeFrenchOrIsoDate(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return ""
    val match = frDateRegex.matchEntire(trimmed) ?: return trimmed
    return "${match.groupValues[3]}-${match.groupValues[2]}-${match.groupValues[1]}"
}
