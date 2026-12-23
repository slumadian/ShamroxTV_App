package com.streamvault.app.playback

import com.google.common.truth.Truth.assertThat
import com.streamvault.domain.model.ContentType
import com.streamvault.domain.model.PlaybackHistory
import com.streamvault.domain.model.Result
import com.streamvault.domain.model.StreamInfo
import com.streamvault.feature.playback.api.CastMediaRequest
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AppPlaybackServiceAdaptersTest {

    @Test
    fun `preparer returns stream info unchanged`() = runTest {
        val streamInfo = StreamInfo(url = "https://example.test/input.m3u8")
        val adapter = AppPlaybackServiceAdapter()

        val result = adapter.prepare(streamInfo)

        assertThat(result).isEqualTo(Result.Success(streamInfo))
    }

    @Test
    fun `rewriter does not rewrite cast URLs`() = runTest {
        val request = CastMediaRequest(
            url = "https://example.test/input.m3u8",
            title = "Input",
            headers = mapOf("Authorization" to "Bearer token")
        )
        val adapter = AppPlaybackServiceAdapter()

        val result = adapter.rewrite(request)

        assertThat(result).isNull()
    }

    @Test
    fun `surface refresh port forwards progress and both refreshes once`() = runTest {
        val history = PlaybackHistory(
            contentId = 7L,
            contentType = ContentType.MOVIE,
            providerId = 11L,
            title = "Movie",
            streamUrl = "https://example.test/movie.m3u8"
        )
        val watchNext = FakeWatchNextOperations()
        val launcher = FakeLauncherRecommendationsOperations()
        val adapter = AppPlaybackSurfaceRefreshAdapter(watchNext, launcher)

        adapter.updateWatchNextProgress(history)
        adapter.refreshWatchNext()
        adapter.refreshRecommendations()

        assertThat(watchNext.progressUpdates).containsExactly(history)
        assertThat(watchNext.refreshCalls).isEqualTo(1)
        assertThat(launcher.refreshCalls).isEqualTo(1)
    }

    private class FakeWatchNextOperations : WatchNextOperations {
        val progressUpdates = mutableListOf<PlaybackHistory>()
        var refreshCalls = 0

        override suspend fun updateWatchNextProgress(history: PlaybackHistory) {
            progressUpdates += history
        }

        override suspend fun refreshWatchNext() {
            refreshCalls++
        }
    }

    private class FakeLauncherRecommendationsOperations : LauncherRecommendationsOperations {
        var refreshCalls = 0

        override suspend fun refreshRecommendations() {
            refreshCalls++
        }
    }
}
