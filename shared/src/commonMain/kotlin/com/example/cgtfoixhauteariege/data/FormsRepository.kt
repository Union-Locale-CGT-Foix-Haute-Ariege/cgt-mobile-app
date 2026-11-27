package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.SelectedAttachment
import com.example.cgtfoixhauteariege.getFormsApiKey
import com.example.cgtfoixhauteariege.network.ALLOWED_ATTACHMENT_EXTENSIONS
import com.example.cgtfoixhauteariege.network.AdhesionFormRequest
import com.example.cgtfoixhauteariege.network.ApiConfig
import com.example.cgtfoixhauteariege.network.CgtHttpClientProvider
import com.example.cgtfoixhauteariege.network.ContactFormRequest
import com.example.cgtfoixhauteariege.network.FormErrorResponse
import com.example.cgtfoixhauteariege.network.FormSubmissionResult
import com.example.cgtfoixhauteariege.network.FormSuccessResponse
import com.example.cgtfoixhauteariege.network.MAX_ATTACHMENT_FILE_BYTES
import com.example.cgtfoixhauteariege.network.MAX_ATTACHMENT_TOTAL_BYTES
import com.example.cgtfoixhauteariege.network.MAX_PERMANENCE_ATTACHMENTS
import com.example.cgtfoixhauteariege.network.PermanenceFormPayload
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class FormsRepository(
    private val client: HttpClient = CgtHttpClientProvider.client
) {
    private val json = ApiConfig.CgtJson

    fun isApiKeyConfigured(): Boolean {
        val key = getFormsApiKey().trim()
        return key.isNotEmpty() && key != PLACEHOLDER_API_KEY
    }

    suspend fun submitContact(request: ContactFormRequest): FormSubmissionResult {
        val apiKey = resolveValidApiKeyOrNull() ?: return missingApiKeyError()
        return executeFormCall {
            val response = client.post(ApiConfig.FORMS_CONTACT) {
                header(ApiConfig.HEADER_APP_KEY, apiKey)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            parseResponse(response)
        }
    }

    suspend fun submitAdhesion(request: AdhesionFormRequest): FormSubmissionResult {
        val apiKey = resolveValidApiKeyOrNull() ?: return missingApiKeyError()
        return executeFormCall {
            val response = client.post(ApiConfig.FORMS_ADHESION) {
                header(ApiConfig.HEADER_APP_KEY, apiKey)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            parseResponse(response)
        }
    }

    suspend fun submitPermanence(payload: PermanenceFormPayload): FormSubmissionResult {
        val apiKey = resolveValidApiKeyOrNull() ?: return missingApiKeyError()

        validateAttachments(payload.attachments)?.let { errorMsg ->
            return FormSubmissionResult.ValidationError(
                message = errorMsg,
                fieldErrors = mapOf("attachments" to errorMsg)
            )
        }

        return executeFormCall {
            val response = if (payload.attachments.isEmpty()) {
                client.post(ApiConfig.FORMS_PERMANENCE) {
                    header(ApiConfig.HEADER_APP_KEY, apiKey)
                    contentType(ContentType.Application.Json)
                    setBody(payload.toJsonRequest())
                }
            } else {
                client.submitFormWithBinaryData(
                    url = ApiConfig.FORMS_PERMANENCE,
                    formData = formData {
                        append("last_name", payload.lastName)
                        append("first_name", payload.firstName)
                        append("phone", payload.phone)
                        append("email", payload.email)
                        if (payload.city.isNotBlank()) append("city", payload.city)
                        append("company_name", payload.companyName)
                        append("company_size", payload.companySize)
                        append("has_cse", payload.hasCse)
                        append("is_unionized", payload.isUnionized)
                        append("topic", payload.topic)
                        append("is_urgent", payload.isUrgent)
                        if (payload.urgentDate.isNotBlank()) append("urgent_date", payload.urgentDate)
                        append("message", payload.message)
                        append("volunteer_ack", if (payload.volunteerAck) "1" else "0")
                        append("send_copy", if (payload.sendCopy) "1" else "0")
                        append("rgpd_consent", if (payload.rgpdConsent) "1" else "0")

                        payload.attachments.forEach { file ->
                            val safeFilename = file.filename.replace("\"", "_")
                            append(
                                key = "attachments[]",
                                value = file.bytes,
                                headers = Headers.build {
                                    append(HttpHeaders.ContentType, file.mimeType)
                                    append(
                                        HttpHeaders.ContentDisposition,
                                        "filename=\"$safeFilename\""
                                    )
                                }
                            )
                        }
                    }
                ) {
                    header(ApiConfig.HEADER_APP_KEY, apiKey)
                }
            }
            parseResponse(response)
        }
    }

    fun validateAttachments(attachments: List<SelectedAttachment>): String? {
        if (attachments.size > MAX_PERMANENCE_ATTACHMENTS) {
            return "Maximum $MAX_PERMANENCE_ATTACHMENTS pièces jointes autorisées."
        }
        var totalSize = 0L
        for (file in attachments) {
            val ext = file.filename.substringAfterLast('.', "").lowercase()
            if (ext !in ALLOWED_ATTACHMENT_EXTENSIONS) {
                return "Format non autorisé pour « ${file.filename} » (autorisés : pdf, jpg, jpeg, png, docx, odt)."
            }
            if (file.sizeBytes <= 0) {
                return "Le fichier « ${file.filename} » est vide."
            }
            if (file.sizeBytes > MAX_ATTACHMENT_FILE_BYTES) {
                return "Le fichier « ${file.filename} » dépasse la limite de 3 Mo."
            }
            totalSize += file.sizeBytes
        }
        if (totalSize > MAX_ATTACHMENT_TOTAL_BYTES) {
            return "La taille cumulée des pièces jointes dépasse 10 Mo."
        }
        return null
    }

    private fun resolveValidApiKeyOrNull(): String? {
        val key = getFormsApiKey().trim()
        return if (key.isEmpty() || key == PLACEHOLDER_API_KEY) null else key
    }

    private fun missingApiKeyError(): FormSubmissionResult.ApiError =
        FormSubmissionResult.ApiError(
            statusCode = 401,
            code = "cgt_missing_app_key",
            message = "Clé API Mobile absente : ajoutez cgt.forms.apiKey dans local.properties puis relancez un build dans Android Studio."
        )

    private suspend inline fun executeFormCall(
        crossinline block: suspend () -> FormSubmissionResult
    ): FormSubmissionResult = try {
        block()
    } catch (e: Exception) {
        FormSubmissionResult.NetworkError(
            "Impossible de joindre cgt-fha.fr (${e.message ?: "connexion indisponible"}). Vérifiez votre réseau et réessayez."
        )
    }

    private suspend fun parseResponse(response: HttpResponse): FormSubmissionResult {
        val status = response.status.value
        val rawBody = response.bodyAsText()

        if (response.status.isSuccess()) {
            val parsed = runCatching { json.decodeFromString<FormSuccessResponse>(rawBody) }.getOrNull()
            return if (parsed != null) {
                FormSubmissionResult.Success(parsed)
            } else {
                FormSubmissionResult.Success(
                    FormSuccessResponse(
                        success = true,
                        message = "Votre demande a bien été transmise à l'Union Locale."
                    )
                )
            }
        }

        val errorPayload = runCatching { json.decodeFromString<FormErrorResponse>(rawBody) }.getOrNull()
        val code = errorPayload?.code.orEmpty()
        val serverMsg = errorPayload?.message.orEmpty()
        val fieldErrors = errorPayload?.data?.errors.orEmpty()

        if (status == 422 || code == "cgt_validation_error") {
            return FormSubmissionResult.ValidationError(
                message = serverMsg.ifBlank { "Certains champs nécessitent votre attention." },
                fieldErrors = fieldErrors
            )
        }

        val friendlyMessage = when {
            status == 401 || code == "cgt_invalid_app_key" ->
                "Clé API Mobile invalide ou non reconnue par le serveur (401). Vérifiez cgt.forms.apiKey dans local.properties."
            status == 413 || code == "cgt_file_too_large" || code == "cgt_total_size_exceeded" ->
                serverMsg.ifBlank { "Taille des pièces jointes trop élevée (max 3 Mo/fichier, 10 Mo total)." }
            status == 415 || code in setOf("cgt_forbidden_extension", "cgt_forbidden_mime", "cgt_invalid_file_signature") ->
                serverMsg.ifBlank { "Format de pièce jointe refusé par le serveur (autorisés : pdf, jpg, jpeg, png, docx, odt)." }
            status == 429 || code == "cgt_rate_limited" ->
                serverMsg.ifBlank { "Trop d'envois effectués depuis cette connexion. Merci de patienter avant de réessayer." }
            serverMsg.isNotBlank() -> serverMsg
            else -> "Erreur serveur HTTP $status lors de l'envoi du formulaire."
        }

        return FormSubmissionResult.ApiError(
            statusCode = status,
            code = code,
            message = friendlyMessage
        )
    }

    private companion object {
        const val PLACEHOLDER_API_KEY = "VOTRE_CLE_API_MOBILE_CGT_WP_FORMS"
    }
}
