package com.drdisagree.teledrive.core.files

import com.drdisagree.teledrive.domain.model.FileCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MimeTypesTest {

    @Test
    fun `common audio extensions resolve cleanly to audio mime types and AUDIO category`() {
        val names = listOf(
            "track.mp3",
            "song.m4a",
            "voice.aac",
            "chord.wav",
            "lossless.flac",
            "podcast.ogg",
            "note.opus"
        )
        names.forEach { fileName ->
            val effective = MimeTypes.effective(null, fileName)
            assertTrue("Expected audio/* for $fileName, got $effective", MimeTypes.isAudio(effective))
            assertEquals(FileCategory.AUDIO, FileCategory.fromMimeType(effective))

            val fallback = MimeTypes.effective(MimeTypes.GENERIC, fileName)
            assertTrue("Expected audio/* fallback for $fileName, got $fallback", MimeTypes.isAudio(fallback))
        }
    }

    @Test
    fun `common video extensions resolve cleanly to video mime types and VIDEO category`() {
        val names = listOf("clip.mp4", "movie.mkv", "sample.webm", "iphone.mov")
        names.forEach { fileName ->
            val effective = MimeTypes.effective(null, fileName)
            assertTrue("Expected video/* for $fileName, got $effective", MimeTypes.isVideo(effective))
            assertEquals(FileCategory.VIDEO, FileCategory.fromMimeType(effective))
        }
    }
}
