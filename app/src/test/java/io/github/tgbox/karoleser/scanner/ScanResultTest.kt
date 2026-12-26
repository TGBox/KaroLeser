package io.github.tgbox.karoleser.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScanResultTest {

    @Test
    fun httpsLink_isOpenable() {
        val result = parseScanResult("https://example.com/path?q=1")

        assertEquals(ScanContentType.LINK, result.type)
        assertEquals("https://example.com/path?q=1", result.actionUri)
        assertEquals("example.com", result.host)
    }

    @Test
    fun upperCaseScheme_isNormalizedButTextStaysUntouched() {
        val result = parseScanResult("HTTPS://EXAMPLE.COM/ABC")

        assertEquals("HTTPS://EXAMPLE.COM/ABC", result.text)
        assertEquals("https://EXAMPLE.COM/ABC", result.actionUri)
        assertEquals("example.com", result.host)
    }

    @Test
    fun linkWithoutScheme_isOpenedViaHttps() {
        val result = parseScanResult("www.example.com")

        assertEquals("https://www.example.com", result.actionUri)
        assertEquals("www.example.com", result.host)
    }

    @Test
    fun host_revealsRealTargetOfDisguisedLinks() {
        assertEquals("evil.example", parseScanResult("https://bank.de@evil.example/login").host)
        assertEquals("evil.example", parseScanResult("https://evil.example\\@bank.de").host)
        assertEquals("evil.example", parseScanResult("https://bank.de:443@evil.example:8080").host)
        assertEquals("[::1]", parseScanResult("http://[::1]:8080/").host)
    }

    @Test
    fun linksWithHiddenCharacters_areNotOpenable() {
        assertPlainText("https://example.com/\u202Egpj.exe")
        assertPlainText("https://exam\u200Bple.com")
        assertPlainText("https://example.com/a b")
    }

    @Test
    fun mailAndPhone_areOpenable() {
        val mail = parseScanResult("MAILTO:info@example.com")
        assertEquals(ScanContentType.EMAIL, mail.type)
        assertEquals("mailto:info@example.com", mail.actionUri)

        val phone = parseScanResult("tel:+4930123456")
        assertEquals(ScanContentType.PHONE, phone.type)
        assertEquals("tel:+4930123456", phone.actionUri)
    }

    @Test
    fun otherSchemesAndIncompleteLinks_arePlainText() {
        listOf(
            "Hallo Welt",
            "",
            "javascript:alert(1)",
            "intent://scan#Intent;end",
            "file:///etc/hosts",
            "https://",
            "https:example.com",
            "tel:",
            "WIFI:S:Netz;T:WPA;P:geheim;;",
        ).forEach(::assertPlainText)
    }

    private fun assertPlainText(text: String) {
        val result = parseScanResult(text)
        assertEquals(text, ScanContentType.TEXT, result.type)
        assertEquals(text, result.text)
        assertNull(text, result.actionUri)
    }
}
