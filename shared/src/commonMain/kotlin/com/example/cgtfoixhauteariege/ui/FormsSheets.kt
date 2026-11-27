package com.example.cgtfoixhauteariege.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cgtfoixhauteariege.SelectedAttachment
import com.example.cgtfoixhauteariege.launchCameraPhotoCapture
import com.example.cgtfoixhauteariege.launchDocumentPicker
import com.example.cgtfoixhauteariege.network.ALLOWED_ATTACHMENT_EXTENSIONS
import com.example.cgtfoixhauteariege.network.AdhesionFormRequest
import com.example.cgtfoixhauteariege.network.ContactFormRequest
import com.example.cgtfoixhauteariege.network.FormSuccessResponse
import com.example.cgtfoixhauteariege.network.MAX_ATTACHMENT_FILE_BYTES
import com.example.cgtfoixhauteariege.network.MAX_ATTACHMENT_TOTAL_BYTES
import com.example.cgtfoixhauteariege.network.MAX_PERMANENCE_ATTACHMENTS
import com.example.cgtfoixhauteariege.network.PermanenceFormPayload
import com.example.cgtfoixhauteariege.network.normalizeFrenchOrIsoDate
import com.example.cgtfoixhauteariege.theme.CgtRadius
import com.example.cgtfoixhauteariege.theme.CgtRed
import com.example.cgtfoixhauteariege.theme.CgtRedSoft
import com.example.cgtfoixhauteariege.theme.CgtStampDueOrange
import com.example.cgtfoixhauteariege.theme.CgtStampPaidGreen
import com.example.cgtfoixhauteariege.viewmodel.FormSubmitUiState
import kotlin.math.roundToInt

private data class FormOption(val code: String, val label: String)

private val adhesionStatusOptions = listOf(
    FormOption("salarie_prive", "Salarié·e du privé"),
    FormOption("fonction_publique", "Agent·e de la fonction publique"),
    FormOption("prive_emploi", "Privé·e d'emploi"),
    FormOption("retraite", "Retraité·e"),
    FormOption("etudiant_apprenti", "Étudiant·e / Apprenti·e")
)

private val yesNoUnknownOptions = listOf(
    FormOption("oui", "Oui"),
    FormOption("non", "Non"),
    FormOption("ne_sais_pas", "Je ne sais pas")
)

private val yesNoOptions = listOf(
    FormOption("oui", "Oui"),
    FormOption("non", "Non")
)

private val duesModeOptions = listOf(
    FormOption("salaire", "Calcul à 1 % du salaire net"),
    FormOption("bareme_reduit", "Barème réduit (privé d'emploi / retraité / étudiant)")
)

private val paymentModeOptions = listOf(
    FormOption("virement", "Virement bancaire"),
    FormOption("cheque", "Chèque"),
    FormOption("especes", "Espèces")
)

private val companySizeOptions = listOf(
    FormOption("tpe_moins_11", "TPE (moins de 11 salarié·e·s)"),
    FormOption("pme_11_49", "PME (11 à 49 salarié·e·s)"),
    FormOption("etab_50_plus", "Établissement de 50 salarié·e·s et +"),
    FormOption("fonction_publique", "Fonction publique / Secteur public")
)

private val permanenceTopicOptions = listOf(
    FormOption("licenciement_convocation", "Licenciement / Convocation entretien préalable"),
    FormOption("salaire_primes", "Salaires, heures sup. ou primes impayées"),
    FormOption("conditions_harcelement", "Conditions de travail / Harcèlement"),
    FormOption("accident_maladie", "Accident du travail / Maladie / Inaptitude"),
    FormOption("contrat_rupture", "Contrat de travail / Rupture conventionnelle"),
    FormOption("creation_syndicat_cse", "Créer un syndicat / Élections CSE"),
    FormOption("autre", "Autre question juridique ou syndicale")
)

@Composable
fun ContactFormSheetContent(
    submitState: FormSubmitUiState,
    isApiKeyConfigured: Boolean,
    onClearFieldError: (String) -> Unit,
    onSubmit: (ContactFormRequest) -> Unit,
    onDismiss: () -> Unit
) {
    val success = submitState.successResponse
    if (success != null) {
        FormResultSuccessView(
            title = "Message envoyé à l'UL CGT",
            response = success,
            onClose = onDismiss
        )
        return
    }

    var lastName by rememberSaveable { mutableStateOf("") }
    var firstName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var sendCopy by rememberSaveable { mutableStateOf(false) }
    var rgpdConsent by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FormSheetHeader(
            icon = Icons.Default.MailOutline,
            title = "Contacter l'Union Locale",
            subtitle = "Une question, une information ou une lutte dans votre entreprise"
        )

        if (!isApiKeyConfigured) {
            FormMissingKeyWarningBanner()
        }
        submitState.globalError?.let { FormGlobalErrorBanner(it) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormFieldInput(
                value = lastName,
                onValueChange = { lastName = it; onClearFieldError("last_name") },
                label = "Nom *",
                errorText = submitState.fieldErrors["last_name"],
                modifier = Modifier.weight(1f)
            )
            FormFieldInput(
                value = firstName,
                onValueChange = { firstName = it; onClearFieldError("first_name") },
                label = "Prénom *",
                errorText = submitState.fieldErrors["first_name"],
                modifier = Modifier.weight(1f)
            )
        }

        FormFieldInput(
            value = email,
            onValueChange = { email = it; onClearFieldError("email") },
            label = "E-mail *",
            keyboardType = KeyboardType.Email,
            errorText = submitState.fieldErrors["email"]
        )

        FormFieldInput(
            value = phone,
            onValueChange = { phone = it; onClearFieldError("phone") },
            label = "Téléphone (optionnel)",
            keyboardType = KeyboardType.Phone,
            errorText = submitState.fieldErrors["phone"]
        )

        FormFieldInput(
            value = subject,
            onValueChange = { subject = it; onClearFieldError("subject") },
            label = "Objet du message *",
            errorText = submitState.fieldErrors["subject"]
        )

        FormFieldInput(
            value = message,
            onValueChange = { message = it; onClearFieldError("message") },
            label = "Votre message *",
            singleLine = false,
            minLines = 4,
            errorText = submitState.fieldErrors["message"]
        )

        FormCheckboxRow(
            checked = sendCopy,
            onCheckedChange = { sendCopy = it },
            label = "Recevoir une copie de ma demande par e-mail"
        )

        FormCheckboxRow(
            checked = rgpdConsent,
            onCheckedChange = {
                rgpdConsent = it
                onClearFieldError("rgpd_consent")
            },
            label = "J'accepte que mes coordonnées soient utilisées par l'UL CGT Foix Haute-Ariège pour répondre à ma demande (RGPD). *",
            errorText = submitState.fieldErrors["rgpd_consent"]
        )

        FormActionButtonsRow(
            isSubmitting = submitState.isSubmitting,
            submitLabel = "Envoyer le message",
            onCancel = onDismiss,
            onSubmit = {
                onSubmit(
                    ContactFormRequest(
                        lastName = lastName.trim(),
                        firstName = firstName.trim(),
                        email = email.trim(),
                        phone = phone.trim(),
                        subject = subject.trim(),
                        message = message.trim(),
                        sendCopy = sendCopy,
                        rgpdConsent = rgpdConsent
                    )
                )
            }
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun AdhesionFormSheetContent(
    submitState: FormSubmitUiState,
    isApiKeyConfigured: Boolean,
    onClearFieldError: (String) -> Unit,
    onSubmit: (AdhesionFormRequest) -> Unit,
    onDismiss: () -> Unit
) {
    val success = submitState.successResponse
    if (success != null) {
        FormResultSuccessView(
            title = "Demande d'adhésion transmise",
            response = success,
            onClose = onDismiss
        )
        return
    }

    var lastName by rememberSaveable { mutableStateOf("") }
    var firstName by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var addressStreet by rememberSaveable { mutableStateOf("") }
    var addressZip by rememberSaveable { mutableStateOf("") }
    var addressCity by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var statusPro by rememberSaveable { mutableStateOf("salarie_prive") }
    var companyName by rememberSaveable { mutableStateOf("") }
    var workCity by rememberSaveable { mutableStateOf("") }
    var jobSector by rememberSaveable { mutableStateOf("") }
    var hasCgtUnion by rememberSaveable { mutableStateOf("ne_sais_pas") }
    var duesMode by rememberSaveable { mutableStateOf("salaire") }
    var monthlySalaryText by rememberSaveable { mutableStateOf("") }
    var reducedDuesText by rememberSaveable { mutableStateOf("5") }
    var paymentMode by rememberSaveable { mutableStateOf("virement") }
    var notes by rememberSaveable { mutableStateOf("") }
    var sendCopy by rememberSaveable { mutableStateOf(false) }
    var rgpdConsent by rememberSaveable { mutableStateOf(false) }

    val companyRequired = statusPro in setOf("salarie_prive", "fonction_publique", "etudiant_apprenti")
    val parsedSalary = monthlySalaryText.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 }
    val parsedReduced = reducedDuesText.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 }

    val estimatedDues = remember(duesMode, parsedSalary, parsedReduced) {
        when (duesMode) {
            "salaire" -> parsedSalary?.let { ((it * 0.01) * 100.0).roundToInt() / 100.0 }
            else -> parsedReduced?.let { (it * 100.0).roundToInt() / 100.0 }
        }
    }
    val netCostAfterTax = remember(estimatedDues) {
        estimatedDues?.let { ((it * 0.34) * 100.0).roundToInt() / 100.0 }
    }
    val taxCredit = remember(estimatedDues, netCostAfterTax) {
        if (estimatedDues != null && netCostAfterTax != null) {
            ((estimatedDues - netCostAfterTax) * 100.0).roundToInt() / 100.0
        } else {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FormSheetHeader(
            icon = Icons.Default.PersonAdd,
            title = "Je souhaite me syndiquer",
            subtitle = "Pré-adhésion sécurisée à la CGT en Foix & Haute-Ariège"
        )

        if (!isApiKeyConfigured) {
            FormMissingKeyWarningBanner()
        }
        submitState.globalError?.let { FormGlobalErrorBanner(it) }

        FormSectionTitle("1. Identité & Coordonnées")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormFieldInput(
                value = lastName,
                onValueChange = { lastName = it; onClearFieldError("last_name") },
                label = "Nom *",
                errorText = submitState.fieldErrors["last_name"],
                modifier = Modifier.weight(1f)
            )
            FormFieldInput(
                value = firstName,
                onValueChange = { firstName = it; onClearFieldError("first_name") },
                label = "Prénom *",
                errorText = submitState.fieldErrors["first_name"],
                modifier = Modifier.weight(1f)
            )
        }

        FormFieldInput(
            value = birthDate,
            onValueChange = { birthDate = it; onClearFieldError("birth_date") },
            label = "Date de naissance (JJ/MM/AAAA ou AAAA-MM-JJ)",
            errorText = submitState.fieldErrors["birth_date"]
        )

        FormFieldInput(
            value = addressStreet,
            onValueChange = { addressStreet = it; onClearFieldError("address_street") },
            label = "Adresse postale (rue) *",
            errorText = submitState.fieldErrors["address_street"]
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormFieldInput(
                value = addressZip,
                onValueChange = { addressZip = it; onClearFieldError("address_zip") },
                label = "Code postal *",
                errorText = submitState.fieldErrors["address_zip"],
                modifier = Modifier.weight(0.38f)
            )
            FormFieldInput(
                value = addressCity,
                onValueChange = { addressCity = it; onClearFieldError("address_city") },
                label = "Commune *",
                errorText = submitState.fieldErrors["address_city"],
                modifier = Modifier.weight(0.62f)
            )
        }

        FormFieldInput(
            value = email,
            onValueChange = { email = it; onClearFieldError("email") },
            label = "E-mail personnel *",
            keyboardType = KeyboardType.Email,
            errorText = submitState.fieldErrors["email"]
        )

        FormFieldInput(
            value = phone,
            onValueChange = { phone = it; onClearFieldError("phone") },
            label = "Téléphone *",
            keyboardType = KeyboardType.Phone,
            errorText = submitState.fieldErrors["phone"]
        )

        FormSectionTitle("2. Situation professionnelle")

        FormDropdownField(
            label = "Statut professionnel *",
            options = adhesionStatusOptions,
            selectedCode = statusPro,
            onSelectCode = {
                statusPro = it
                onClearFieldError("status_pro")
                onClearFieldError("company_name")
            },
            errorText = submitState.fieldErrors["status_pro"]
        )

        FormFieldInput(
            value = companyName,
            onValueChange = { companyName = it; onClearFieldError("company_name") },
            label = if (companyRequired) "Entreprise / Administration *" else "Entreprise / Administration (optionnel)",
            errorText = submitState.fieldErrors["company_name"]
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormFieldInput(
                value = workCity,
                onValueChange = { workCity = it; onClearFieldError("work_city") },
                label = "Commune de travail",
                errorText = submitState.fieldErrors["work_city"],
                modifier = Modifier.weight(1f)
            )
            FormFieldInput(
                value = jobSector,
                onValueChange = { jobSector = it; onClearFieldError("job_sector") },
                label = "Métier / Secteur",
                errorText = submitState.fieldErrors["job_sector"],
                modifier = Modifier.weight(1f)
            )
        }

        FormDropdownField(
            label = "Un syndicat CGT existe-t-il déjà dans votre entreprise ?",
            options = yesNoUnknownOptions,
            selectedCode = hasCgtUnion,
            onSelectCode = { hasCgtUnion = it; onClearFieldError("has_cgt_union") },
            errorText = submitState.fieldErrors["has_cgt_union"]
        )

        FormSectionTitle("3. Simulateur de cotisation (1 % / Crédit d'impôt 66 %)")

        FormDropdownField(
            label = "Base de calcul indicative",
            options = duesModeOptions,
            selectedCode = duesMode,
            onSelectCode = { duesMode = it; onClearFieldError("dues_mode") },
            errorText = submitState.fieldErrors["dues_mode"]
        )

        if (duesMode == "salaire") {
            FormFieldInput(
                value = monthlySalaryText,
                onValueChange = { monthlySalaryText = it; onClearFieldError("monthly_net_salary") },
                label = "Salaire net mensuel indicatif (€)",
                keyboardType = KeyboardType.Decimal,
                errorText = submitState.fieldErrors["monthly_net_salary"]
            )
        } else {
            FormFieldInput(
                value = reducedDuesText,
                onValueChange = { reducedDuesText = it; onClearFieldError("estimated_dues") },
                label = "Cotisation barème réduit indicative (€/mois)",
                keyboardType = KeyboardType.Decimal,
                errorText = submitState.fieldErrors["estimated_dues"]
            )
        }

        Surface(
            color = CgtStampPaidGreen.copy(alpha = 0.08f),
            shape = RoundedCornerShape(CgtRadius.Card),
            border = BorderStroke(1.dp, CgtStampPaidGreen.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Cotisation (1 %)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = estimatedDues?.let { "${formatFormEuros(it)} / mois" } ?: "—",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Crédit impôt 66 %", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = taxCredit?.let { "- ${formatFormEuros(it)}" } ?: "—",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CgtStampPaidGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Coût réel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = netCostAfterTax?.let { "${formatFormEuros(it)} / mois" } ?: "—",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CgtRed
                    )
                }
            }
        }

        FormDropdownField(
            label = "Mode de règlement souhaité *",
            options = paymentModeOptions,
            selectedCode = paymentMode,
            onSelectCode = { paymentMode = it; onClearFieldError("payment_mode") },
            errorText = submitState.fieldErrors["payment_mode"]
        )

        FormInfoBanner(
            icon = Icons.Default.Lock,
            tint = CgtStampPaidGreen,
            text = "Zéro donnée bancaire : aucun IBAN ni autorisation de prélèvement n'est collecté dans ce formulaire."
        )

        FormFieldInput(
            value = notes,
            onValueChange = { notes = it; onClearFieldError("notes") },
            label = "Précisions complémentaires (optionnel)",
            singleLine = false,
            minLines = 2,
            errorText = submitState.fieldErrors["notes"]
        )

        FormCheckboxRow(
            checked = sendCopy,
            onCheckedChange = { sendCopy = it },
            label = "Recevoir une copie de ma demande par e-mail"
        )

        FormCheckboxRow(
            checked = rgpdConsent,
            onCheckedChange = {
                rgpdConsent = it
                onClearFieldError("rgpd_consent")
            },
            label = "J'accepte que mes informations soient traitées confidentiellement par l'UL CGT Foix Haute-Ariège pour finaliser mon adhésion (RGPD). *",
            errorText = submitState.fieldErrors["rgpd_consent"]
        )

        FormActionButtonsRow(
            isSubmitting = submitState.isSubmitting,
            submitLabel = "Transmettre ma pré-adhésion",
            onCancel = onDismiss,
            onSubmit = {
                onSubmit(
                    AdhesionFormRequest(
                        lastName = lastName.trim(),
                        firstName = firstName.trim(),
                        birthDate = normalizeFrenchOrIsoDate(birthDate),
                        addressStreet = addressStreet.trim(),
                        addressZip = addressZip.trim(),
                        addressCity = addressCity.trim(),
                        email = email.trim(),
                        phone = phone.trim(),
                        statusPro = statusPro,
                        companyName = companyName.trim(),
                        workCity = workCity.trim(),
                        jobSector = jobSector.trim(),
                        hasCgtUnion = hasCgtUnion,
                        duesMode = duesMode,
                        monthlyNetSalary = if (duesMode == "salaire") parsedSalary else null,
                        estimatedDues = estimatedDues,
                        netCostAfterTax = netCostAfterTax,
                        paymentMode = paymentMode,
                        notes = notes.trim(),
                        sendCopy = sendCopy,
                        rgpdConsent = rgpdConsent
                    )
                )
            }
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PermanenceFormSheetContent(
    submitState: FormSubmitUiState,
    isApiKeyConfigured: Boolean,
    onClearFieldError: (String) -> Unit,
    onSubmit: (PermanenceFormPayload) -> Unit,
    onDismiss: () -> Unit
) {
    val success = submitState.successResponse
    if (success != null) {
        FormResultSuccessView(
            title = "Demande de permanence envoyée",
            response = success,
            onClose = onDismiss
        )
        return
    }

    var lastName by rememberSaveable { mutableStateOf("") }
    var firstName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var companyName by rememberSaveable { mutableStateOf("") }
    var companySize by rememberSaveable { mutableStateOf("tpe_moins_11") }
    var hasCse by rememberSaveable { mutableStateOf("ne_sais_pas") }
    var isUnionized by rememberSaveable { mutableStateOf("non") }
    var topic by rememberSaveable { mutableStateOf("licenciement_convocation") }
    var isUrgent by rememberSaveable { mutableStateOf("non") }
    var urgentDate by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var volunteerAck by rememberSaveable { mutableStateOf(false) }
    var sendCopy by rememberSaveable { mutableStateOf(false) }
    var rgpdConsent by rememberSaveable { mutableStateOf(false) }

    var attachments by remember { mutableStateOf<List<SelectedAttachment>>(emptyList()) }
    var localAttachmentWarning by remember { mutableStateOf<String?>(null) }

    val totalBytes = remember(attachments) { attachments.sumOf { it.sizeBytes.toLong() } }

    fun addSelectedAttachments(incoming: List<SelectedAttachment>, pickerMsg: String?) {
        val current = attachments.toMutableList()
        val warnings = mutableListOf<String>()
        if (!pickerMsg.isNullOrBlank()) warnings.add(pickerMsg)

        for (file in incoming) {
            if (current.size >= MAX_PERMANENCE_ATTACHMENTS) {
                warnings.add("Maximum $MAX_PERMANENCE_ATTACHMENTS fichiers atteint.")
                break
            }
            val ext = file.filename.substringAfterLast('.', "").lowercase()
            if (ext !in ALLOWED_ATTACHMENT_EXTENSIONS) {
                warnings.add("${file.filename} : format non autorisé.")
                continue
            }
            if (file.sizeBytes <= 0 || file.sizeBytes > MAX_ATTACHMENT_FILE_BYTES) {
                warnings.add("${file.filename} : dépasse 3 Mo.")
                continue
            }
            val nextTotal = current.sumOf { it.sizeBytes.toLong() } + file.sizeBytes
            if (nextTotal > MAX_ATTACHMENT_TOTAL_BYTES) {
                warnings.add("${file.filename} : dépasse le total de 10 Mo.")
                continue
            }
            current.add(file)
        }
        attachments = current
        localAttachmentWarning = warnings.joinToString(" ").ifBlank { null }
        onClearFieldError("attachments")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FormSheetHeader(
            icon = Icons.Default.Shield,
            title = "Demande de permanence juridique",
            subtitle = "Défense des salarié·e·s — Foix & Haute-Ariège"
        )

        // Encart Confidentialité obligatoire
        FormInfoBanner(
            icon = Icons.Default.Lock,
            tint = CgtStampPaidGreen,
            text = "Confidentialité garantie : votre demande est strictement confidentielle vis-à-vis de votre employeur. Utilisez de préférence une adresse e-mail et un téléphone personnels."
        )

        if (!isApiKeyConfigured) {
            FormMissingKeyWarningBanner()
        }
        submitState.globalError?.let { FormGlobalErrorBanner(it) }

        FormSectionTitle("1. Vos coordonnées personnelles")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormFieldInput(
                value = lastName,
                onValueChange = { lastName = it; onClearFieldError("last_name") },
                label = "Nom *",
                errorText = submitState.fieldErrors["last_name"],
                modifier = Modifier.weight(1f)
            )
            FormFieldInput(
                value = firstName,
                onValueChange = { firstName = it; onClearFieldError("first_name") },
                label = "Prénom *",
                errorText = submitState.fieldErrors["first_name"],
                modifier = Modifier.weight(1f)
            )
        }

        FormFieldInput(
            value = phone,
            onValueChange = { phone = it; onClearFieldError("phone") },
            label = "Téléphone personnel *",
            keyboardType = KeyboardType.Phone,
            errorText = submitState.fieldErrors["phone"]
        )

        FormFieldInput(
            value = email,
            onValueChange = { email = it; onClearFieldError("email") },
            label = "E-mail personnel *",
            keyboardType = KeyboardType.Email,
            errorText = submitState.fieldErrors["email"]
        )

        FormFieldInput(
            value = city,
            onValueChange = { city = it; onClearFieldError("city") },
            label = "Commune de résidence (optionnel)",
            errorText = submitState.fieldErrors["city"]
        )

        FormSectionTitle("2. Entreprise & Situation")

        FormFieldInput(
            value = companyName,
            onValueChange = { companyName = it; onClearFieldError("company_name") },
            label = "Entreprise / Administration *",
            errorText = submitState.fieldErrors["company_name"]
        )

        FormDropdownField(
            label = "Taille de l'entreprise *",
            options = companySizeOptions,
            selectedCode = companySize,
            onSelectCode = { companySize = it; onClearFieldError("company_size") },
            errorText = submitState.fieldErrors["company_size"]
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormDropdownField(
                label = "CSE présent ?",
                options = yesNoUnknownOptions,
                selectedCode = hasCse,
                onSelectCode = { hasCse = it; onClearFieldError("has_cse") },
                errorText = submitState.fieldErrors["has_cse"],
                modifier = Modifier.weight(1f)
            )
            FormDropdownField(
                label = "Syndiqué·e CGT ?",
                options = yesNoOptions,
                selectedCode = isUnionized,
                onSelectCode = { isUnionized = it; onClearFieldError("is_unionized") },
                errorText = submitState.fieldErrors["is_unionized"],
                modifier = Modifier.weight(1f)
            )
        }

        FormDropdownField(
            label = "Motif principal *",
            options = permanenceTopicOptions,
            selectedCode = topic,
            onSelectCode = { topic = it; onClearFieldError("topic") },
            errorText = submitState.fieldErrors["topic"]
        )

        FormDropdownField(
            label = "Situation urgente (convocation / délai proche) ?",
            options = yesNoOptions,
            selectedCode = isUrgent,
            onSelectCode = { isUrgent = it; onClearFieldError("is_urgent") },
            errorText = submitState.fieldErrors["is_urgent"]
        )

        if (isUrgent == "oui") {
            FormFieldInput(
                value = urgentDate,
                onValueChange = { urgentDate = it; onClearFieldError("urgent_date") },
                label = "Date de l'échéance / convocation (JJ/MM/AAAA)",
                errorText = submitState.fieldErrors["urgent_date"]
            )
        }

        FormFieldInput(
            value = message,
            onValueChange = { message = it; onClearFieldError("message") },
            label = "Exposé précis de votre situation *",
            singleLine = false,
            minLines = 4,
            errorText = submitState.fieldErrors["message"]
        )

        FormSectionTitle("3. Pièces jointes (optionnel — max 5 fichiers, 3 Mo/u, 10 Mo total)")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    launchCameraPhotoCapture { photo, err ->
                        if (photo != null) {
                            addSelectedAttachments(listOf(photo), err)
                        } else if (!err.isNullOrBlank()) {
                            localAttachmentWarning = err
                        }
                    }
                },
                enabled = attachments.size < MAX_PERMANENCE_ATTACHMENTS && !submitState.isSubmitting,
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Photo", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = {
                    launchDocumentPicker { picked, err ->
                        addSelectedAttachments(picked, err)
                    }
                },
                enabled = attachments.size < MAX_PERMANENCE_ATTACHMENTS && !submitState.isSubmitting,
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("PDF / Fichier", fontWeight = FontWeight.SemiBold)
            }
        }

        Text(
            text = "${attachments.size}/$MAX_PERMANENCE_ATTACHMENTS fichier(s) • ${formatByteSize(totalBytes)} / 10 Mo (pdf, jpg, png, docx, odt)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val attachmentError = submitState.fieldErrors["attachments"] ?: localAttachmentWarning
        if (!attachmentError.isNullOrBlank()) {
            Text(
                text = attachmentError,
                style = MaterialTheme.typography.labelSmall,
                color = CgtRed,
                fontWeight = FontWeight.SemiBold
            )
        }

        attachments.forEach { file ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Button),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = null,
                        tint = CgtRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.filename,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = formatByteSize(file.sizeBytes.toLong()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            attachments = attachments.filterNot { it.id == file.id }
                            localAttachmentWarning = null
                            onClearFieldError("attachments")
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Retirer la pièce jointe",
                            tint = CgtRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Encart Bénévoles & Cotisations obligatoire
        FormInfoBanner(
            icon = Icons.Default.Info,
            tint = CgtRed,
            text = "Bénévoles & Cotisations : nos permanences juridiques sont assurées bénévolement par des militant·e·s grâce aux cotisations des syndiqué·e·s CGT. Pour un suivi dans la durée, la syndicalisation fait la force du collectif."
        )

        FormCheckboxRow(
            checked = volunteerAck,
            onCheckedChange = {
                volunteerAck = it
                onClearFieldError("volunteer_ack")
            },
            label = "J'ai bien pris connaissance que l'accueil est assuré par des militant·e·s bénévoles. *",
            errorText = submitState.fieldErrors["volunteer_ack"]
        )

        FormCheckboxRow(
            checked = sendCopy,
            onCheckedChange = { sendCopy = it },
            label = "Recevoir une copie texte par e-mail (les pièces jointes ne sont jamais renvoyées par sécurité)"
        )

        FormCheckboxRow(
            checked = rgpdConsent,
            onCheckedChange = {
                rgpdConsent = it
                onClearFieldError("rgpd_consent")
            },
            label = "J'accepte le traitement confidentiel de ma demande par l'UL CGT Foix Haute-Ariège (RGPD). *",
            errorText = submitState.fieldErrors["rgpd_consent"]
        )

        FormActionButtonsRow(
            isSubmitting = submitState.isSubmitting,
            submitLabel = "Envoyer la demande",
            onCancel = onDismiss,
            onSubmit = {
                onSubmit(
                    PermanenceFormPayload(
                        lastName = lastName.trim(),
                        firstName = firstName.trim(),
                        phone = phone.trim(),
                        email = email.trim(),
                        city = city.trim(),
                        companyName = companyName.trim(),
                        companySize = companySize,
                        hasCse = hasCse,
                        isUnionized = isUnionized,
                        topic = topic,
                        isUrgent = isUrgent,
                        urgentDate = if (isUrgent == "oui") normalizeFrenchOrIsoDate(urgentDate) else "",
                        message = message.trim(),
                        volunteerAck = volunteerAck,
                        sendCopy = sendCopy,
                        rgpdConsent = rgpdConsent,
                        attachments = attachments
                    )
                )
            }
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun FormSheetHeader(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = CgtRedSoft,
            shape = RoundedCornerShape(CgtRadius.Card),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = CgtRed, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = CgtRed
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FormSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun FormFieldInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        isError = !errorText.isNullOrBlank(),
        supportingText = if (!errorText.isNullOrBlank()) {
            { Text(text = errorText, color = CgtRed) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormDropdownField(
    label: String,
    options: List<FormOption>,
    selectedCode: String,
    onSelectCode: (String) -> Unit,
    errorText: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.code == selectedCode }?.label ?: selectedCode

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = !errorText.isNullOrBlank(),
            supportingText = if (!errorText.isNullOrBlank()) {
                { Text(text = errorText, color = CgtRed) }
            } else {
                null
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            fontWeight = if (option.code == selectedCode) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelectCode(option.code)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun FormCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    errorText: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = CgtRed)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall,
                color = CgtRed,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

@Composable
private fun FormInfoBanner(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Surface(
        color = tint.copy(alpha = 0.08f),
        shape = RoundedCornerShape(CgtRadius.Card),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun FormGlobalErrorBanner(message: String) {
    Surface(
        color = CgtRedSoft,
        shape = RoundedCornerShape(CgtRadius.Button),
        border = BorderStroke(1.dp, CgtRed.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = CgtRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = CgtRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FormMissingKeyWarningBanner() {
    FormInfoBanner(
        icon = Icons.Default.Warning,
        tint = CgtStampDueOrange,
        text = "Clé API Mobile non configurée : renseignez cgt.forms.apiKey dans local.properties puis relancez un build pour activer l'envoi vers cgt-fha.fr."
    )
}

@Composable
private fun FormActionButtonsRow(
    isSubmitting: Boolean,
    submitLabel: String,
    onCancel: () -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onCancel,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(CgtRadius.Button),
            modifier = Modifier
                .weight(0.38f)
                .height(48.dp)
        ) {
            Text("Annuler", fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = onSubmit,
            enabled = !isSubmitting,
            colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
            shape = RoundedCornerShape(CgtRadius.Button),
            modifier = Modifier
                .weight(0.62f)
                .height(48.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Envoi en cours…", fontWeight = FontWeight.Bold)
            } else {
                Text(submitLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FormResultSuccessView(
    title: String,
    response: FormSuccessResponse,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = CgtStampPaidGreen.copy(alpha = 0.14f),
            shape = RoundedCornerShape(CgtRadius.Pill),
            modifier = Modifier.size(60.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = CgtStampPaidGreen,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )

        if (response.reference.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Button),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = "Référence : ${response.reference}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (response.message.isNotBlank()) {
            Text(
                text = response.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (response.copySent || response.attachmentsCount > 0) {
            val details = buildList {
                if (response.copySent) add("Copie envoyée sur votre e-mail")
                if (response.attachmentsCount > 0) {
                    add("${response.attachmentsCount} pièce(s) jointe(s) transmise(s)")
                }
            }.joinToString(" • ")
            Text(
                text = details,
                style = MaterialTheme.typography.labelMedium,
                color = CgtStampPaidGreen,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
            shape = RoundedCornerShape(CgtRadius.Button),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Fermer", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
    }
}

private fun formatFormEuros(amount: Double): String {
    val cents = (amount * 100.0).roundToInt()
    val whole = cents / 100
    val frac = kotlin.math.abs(cents % 100).toString().padStart(2, '0')
    return "$whole,$frac €"
}

private fun formatByteSize(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> {
        val tenths = ((bytes * 10.0) / (1024.0 * 1024.0)).roundToInt()
        "${tenths / 10},${tenths % 10} Mo"
    }
    bytes >= 1024 -> "${(bytes / 1024).coerceAtLeast(1)} Ko"
    else -> "$bytes o"
}
