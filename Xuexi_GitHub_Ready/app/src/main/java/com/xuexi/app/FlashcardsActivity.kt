package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.matchWrapMargin

class FlashcardsActivity : Activity() {
    private var level = 1
    private var index = 0
    private var showBack = false
    private lateinit var words: List<Word>
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }
    private lateinit var ttsSpeaker: TtsSpeaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        words = AppData.words(level).shuffled().ifEmpty { ProgressUtil.allWords().shuffled() }
        ttsSpeaker = TtsSpeaker(this)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 22)
        root.gravity = Gravity.CENTER_HORIZONTAL
        val word = words[index]

        root.addView(Ui.title(this, "HSK $level Flashcards", 29f))
        root.addView(Ui.subtitle(this, "Card ${index + 1} / ${words.size}. Tap Flip to show meaning."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 18))

        val card = Ui.card(this)
        card.gravity = Gravity.CENTER_HORIZONTAL
        if (showBack) {
            card.addView(Ui.title(this, word.english, 28f))
            card.addView(Ui.label(this, word.chinese, 42f, true))
            card.addView(Ui.label(this, word.pinyin, 20f, true))
        } else {
            card.addView(Ui.title(this, word.chinese, 58f))
            card.addView(Ui.label(this, word.pinyin, 22f, true))
        }
        root.addView(card, card.matchWrapMargin(this, bottom = 16))
        Ui.animateIn(card, 80)

        val flip = button(this, if (showBack) "Show Front" else "Flip Card", true)
        val speak = button(this, "Speak 🔊", false)
        val know = button(this, "I Know This", true)
        val review = button(this, "Need Review", false)
        val next = button(this, "Next Card", false)
        val back = button(this, "Back", false)

        flip.setOnClickListener { showBack = !showBack; draw() }
        speak.setOnClickListener { ttsSpeaker.speak(word.chinese, word.pinyin) }
        know.setOnClickListener {
            prefs.edit().putBoolean(ProgressUtil.learnedKey(word), true).putString("last_study_date", ProgressUtil.today()).apply()
            Toast.makeText(this, "Marked as learned.", Toast.LENGTH_SHORT).show()
            moveNext()
        }
        review.setOnClickListener {
            prefs.edit().putBoolean(ProgressUtil.reviewedKey(word), true).putString("last_study_date", ProgressUtil.today()).apply()
            Toast.makeText(this, "Saved for review.", Toast.LENGTH_SHORT).show()
            moveNext()
        }
        next.setOnClickListener { moveNext() }
        back.setOnClickListener { finish() }

        listOf(flip, speak, know, review, next).forEach { root.addView(it, it.matchWrapMargin(this, bottom = 10)) }
        addSpace(root, 4)
        root.addView(back, back.matchWrapMargin(this))
        setContentView(root)
    }

    private fun moveNext() {
        index = (index + 1) % words.size
        showBack = false
        draw()
    }

    override fun onDestroy() {
        ttsSpeaker.shutdown()
        super.onDestroy()
    }
}
