package com.vladimir.tv

import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveSupportTest {
    @Test fun edemCatchupPreservesPathAndExistingCredentials() {
        val query = ArchiveSupport.resolveTemplate("?utc={utc}&lutc={lutc}", 1000, 1600, 2000, 1000000)
        assertEquals("https://example.test/channel/video.m3u8?token=demo&utc=1000&lutc=2000",
            ArchiveSupport.appendQuery("https://example.test/channel/video.m3u8?token=demo", query))
        assertEquals("https://example.test/channel/video.m3u8?utc=1000&lutc=2000",
            ArchiveSupport.appendQuery("https://example.test/channel/video.m3u8", query))
    }
    @Test fun existingTimesAreReplacedAndFragmentPreserved() {
        assertEquals("https://example.test/path?token=demo&utc=1000&lutc=2000#part",
            ArchiveSupport.appendQuery("https://example.test/path?utc=1&token=demo#part", "&utc=1000&lutc=2000"))
    }
    @Test fun commonTemplateMacrosResolve() {
        assertEquals("s=1000&n=2000&offset=1000&d=10&e=1600",
            ArchiveSupport.resolveTemplate("s=\${start}&n=\${timestamp}&offset={offset}&d={duration:60}&e={utcend}",
                1000, 1600, 2000, 1000000))
    }
}
