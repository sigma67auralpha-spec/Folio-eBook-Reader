package com.example.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class TtsLanguageOption(
    val tag: String,
    val displayName: String
)

data class TtsVoiceOption(
    val name: String,
    val label: String,
    val languageTag: String
)

data class TtsState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val currentParagraphIndex: Int = -1,
    val sleepMinutesRemaining: Int = 0,
    val errorMessage: String? = null,
    val availableLanguages: List<TtsLanguageOption> = emptyList(),
    val selectedLanguageTag: String = "",
    val availableVoices: List<TtsVoiceOption> = emptyList(),
    val selectedVoiceName: String = ""
)

internal fun mapTtsErrorCode(errorCode: Int): String = when (errorCode) {
    TextToSpeech.ERROR_NETWORK,
    TextToSpeech.ERROR_NETWORK_TIMEOUT -> "Read-aloud requires an offline voice pack for this language."
    TextToSpeech.ERROR_NOT_INSTALLED_YET -> "Selected voice data is not installed on this device."
    TextToSpeech.ERROR_OUTPUT -> "Audio output failed. Check volume or connected headphones."
    TextToSpeech.ERROR_SERVICE -> "Speech engine service disconnected. Try starting again."
    TextToSpeech.ERROR_INVALID_REQUEST -> "Speech engine couldn't read this passage."
    else -> "Text-to-speech encountered an error."
}

class TtsManager(
    context: Context,
    private val scope: CoroutineScope,
    private val onRequestNextChapter: () -> Unit
) {
    private val _state = MutableStateFlow(TtsState())
    val state: StateFlow<TtsState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var allOfflineVoices: List<Voice> = emptyList()
    private var paragraphs: List<String> = emptyList()
    private var currentIndex: Int = 0
    private var speechRate: Float = 1.0f
    private var speechPitch: Float = 1.0f
    private var desiredLanguageTag: String = ""
    private var desiredVoiceName: String = ""
    private var sleepJob: Job? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            scope.launch(Dispatchers.Main) {
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@launch
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            scope.launch(Dispatchers.Main) {
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    isPaused = false,
                                    errorMessage = "Text-to-speech encountered an error."
                                )
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            scope.launch(Dispatchers.Main) {
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    isPaused = false,
                                    errorMessage = mapTtsErrorCode(errorCode)
                                )
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            scope.launch(Dispatchers.Main) {
                                if (_state.value.isSpeaking) {
                                    val next = currentIndex + 1
                                    if (next < paragraphs.size) {
                                        speakParagraph(next)
                                    } else {
                                        _state.value = _state.value.copy(
                                            isSpeaking = false,
                                            isPaused = false,
                                            currentParagraphIndex = -1
                                        )
                                        onRequestNextChapter()
                                    }
                                }
                            }
                        }
                    })
                    loadAvailableLanguagesAndVoices(engine)
                    applyLanguageAndVoiceInternal(engine, desiredLanguageTag, desiredVoiceName)
                    _state.value = _state.value.copy(isReady = true, errorMessage = null)
                } else {
                    _state.value = _state.value.copy(
                        isReady = false,
                        isSpeaking = false,
                        isPaused = false,
                        errorMessage = "No text-to-speech engine is available on this device."
                    )
                }
            }
        }
    }

    private fun loadAvailableLanguagesAndVoices(engine: TextToSpeech) {
        val rawVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptyList())
        allOfflineVoices = rawVoices
            .filter { !it.isNetworkConnectionRequired }
            .sortedWith(compareBy({ it.locale.toLanguageTag() }, { it.name }))

        val localeMap = linkedMapOf<String, TtsLanguageOption>()
        allOfflineVoices.forEach { v ->
            val tag = v.locale.toLanguageTag()
            if (tag.isNotBlank() && tag !in localeMap) {
                val display = v.locale.getDisplayName(Locale.getDefault())
                    .ifBlank { tag }
                localeMap[tag] = TtsLanguageOption(tag, display)
            }
        }
        if (localeMap.isEmpty()) {
            val langs = runCatching { engine.availableLanguages.orEmpty() }.getOrDefault(emptySet())
            langs.sortedBy { it.toLanguageTag() }.forEach { loc ->
                val tag = loc.toLanguageTag()
                if (tag.isNotBlank() && tag !in localeMap) {
                    localeMap[tag] = TtsLanguageOption(tag, loc.getDisplayName(Locale.getDefault()).ifBlank { tag })
                }
            }
        }
        val sortedLangs = localeMap.values.sortedBy { it.displayName.lowercase(Locale.getDefault()) }
        _state.value = _state.value.copy(
            availableLanguages = sortedLangs,
            availableVoices = filterVoicesForLanguage(desiredLanguageTag)
        )
    }

    private fun filterVoicesForLanguage(languageTag: String): List<TtsVoiceOption> {
        val targetLang = languageTag.ifBlank { Locale.getDefault().toLanguageTag() }
        val targetBase = Locale.forLanguageTag(targetLang).language
        val matching = allOfflineVoices.filter {
            it.locale.toLanguageTag().equals(targetLang, ignoreCase = true) ||
                (targetBase.isNotBlank() && it.locale.language.equals(targetBase, ignoreCase = true))
        }
        return matching.mapIndexed { idx, v ->
            val qualityTag = when {
                v.quality >= Voice.QUALITY_HIGH -> "High"
                v.quality >= Voice.QUALITY_NORMAL -> "Standard"
                else -> "Compact"
            }
            val region = v.locale.country.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
            TtsVoiceOption(
                name = v.name,
                label = "Voice ${idx + 1}$region • $qualityTag",
                languageTag = v.locale.toLanguageTag()
            )
        }
    }

    private fun applyLanguageAndVoiceInternal(
        engine: TextToSpeech,
        languageTag: String,
        voiceName: String
    ) {
        val targetLocale = if (languageTag.isBlank()) {
            Locale.getDefault()
        } else {
            Locale.forLanguageTag(languageTag)
        }
        val langRes = runCatching { engine.setLanguage(targetLocale) }.getOrDefault(TextToSpeech.LANG_MISSING_DATA)
        if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back to system locale if requested language is missing offline data
            if (languageTag.isNotBlank()) {
                _state.value = _state.value.copy(
                    errorMessage = "Voice data for ${targetLocale.getDisplayName(Locale.getDefault())} isn't installed."
                )
            }
            runCatching { engine.language = Locale.getDefault() }
        }

        val matchingVoice = if (voiceName.isNotBlank()) {
            allOfflineVoices.firstOrNull { it.name == voiceName }
        } else {
            null
        }
        if (matchingVoice != null) {
            runCatching { engine.voice = matchingVoice }
        }

        _state.value = _state.value.copy(
            selectedLanguageTag = languageTag,
            selectedVoiceName = matchingVoice?.name ?: "",
            availableVoices = filterVoicesForLanguage(languageTag)
        )
    }

    fun updateVoiceParams(
        rate: Float,
        pitch: Float,
        languageTag: String = desiredLanguageTag,
        voiceName: String = desiredVoiceName
    ) {
        val newRate = rate.coerceIn(0.5f, 2.5f)
        val newPitch = pitch.coerceIn(0.5f, 2.0f)
        val paramsChanged = newRate != speechRate || newPitch != speechPitch
        val langChanged = languageTag != desiredLanguageTag || voiceName != desiredVoiceName

        speechRate = newRate
        speechPitch = newPitch
        desiredLanguageTag = languageTag
        desiredVoiceName = voiceName

        val engine = tts ?: return
        if (paramsChanged) {
            engine.setSpeechRate(speechRate)
            engine.setPitch(speechPitch)
        }
        if (langChanged && _state.value.isReady) {
            applyLanguageAndVoiceInternal(engine, languageTag, voiceName)
        }
    }

    fun setLanguage(languageTag: String) {
        desiredLanguageTag = languageTag
        desiredVoiceName = ""
        val engine = tts
        if (engine != null && _state.value.isReady) {
            applyLanguageAndVoiceInternal(engine, languageTag, "")
            if (_state.value.isSpeaking && currentIndex in paragraphs.indices) {
                speakParagraph(currentIndex)
            }
        } else {
            _state.value = _state.value.copy(
                selectedLanguageTag = languageTag,
                selectedVoiceName = "",
                availableVoices = filterVoicesForLanguage(languageTag)
            )
        }
    }

    fun setVoice(voiceName: String) {
        desiredVoiceName = voiceName
        val engine = tts
        if (engine != null && _state.value.isReady) {
            applyLanguageAndVoiceInternal(engine, desiredLanguageTag, voiceName)
            if (_state.value.isSpeaking && currentIndex in paragraphs.indices) {
                speakParagraph(currentIndex)
            }
        } else {
            _state.value = _state.value.copy(selectedVoiceName = voiceName)
        }
    }

    fun clearError() {
        if (_state.value.errorMessage != null) {
            _state.value = _state.value.copy(errorMessage = null)
        }
    }

    fun startReading(chapterParagraphs: List<String>, startIndex: Int = 0) {
        paragraphs = chapterParagraphs.filter { it.isNotBlank() }
        if (!_state.value.isReady || tts == null) {
            _state.value = _state.value.copy(
                errorMessage = _state.value.errorMessage
                    ?: "Text-to-speech engine is still starting or unavailable."
            )
            return
        }
        if (paragraphs.isEmpty()) {
            _state.value = _state.value.copy(errorMessage = "No readable text found in this chapter.")
            return
        }
        _state.value = _state.value.copy(errorMessage = null, isPaused = false)
        speakParagraph(startIndex.coerceIn(0, paragraphs.lastIndex))
    }

    private fun speakParagraph(index: Int) {
        if (index !in paragraphs.indices) {
            stop()
            return
        }
        currentIndex = index
        _state.value = _state.value.copy(
            isSpeaking = true,
            isPaused = false,
            currentParagraphIndex = index,
            errorMessage = null
        )
        tts?.setSpeechRate(speechRate)
        tts?.setPitch(speechPitch)
        val result = tts?.speak(paragraphs[index], TextToSpeech.QUEUE_FLUSH, null, "folio_p_$index")
        if (result == TextToSpeech.ERROR) {
            _state.value = _state.value.copy(
                isSpeaking = false,
                isPaused = false,
                errorMessage = "Failed to start read-aloud playback."
            )
        }
    }

    fun pause() {
        if (!_state.value.isSpeaking) return
        tts?.stop()
        _state.value = _state.value.copy(isSpeaking = false, isPaused = true)
    }

    fun resume() {
        if (!_state.value.isPaused) return
        if (currentIndex in paragraphs.indices) {
            speakParagraph(currentIndex)
        } else {
            stop()
        }
    }

    fun togglePause() {
        when {
            _state.value.isSpeaking -> pause()
            _state.value.isPaused -> resume()
        }
    }

    fun nextParagraph() {
        if (currentIndex + 1 < paragraphs.size) {
            if (_state.value.isPaused) {
                currentIndex += 1
                _state.value = _state.value.copy(currentParagraphIndex = currentIndex)
            } else {
                speakParagraph(currentIndex + 1)
            }
        }
    }

    fun prevParagraph() {
        if (currentIndex - 1 >= 0) {
            if (_state.value.isPaused) {
                currentIndex -= 1
                _state.value = _state.value.copy(currentParagraphIndex = currentIndex)
            } else {
                speakParagraph(currentIndex - 1)
            }
        }
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = false,
            currentParagraphIndex = -1
        )
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _state.value = _state.value.copy(sleepMinutesRemaining = 0)
            return
        }
        _state.value = _state.value.copy(sleepMinutesRemaining = minutes)
        sleepJob = scope.launch {
            var remaining = minutes
            while (remaining > 0) {
                delay(60_000L)
                remaining--
                _state.value = _state.value.copy(sleepMinutesRemaining = remaining)
            }
            stop()
        }
    }

    fun release() {
        sleepJob?.cancel()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
