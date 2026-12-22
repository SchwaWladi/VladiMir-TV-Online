package com.vladimir.tv

import java.net.URI
import java.net.URLEncoder
import java.util.Locale

internal object VkVideoLinks {
    const val HOME = "https://vkvideo.ru/"
    const val CLIPS = "https://vk.com/clips"

    fun search(query: String): String =
        "https://vk.com/video?q=" + URLEncoder.encode(query.trim(), "UTF-8")

    fun allowed(address: String): Boolean = runCatching {
        val uri = URI(address)
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        uri.scheme.equals("https", true) && uri.userInfo == null &&
            (uri.port == -1 || uri.port == 443) &&
            (host == "vkvideo.ru" || host.endsWith(".vkvideo.ru") || host == "vk.com" || host.endsWith(".vk.com"))
    }.getOrDefault(false)
}
