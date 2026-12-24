package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.matchWrapMargin

class ListeningPracticeActivity : Activity() {
    private var level = 1
    private var index = 0
    private lateinit var words: List<Word>
    private lateinit var ttsSpeaker: TtsSpeaker
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        words = AppData.words(level).take(80)
        ttsSpeaker = TtsSpeaker(this)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 20)
        root.gravity = Gravity.CENTER_HORIZONTAL
        scroll.addView(root)
        val word = words[index]

        root.addView(Ui.title(this, "Listening Practice", 29f))
        root.addView(Ui.subtitle(this, "HSK $level • Listen, repeat, then reveal the meaning."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 18))

        val card = Ui.card(this)
        card.gravity = Gravity.CENTER_HORIZONTAL
        card.addView(Ui.title(this, word.chinese, 56f))
        card.addView(Ui.label(this, word.pinyin, 22f, true))
        root.addView(card, card.matchWrapMargin(this, bottom = 16))

        val speak = button(this, "Play Pronunciation 🔊", true)
        val meaning = button(this, "Show English Meaning", false)
        val learned = button(this, "I Can Recognize It", true)
        val next = button(this, "Next", false)
        val back = button(this, "Back", false)

        speak.setOnClickListener { ttsSpeaker.speak(word.chinese, word.pinyin) }
        meaning.setOnClickListener { Toast.makeText(this, word.english, Toast.LENGTH_LONG).show() }
        learned.setOnClickListener {
            prefs.edit().putBoolean(ProgressUtil.learnedKey(word), true).putString("last_study_date", ProgressUtil.today()).apply()
            Toast.makeText(this, "Great. Saved as learned.", Toast.LENGTH_SHORT).show()
            nextWord()
        }
        next.setOnClickListener { nextWord() }
        back.setOnClickListener { finish() }

        listOf(speak, meaning, learned, next, back).forEach { root.addView(it, it.matchWrapMargin(this, bottom = 10)) }
        setContentView(scroll)
    }

    private fun nextWord() {
        index = (index + 1) % words.size
        draw()
    }

    override fun onDestroy() {
        ttsSpeaker.shutdown()
        super.onDestroy()
    }
}
