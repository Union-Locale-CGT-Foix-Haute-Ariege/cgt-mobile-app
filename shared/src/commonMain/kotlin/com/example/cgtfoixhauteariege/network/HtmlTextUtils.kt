package com.example.cgtfoixhauteariege.network

private val namedHtmlEntities = mapOf(
    "amp" to "&",
    "lt" to "<",
    "gt" to ">",
    "quot" to "\"",
    "apos" to "'",
    "nbsp" to " ",
    "rsquo" to "’",
    "lsquo" to "‘",
    "ldquo" to "“",
    "rdquo" to "”",
    "laquo" to "«",
    "raquo" to "»",
    "hellip" to "…",
    "ndash" to "–",
    "mdash" to "—",
    "euro" to "€",
    "deg" to "°",
    "middot" to "·",
    "bull" to "•",
    "copy" to "©",
    "eacute" to "é",
    "egrave" to "è",
    "ecirc" to "ê",
    "euml" to "ë",
    "agrave" to "à",
    "acirc" to "â",
    "auml" to "ä",
    "ccedil" to "ç",
    "ugrave" to "ù",
    "ucirc" to "û",
    "uuml" to "ü",
    "ocirc" to "ô",
    "ouml" to "ö",
    "icirc" to "î",
    "iuml" to "ï",
    "oelig" to "œ",
    "Eacute" to "É",
    "Egrave" to "È",
    "Ecirc" to "Ê",
    "Agrave" to "À",
    "Acirc" to "Â",
    "Ccedil" to "Ç",
    "Ugrave" to "Ù",
    "Ucirc" to "Û",
    "Ocirc" to "Ô",
    "Icirc" to "Î",
    "OElig" to "Œ"
)

private val numericEntityRegex = Regex("""&#(x?[0-9a-fA-F]+);""")
private val namedEntityRegex = Regex("""&([a-zA-Z]+);""")
private val scriptStyleRegex = Regex("""<(script|style)[^>]*>[\s\S]*?</\1>""", RegexOption.IGNORE_CASE)
private val breakTagRegex = Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE)
private val blockEndRegex = Regex("""</(p|div|h[1-6]|blockquote|section|article|tr)>""", RegexOption.IGNORE_CASE)
private val listItemStartRegex = Regex("""<li[^>]*>""", RegexOption.IGNORE_CASE)
private val listItemEndRegex = Regex("""</li>""", RegexOption.IGNORE_CASE)
private val anyTagRegex = Regex("""<[^>]+>""")
private val multiSpaceRegex = Regex("""[ \t\u00A0]+""")
private val multiNewlineRegex = Regex("""\n{3,}""")
private val pdfHrefRegex = Regex("""href\s*=\s*["'](https?://[^"']+\.pdf(?:\?[^"']*)?)["']""", RegexOption.IGNORE_CASE)

private val frenchMonthsUpper = listOf(
    "JANVIER", "FÉVRIER", "MARS", "AVRIL", "MAI", "JUIN",
    "JUILLET", "AOÛT", "SEPTEMBRE", "OCTOBRE", "NOVEMBRE", "DÉCEMBRE"
)

fun decodeHtmlEntities(input: String): String {
    if (input.isEmpty() || !input.contains('&')) return input

    val afterNumeric = numericEntityRegex.replace(input) { match ->
        val raw = match.groupValues[1]
        val codePoint = if (raw.startsWith("x", ignoreCase = true)) {
            raw.drop(1).toIntOrNull(16)
        } else {
            raw.toIntOrNull(10)
        }
        if (codePoint != null && codePoint in 1..0xFFFF) {
            codePoint.toChar().toString()
        } else {
            match.value
        }
    }

    return namedEntityRegex.replace(afterNumeric) { match ->
        namedHtmlEntities[match.groupValues[1]] ?: match.value
    }
}

fun htmlToReadableText(html: String): String {
    if (html.isBlank()) return ""
    var text = scriptStyleRegex.replace(html, "")
    text = breakTagRegex.replace(text, "\n")
    text = blockEndRegex.replace(text, "\n\n")
    text = listItemStartRegex.replace(text, "\n• ")
    text = listItemEndRegex.replace(text, "")
    text = anyTagRegex.replace(text, "")
    text = decodeHtmlEntities(text)
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    text = text.lines()
        .joinToString("\n") { line -> multiSpaceRegex.replace(line, " ").trim() }
    text = multiNewlineRegex.replace(text, "\n\n")
    return text.trim()
}

fun extractFirstPdfUrl(html: String): String? =
    pdfHrefRegex.find(html)?.groupValues?.getOrNull(1)?.let(::decodeHtmlEntities)

fun formatWpDateToFrench(isoDate: String): String {
    val datePart = isoDate.trim().take(10)
    val parts = datePart.split("-")
    return if (parts.size == 3 && parts[0].length == 4) {
        "${parts[2]}.${parts[1]}.${parts[0]}"
    } else {
        isoDate
    }
}

fun extractMonthAndYearFr(localOrIsoDate: String): Pair<String, String> {
    val datePart = localOrIsoDate.trim().take(10)
    val parts = datePart.split("-")
    if (parts.size == 3) {
        val year = parts[0]
        val monthIdx = (parts[1].toIntOrNull() ?: 1) - 1
        val monthName = frenchMonthsUpper.getOrElse(monthIdx) { "AGENDA" }
        return monthName to year
    }
    return "AGENDA" to ""
}

fun parseHexColorToLong(hex: String?, fallback: Long = 0xFFD20012): Long {
    val cleaned = hex?.trim()?.removePrefix("#").orEmpty()
    val parsed = cleaned.toLongOrNull(16) ?: return fallback
    return when (cleaned.length) {
        6 -> 0xFF000000L or parsed
        8 -> parsed
        else -> fallback
    }
}

private val isoDateTimeRegex = Regex(
    """^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})(?::(\d{2}))?(?:Z|([+-])(\d{2}):?(\d{2}))?$"""
)

/**
 * Convertit une date ISO-8601 UTC / avec offset / locale en millisecondes epoch UTC sans dépendance externe.
 */
fun parseIsoDateTimeToEpochMillis(iso: String): Long? {
    val trimmed = iso.trim()
    val match = isoDateTimeRegex.matchEntire(trimmed) ?: return null

    val year = match.groupValues[1].toIntOrNull() ?: return null
    val month = match.groupValues[2].toIntOrNull() ?: return null
    val day = match.groupValues[3].toIntOrNull() ?: return null
    val hour = match.groupValues[4].toIntOrNull() ?: return null
    val minute = match.groupValues[5].toIntOrNull() ?: return null
    val second = match.groupValues[6].toIntOrNull() ?: 0

    if (month !in 1..12 || day !in 1..31) return null

    val offsetSign = match.groupValues[7]
    val offsetHours = match.groupValues[8].toIntOrNull() ?: 0
    val offsetMinutes = match.groupValues[9].toIntOrNull() ?: 0
    val offsetSeconds = when (offsetSign) {
        "+" -> (offsetHours * 3600L) + (offsetMinutes * 60L)
        "-" -> -((offsetHours * 3600L) + (offsetMinutes * 60L))
        else -> 0L
    }

    val daysSinceEpoch = daysFromCivil(year, month, day)
    val totalSeconds = (daysSinceEpoch * 86_400L) +
        (hour * 3600L) +
        (minute * 60L) +
        second -
        offsetSeconds

    return totalSeconds * 1000L
}

private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
    val y = year - if (month <= 2) 1 else 0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146_097L + doe - 719_468L
}
