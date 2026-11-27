package com.example.cgtfoixhauteariege.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cgtfoixhauteariege.model.ConseillerDto
import com.example.cgtfoixhauteariege.model.EmergencyStepDto
import com.example.cgtfoixhauteariege.model.SheetDto
import com.example.cgtfoixhauteariege.model.TrainingDto
import com.example.cgtfoixhauteariege.model.UlInfoDto
import com.example.cgtfoixhauteariege.shareTextContent
import com.example.cgtfoixhauteariege.theme.CgtRadius
import com.example.cgtfoixhauteariege.theme.CgtRed
import com.example.cgtfoixhauteariege.theme.CgtRedSoft
import com.example.cgtfoixhauteariege.theme.CgtStampPaidGreen

@Composable
fun UrgenceJuridiqueSheetContent(
    checklist: List<EmergencyStepDto>,
    conseillers: List<ConseillerDto>,
    ulInfo: UlInfoDto,
    onOpenPermanenceForm: () -> Unit,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = CgtRedSoft,
                shape = RoundedCornerShape(CgtRadius.Card),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = CgtRed)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Urgence employeur & Premiers réflexes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CgtRed
                )
                Text(
                    text = "Consultable 100 % hors-ligne",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        checklist.forEach { step ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = CgtRed,
                        shape = CircleShape,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = step.step.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = step.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Text(
            text = "Contacts & Conseillers du Salarié (Ariège 09)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold
        )

        conseillers.forEach { conseiller ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = conseiller.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = conseiller.role,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = conseiller.sectorOrCity,
                            style = MaterialTheme.typography.labelSmall,
                            color = CgtRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = {
                            val tel = conseiller.phone.filter { it.isDigit() || it == '+' }
                            runCatching { uriHandler.openUri("tel:$tel") }
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CgtRedSoft,
                            contentColor = CgtRed
                        ),
                        shape = RoundedCornerShape(CgtRadius.Button)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(conseiller.phone, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { runCatching { uriHandler.openUri("tel:${ulInfo.phone}") } },
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Appeler l'UL", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    onDismiss()
                    onOpenPermanenceForm()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Permanence", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun LivretDroitsSheetContent(
    sheets: List<SheetDto>,
    onDismiss: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeSheetId by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedSheet = remember(activeSheetId, sheets) {
        sheets.firstOrNull { it.id == activeSheetId }
    }

    if (selectedSheet != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = { activeSheetId = null },
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = CgtRed)
                Spacer(Modifier.width(6.dp))
                Text("Retour aux fiches « Mes Droits »", color = CgtRed, fontWeight = FontWeight.Bold)
            }

            Surface(
                color = CgtRedSoft,
                shape = RoundedCornerShape(CgtRadius.Pill)
            ) {
                Text(
                    text = selectedSheet.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = CgtRed,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = selectedSheet.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = selectedSheet.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = selectedSheet.content,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp
            )

            Button(
                onClick = {
                    shareTextContent(
                        title = selectedSheet.title,
                        text = "${selectedSheet.title}\n\n${selectedSheet.content}\n\n— Union Locale CGT Foix Haute-Ariège (https://cgt-fha.fr)"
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
                Text("Partager cette fiche à un collègue", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
        return
    }

    val filtered = remember(searchQuery, sheets) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            sheets
        } else {
            sheets.filter {
                it.title.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q) ||
                    it.content.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = CgtRedSoft,
                shape = RoundedCornerShape(CgtRadius.Card),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = CgtRed)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Livret & Fiches « Mes Droits »",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CgtRed
                )
                Text(
                    text = "Base juridique et lexique CGT 100 % hors-ligne",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Rechercher un droit (salaire, AT, CSE…)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        filtered.forEach { sheet ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CgtRadius.Card))
                    .clickable { activeSheetId = sheet.id }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sheet.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CgtRed,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = sheet.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = sheet.summary,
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

        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(CgtRadius.Button),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text("Fermer", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun EspaceMilitantSheetContent(
    isUnlocked: Boolean,
    unlockError: String?,
    templates: List<SheetDto>,
    trainings: List<TrainingDto>,
    onUnlock: (String) -> Unit,
    onClearError: () -> Unit,
    onLock: () -> Unit,
    onOpenAgendaTrainings: () -> Unit,
    onOpenContactFieldReport: () -> Unit,
    onDismiss: () -> Unit
) {
    var codeInput by rememberSaveable { mutableStateOf("") }
    var selectedTemplateId by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedTemplate = remember(selectedTemplateId, templates) {
        templates.firstOrNull { it.id == selectedTemplateId }
    }

    if (!isUnlocked) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = CgtRedSoft,
                    shape = RoundedCornerShape(CgtRadius.Card),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = CgtRed)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Espace Militant & Élu·e·s UL",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CgtRed
                    )
                    Text(
                        text = "Modèles CSE/DS, formations CFESES & alerte terrain",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = CgtRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Cet espace est mémorisé localement sur votre téléphone. Saisissez le code militant remis par l'Union Locale (ex. code UL par défaut : CGT09).",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 18.sp
                    )
                }
            }

            OutlinedTextField(
                value = codeInput,
                onValueChange = {
                    codeInput = it
                    onClearError()
                },
                label = { Text("Code Militant UL") },
                isError = !unlockError.isNullOrBlank(),
                supportingText = if (!unlockError.isNullOrBlank()) {
                    { Text(unlockError, color = CgtRed) }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(CgtRadius.Button),
                    modifier = Modifier
                        .weight(0.4f)
                        .height(46.dp)
                ) {
                    Text("Annuler", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onUnlock(codeInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                    shape = RoundedCornerShape(CgtRadius.Button),
                    modifier = Modifier
                        .weight(0.6f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Déverrouiller", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))
        }
        return
    }

    if (selectedTemplate != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = { selectedTemplateId = null },
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = CgtRed)
                Spacer(Modifier.width(6.dp))
                Text("Retour à la boîte à outils", color = CgtRed, fontWeight = FontWeight.Bold)
            }

            Text(
                text = selectedTemplate.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedTemplate.content,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Button(
                onClick = {
                    shareTextContent(
                        title = selectedTemplate.title,
                        text = selectedTemplate.content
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
                Text("Partager / Copier le modèle", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CgtStampPaidGreen)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Espace Militant déverrouillé",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            TextButton(onClick = onLock) {
                Text("Verrouiller", color = CgtRed, fontWeight = FontWeight.Bold)
            }
        }

        Text(
            text = "Modèles de courriers (CSE / DS / CFESES)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        templates.forEach { tpl ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CgtRadius.Card))
                    .clickable { selectedTemplateId = tpl.id }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tpl.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tpl.summary,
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

        Text(
            text = "Formations syndicales (CFESES)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        trainings.forEach { training ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(CgtRadius.Card),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = training.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CgtRed
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${training.dateLabel} • ${training.location}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = training.deadlineCfeses,
                        style = MaterialTheme.typography.labelSmall,
                        color = CgtStampPaidGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = training.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenAgendaTrainings()
                },
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Formations", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    onDismiss()
                    onOpenContactFieldReport()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CgtRed),
                shape = RoundedCornerShape(CgtRadius.Button),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Icon(Icons.Default.MailOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Remontée info", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}
