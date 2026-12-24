package com.xuexi.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

class TtsSpeaker(private val activity: Activity) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var chineseReady = false
    private var englishReady = false
    private var alreadyWarned = false

    private val audioManager: AudioManager by lazy {
        activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { }

    init {
        tts = TextToSpeech(activity.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ready = false
            showToast("System voice engine is not ready. Check Text-to-Speech settings.")
            return
        }

        ready = true
        tts?.setSpeechRate(0.82f)
        tts?.setPitch(1.0f)
        tts?.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )

        val chineseResult = tts?.setLanguage(Locale.CHINA) ?: TextToSpeech.LANG_NOT_SUPPORTED
        chineseReady = chineseResult != TextToSpeech.LANG_MISSING_DATA &&
                chineseResult != TextToSpeech.LANG_NOT_SUPPORTED

        val englishResult = tts?.setLanguage(Locale.US) ?: TextToSpeech.LANG_NOT_SUPPORTED
        englishReady = englishResult != TextToSpeech.LANG_MISSING_DATA &&
                englishResult != TextToSpeech.LANG_NOT_SUPPORTED

        if (!chineseReady && !alreadyWarned) {
            alreadyWarned = true
            showToast("Chinese system voice is missing. Install Mandarin Text-to-Speech voice data for accurate pronunciation.")
        }
    }

    fun speak(chineseText: String, pinyinFallback: String = "") {
        prepareAudioOutput()

        speakWithSystemTts(chineseText, pinyinFallback)
    }

    private fun speakWithSystemTts(chineseText: String, pinyinFallback: String) {
        if (!ready || tts == null) {
            showToast("Voice is loading. Press the speak button again in 1 second.")
            return
        }

        val textToSpeak: String
        val languageResult: Int

        if (chineseReady) {
            textToSpeak = chineseText
            languageResult = tts?.setLanguage(Locale.CHINA) ?: TextToSpeech.LANG_NOT_SUPPORTED
        } else if (englishReady && pinyinFallback.isNotBlank()) {
            textToSpeak = cleanPinyinForEnglishVoice(pinyinFallback)
            languageResult = tts?.setLanguage(Locale.US) ?: TextToSpeech.LANG_NOT_SUPPORTED
        } else if (englishReady) {
            textToSpeak = chineseText
            languageResult = tts?.setLanguage(Locale.US) ?: TextToSpeech.LANG_NOT_SUPPORTED
        } else {
            showToast("No voice data found. Please install Text-to-Speech voice data.")
            openTtsSettings()
            return
        }

        if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            showToast("This voice language is not installed on the emulator/device.")
            openTtsSettings()
            return
        }

        val result = tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "xuexi_tts_${System.currentTimeMillis()}")
        if (result == TextToSpeech.ERROR) {
            showToast("Could not play system voice. Check emulator volume and TTS settings.")
        }
    }

    private fun prepareAudioOutput() {
        try {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )

            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val minimumGoodVolume = (maxVolume * 0.45f).toInt().coerceAtLeast(1)

            if (currentVolume < minimumGoodVolume) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, minimumGoodVolume, 0)
            }
        } catch (_: Exception) {
            // Some emulator images do not allow volume changes. The app still tries to play audio.
        }
    }

    private fun abandonFocus() {
        try {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusListener)
        } catch (_: Exception) {
        }
    }

    private fun cleanPinyinForEnglishVoice(text: String): String {
        return text
            .replace("ā", "a").replace("á", "a").replace("ǎ", "a").replace("à", "a")
            .replace("ē", "e").replace("é", "e").replace("ě", "e").replace("è", "e")
            .replace("ī", "i").replace("í", "i").replace("ǐ", "i").replace("ì", "i")
            .replace("ō", "o").replace("ó", "o").replace("ǒ", "o").replace("ò", "o")
            .replace("ū", "u").replace("ú", "u").replace("ǔ", "u").replace("ù", "u")
            .replace("ǖ", "u").replace("ǘ", "u").replace("ǚ", "u").replace("ǜ", "u")
            .replace("ü", "u")
            .replace("Ā", "a").replace("Á", "a").replace("Ǎ", "a").replace("À", "a")
            .replace("Ē", "e").replace("É", "e").replace("Ě", "e").replace("È", "e")
            .replace("Ī", "i").replace("Í", "i").replace("Ǐ", "i").replace("Ì", "i")
            .replace("Ō", "o").replace("Ó", "o").replace("Ǒ", "o").replace("Ò", "o")
            .replace("Ū", "u").replace("Ú", "u").replace("Ǔ", "u").replace("Ù", "u")
            .replace("Ǖ", "u").replace("Ǘ", "u").replace("Ǚ", "u").replace("Ǜ", "u")
            .replace("Ü", "u")
    }

    private fun openTtsSettings() {
        try {
            activity.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
        } catch (_: Exception) {
            try {
                activity.startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
            }
        }
    }

    private fun showToast(message: String) {
        activity.runOnUiThread {
            Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        abandonFocus()
    }
}
