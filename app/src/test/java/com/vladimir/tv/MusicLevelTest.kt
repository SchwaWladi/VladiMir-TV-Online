package com.vladimir.tv

import org.junit.Assert.*
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MusicLevelTest {
    @Test fun silenceAndAmplitude() {
        val pcm = ByteBuffer.allocate(16).order(ByteOrder.nativeOrder())
        repeat(8) { pcm.putShort(0) }
        pcm.flip()
        assertEquals(0f, MusicLevelMath.rms(pcm, false), 0.0001f)
        pcm.clear()
        repeat(8) { pcm.putShort((if (it % 2 == 0) 16384 else -16384).toShort()) }
        pcm.flip()
        assertEquals(.5f, MusicLevelMath.rms(pcm, false), .0001f)
        assertEquals(0, pcm.position())
    }

    @Test fun floatPcmAndEmptyBuffer() {
        val pcm = ByteBuffer.allocate(8).order(ByteOrder.nativeOrder())
        pcm.putFloat(.25f).putFloat(-.25f).flip()
        assertEquals(.25f, MusicLevelMath.rms(pcm, true), .0001f)
        assertEquals(0f, MusicLevelMath.rms(ByteBuffer.allocate(0), false), .0001f)
    }
}
