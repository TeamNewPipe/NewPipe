package org.schabi.newpipe

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class MainActivityTest {
    @Test
    fun `getKeepAndroidOpenDetailsUrl returns localized URL for supported languages`() {
        val supportedLanguages = listOf(
            "fr", "de", "ca", "es", "id", "it", "pl", "pt", "cs", "sk",
            "fa", "ar", "tr", "el", "th", "ru", "uk", "ko", "ja"
        )
        for (lang in supportedLanguages) {
            val locale = Locale.forLanguageTag(lang)
            assertEquals(
                "https://keepandroidopen.org/${locale.language}",
                MainActivity.getKeepAndroidOpenDetailsUrl(locale)
            )
        }
    }

    @Test
    fun `getKeepAndroidOpenDetailsUrl handles Chinese variants`() {
        assertEquals(
            "https://keepandroidopen.org/zh-TW",
            MainActivity.getKeepAndroidOpenDetailsUrl(Locale.forLanguageTag("zh-TW"))
        )
        assertEquals(
            "https://keepandroidopen.org/zh-CN",
            MainActivity.getKeepAndroidOpenDetailsUrl(Locale.forLanguageTag("zh-CN"))
        )
        assertEquals(
            "https://keepandroidopen.org/zh-CN",
            MainActivity.getKeepAndroidOpenDetailsUrl(Locale.forLanguageTag("zh"))
        )
    }

    @Test
    fun `getKeepAndroidOpenDetailsUrl returns base URL for unsupported languages`() {
        assertEquals(
            "https://keepandroidopen.org/",
            MainActivity.getKeepAndroidOpenDetailsUrl(Locale.ENGLISH)
        )
        assertEquals(
            "https://keepandroidopen.org/",
            MainActivity.getKeepAndroidOpenDetailsUrl(Locale.ROOT)
        )
    }
}
