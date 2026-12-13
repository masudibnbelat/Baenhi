package com.example.baenhi.presentation.scriptures

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class QuranAudioState(
    val surahNumber: Int? = null,
    val surahName: String = "",
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val reciterName: String = "মিশারী রশিদ আল-আফাসী (Mishary Rashid Alafasy)",
    val errorMessage: String? = null
)

object QuranAudioPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private val _audioState = MutableStateFlow(QuranAudioState())
    val audioState: StateFlow<QuranAudioState> = _audioState.asStateFlow()
    val state: StateFlow<QuranAudioState> = audioState

    private val scope = CoroutineScope(Dispatchers.Main)
    private var progressJob: Job? = null

    /**
     * Incremented on every play/stop. Listeners capture their generation and
     * ignore themselves if superseded — before, tapping surah B (or Close)
     * while A was still preparing left A playing, leaked and unstoppable.
     */
    private var generation = 0

    fun playSurah(surahNumber: Int, surahName: String) {
        playSurah(null, surahNumber, surahName)
    }

    fun playSurah(context: Context? = null, surahNumber: Int, surahName: String) {
        val currentState = _audioState.value
        if (currentState.surahNumber == surahNumber && mediaPlayer != null && currentState.errorMessage == null) {
            if (currentState.isPlaying) {
                pause()
            } else {
                resume()
            }
            return
        }

        stop()

        _audioState.value = QuranAudioState(
            surahNumber = surahNumber,
            surahName = surahName,
            isLoading = true,
            isPlaying = false
        )

        val formattedSurah = String.format("%03d", surahNumber)
        val audioUrl = "https://server8.mp3quran.net/afs/$formattedSurah.mp3"

        val myGeneration = ++generation
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    if (myGeneration != generation) {
                        runCatching { mp.release() }
                        return@setOnPreparedListener
                    }
                    runCatching { mp.start() }
                    _audioState.value = _audioState.value.copy(
                        isLoading = false,
                        isPlaying = true,
                        durationMs = runCatching { mp.duration }.getOrDefault(0)
                    )
                    startProgressUpdates()
                }
                setOnCompletionListener {
                    if (myGeneration != generation) return@setOnCompletionListener
                    _audioState.value = _audioState.value.copy(
                        isPlaying = false,
                        currentPositionMs = 0
                    )
                    stopProgressUpdates()
                }
                setOnErrorListener { mp, what, _ ->
                    if (myGeneration == generation) {
                        // Release and forget the player: keeping it made resume()
                        // throw forever, so the surah could never play again.
                        runCatching { mp.release() }
                        if (mediaPlayer === mp) mediaPlayer = null
                        _audioState.value = _audioState.value.copy(
                            isLoading = false,
                            isPlaying = false,
                            errorMessage = "অডিও প্লে করতে সমস্যা হয়েছে ($what)"
                        )
                        stopProgressUpdates()
                    }
                    true
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            if (myGeneration == generation) {
                mediaPlayer = null
                _audioState.value = _audioState.value.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = "অডিও লোড করা যায়নি। ইন্টারনেট সংযোগ চেক করুন।"
                )
            }
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                    _audioState.value = _audioState.value.copy(isPlaying = false)
                    stopProgressUpdates()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resume() {
        if (_audioState.value.errorMessage != null || _audioState.value.isLoading) return
        try {
            mediaPlayer?.let {
                it.start()
                _audioState.value = _audioState.value.copy(isPlaying = true)
                startProgressUpdates()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun togglePlayPause() {
        if (_audioState.value.isPlaying) {
            pause()
        } else {
            resume()
        }
    }

    fun seekTo(positionMs: Int) {
        try {
            mediaPlayer?.seekTo(positionMs)
            _audioState.value = _audioState.value.copy(currentPositionMs = positionMs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop() {
        generation++ // any in-flight prepare/listener for the old player is now stale
        stopProgressUpdates()
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        _audioState.value = QuranAudioState()
    }

    private fun startProgressUpdates() {
        stopProgressUpdates()
        progressJob = scope.launch {
            while (isActive) {
                try {
                    mediaPlayer?.let {
                        if (it.isPlaying) {
                            _audioState.value = _audioState.value.copy(
                                currentPositionMs = it.currentPosition,
                                durationMs = it.duration
                            )
                        }
                    }
                } catch (e: Exception) {
                    // Ignore transient exceptions during seek/reset
                }
                delay(500)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }
}
