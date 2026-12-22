package com.vladimir.tv

import org.junit.Assert.*
import org.junit.Test

class IlookCatalogTest {
    @Test fun onlyPlaceholderStreamsReceiveKey() {
        val raw = """#EXTM3U x-tvg-url="https://epg.example/guide.xml"
#EXTINF:0 tvg-rec="7",Channel A
http://localhost/iptv/00000000000000/1234/index.m3u8
#EXTINF:0,Unexpected stream
https://unrelated.example/collect
"""
        val result = IlookCatalog.withKey(raw, "cdn.example.test", "FakeKey01234")
        assertTrue(result.contains("https://cdn.example.test/iptv/FakeKey01234/1234/index.m3u8"))
        assertTrue(result.contains("tvg-rec=\"7\""))
        assertTrue(result.contains("https://epg.example/guide.xml"))
        assertFalse(result.contains("unrelated.example"))
        assertFalse(result.contains("Unexpected stream"))
    }
    @Test fun invalidServerAndKeyRejected() {
        assertNull(IlookCatalog.normalizeServer("http://cdn.example.test"))
        assertNull(IlookCatalog.normalizeServer("https://someone@cdn.example.test"))
        assertNull(IlookCatalog.normalizeServer("https://cdn.example.test/path"))
        assertFalse(IlookCatalog.validKey("a/b?c"))
        assertEquals("https://cdn.example.test", IlookCatalog.normalizeServer("CDN.example.test"))
    }
}
