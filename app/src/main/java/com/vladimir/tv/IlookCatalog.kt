package com.vladimir.tv

import java.net.URI
import java.util.Locale

/** Public channel metadata is downloaded without credentials; only the chosen CDN receives the user's key. */
internal object IlookCatalog {
    const val SOURCE = "ilook://local"
    const val CATALOG_URL = "https://raw.githubusercontent.com/KocourKuba/epgone_mirror/master/playlists/edem_epg_ico2.m3u8"
    private val keyPattern = Regex("[A-Za-z0-9_-]{8,128}")
    private val streamPattern = Regex("""https?://localhost/iptv/0+/([0-9]{1,10})/index\.m3u8""", RegexOption.IGNORE_CASE)

    fun validKey(value: String): Boolean = keyPattern.matches(value)

    fun normalizeServer(raw: String): String? = runCatching {
        val text = raw.trim()
        val uri = URI(if ("://" in text) text else "https://$text")
        val host = uri.host ?: return null
        if (!uri.scheme.equals("https", true) || uri.userInfo != null || uri.query != null ||
            uri.fragment != null || uri.path !in listOf("", "/") || uri.port !in listOf(-1, 443) ||
            !host.contains('.') || host.equals("localhost", true)) return null
        "https://" + host.lowercase(Locale.ROOT)
    }.getOrNull()

    fun serverFromStream(raw: String): String? = runCatching {
        val uri = URI(raw)
        if (!Regex("""/iptv/[A-Za-z0-9_-]+/[0-9]+/index\.m3u8""").matches(uri.path.orEmpty())) return null
        normalizeServer("${uri.scheme}://${uri.host ?: return null}")
    }.getOrNull()

    fun withKey(raw: String, server: String, key: String): String {
        val base = requireNotNull(normalizeServer(server))
        require(validKey(key))
        require(raw.lineSequence().firstOrNull()?.trim()?.trimStart('\uFEFF')?.startsWith("#EXTM3U") == true)
        val out = StringBuilder()
        var pending: String? = null
        var count = 0
        raw.lineSequence().forEach { line ->
            val value = line.trim().trimStart('\uFEFF')
            when {
                value.startsWith("#EXTM3U") -> if (out.isEmpty()) out.appendLine(value)
                value.startsWith("#EXTINF") -> {
                    pending = value.replace(Regex("""(?i)\s+catchup(?:-source|-type)?=(?:"[^"]*"|'[^']*'|[^\s,]+)"""), "")
                }
                else -> {
                    val match = streamPattern.matchEntire(value)
                    if (match != null && pending != null) {
                        out.appendLine(pending)
                        out.appendLine("$base/iptv/$key/${match.groupValues[1]}/index.m3u8")
                        count++
                        pending = null
                    } else if (value.isNotEmpty() && !value.startsWith("#")) pending = null
                }
            }
        }
        require(count > 0) { "No recognized channel entries in iLook catalog" }
        return out.toString()
    }
}
