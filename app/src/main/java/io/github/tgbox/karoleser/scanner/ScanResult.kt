package io.github.tgbox.karoleser.scanner

enum class ScanContentType { LINK, EMAIL, PHONE, TEXT }

/**
 * Decoded QR code content.
 *
 * @property text content exactly as stored in the code.
 * @property actionUri URI that may be handed to another app, or null if the content is not openable.
 * @property host the server a link really leads to, e.g. "evil.example" for "https://bank.de@evil.example".
 */
data class ScanResult(
    val text: String,
    val type: ScanContentType = ScanContentType.TEXT,
    val actionUri: String? = null,
    val host: String? = null,
)

/**
 * Classifies raw QR code text. Only a small allowlist of schemes is openable; everything else,
 * including links with hidden characters, is treated as plain text.
 */
fun parseScanResult(text: String): ScanResult {
    val candidate = text.trim()
    val plainText = ScanResult(text = text)
    if (candidate.any(::isUnsafeInUri)) return plainText

    val scheme = candidate.substringBefore(':', missingDelimiterValue = "").lowercase()
    val rest = candidate.substringAfter(':', missingDelimiterValue = "")
    return when {
        scheme == "http" || scheme == "https" -> parseLink(text, scheme, rest) ?: plainText
        candidate.startsWith("www.", ignoreCase = true) ->
            parseLink(text, "https", "//$candidate") ?: plainText
        scheme == "mailto" && rest.isNotEmpty() ->
            ScanResult(text, ScanContentType.EMAIL, actionUri = "mailto:$rest")
        scheme == "tel" && rest.isNotEmpty() ->
            ScanResult(text, ScanContentType.PHONE, actionUri = "tel:$rest")
        else -> plainText
    }
}

private fun parseLink(text: String, scheme: String, rest: String): ScanResult? {
    if (!rest.startsWith("//")) return null
    val authority = rest.drop(2).takeWhile { it !in "/\\?#" }
    val hostAndPort = authority.substringAfterLast('@')
    val host = if (hostAndPort.startsWith('[')) {
        hostAndPort.substringBefore(']') + "]"
    } else {
        hostAndPort.substringBefore(':')
    }
    if (host.isEmpty()) return null
    // Android matches schemes case-sensitively, but QR codes often contain "HTTPS://".
    return ScanResult(text, ScanContentType.LINK, actionUri = "$scheme:$rest", host = host.lowercase())
}

/** Invisible or direction-changing characters can disguise where a link leads. */
private fun isUnsafeInUri(char: Char): Boolean =
    char.isWhitespace() || char.isISOControl() || char.category == CharCategory.FORMAT
