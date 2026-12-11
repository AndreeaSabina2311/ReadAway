package com.example.readaway

import com.example.readaway.media.AmbientPlayerManager
import org.junit.Assert.assertEquals
import org.junit.Test

class AmbientPlayerManagerTest {

    @Test
    fun tracksList_containsFourAmbientSoundscapes() {
        val manager = AmbientPlayerManager()
        assertEquals(4, manager.tracks.size)
        val titles = manager.tracks.map { it.title }
        assertEquals(
            listOf("Ploaie pe geam", "Cafenea Liniștită", "Foc în șemineu", "Melodie Piano"),
            titles
        )
    }

    @Test
    fun selectTrack_updatesCurrentTrack() {
        val manager = AmbientPlayerManager()
        val secondTrack = manager.tracks[1]
        manager.selectTrack(secondTrack)

        assertEquals("cafe", manager.currentTrack.value.id)
        assertEquals("Cafenea Liniștită", manager.currentTrack.value.title)
    }

    @Test
    fun setVolume_clampsWithinZeroAndOne() {
        val manager = AmbientPlayerManager()
        manager.setVolume(0.5f)
        assertEquals(0.5f, manager.volume.value, 0.001f)

        manager.setVolume(1.5f)
        assertEquals(1.0f, manager.volume.value, 0.001f)

        manager.setVolume(-0.5f)
        assertEquals(0.0f, manager.volume.value, 0.001f)
    }
}
