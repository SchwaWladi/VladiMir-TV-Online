package com.vladimir.tv

import org.junit.Assert.*
import org.junit.Test

class VkVideoLinksTest {
    @Test fun permitsOfficialHttpsOnly() {
        assertTrue(VkVideoLinks.allowed(VkVideoLinks.HOME))
        assertTrue(VkVideoLinks.allowed(VkVideoLinks.CLIPS))
        assertTrue(VkVideoLinks.allowed("https://m.vk.com/video?q=test"))
        assertFalse(VkVideoLinks.allowed("http://vkvideo.ru/"))
        assertFalse(VkVideoLinks.allowed("https://vkvideo.ru.evil.example/"))
        assertFalse(VkVideoLinks.allowed("https://evil.example/?next=vkvideo.ru"))
        assertFalse(VkVideoLinks.allowed("https://user@vk.com/"))
        assertFalse(VkVideoLinks.allowed("file:///data/local/test"))
    }
    @Test fun searchDoesNotInjectQueryParameters() {
        val url = VkVideoLinks.search("film & x=1")
        assertEquals("https://vk.com/video?q=film+%26+x%3D1", url)
        assertTrue(VkVideoLinks.allowed(url))
    }
}
