package com.xuexi.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class LevelActivity : Activity() {
    private var level = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 22)
        root.gravity = Gravity.CENTER_HORIZONTAL

        val logo = ImageView(this).apply {
            setImageResource(resources.getIdentifier("logo_xuexi", "drawable", packageName))
        }
        root.addView(logo, LinearLayout.LayoutParams(dp(110), dp(110)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        Ui.animateIn(logo, 0)
        addSpace(root, 6)
        val title = Ui.title(this, "HSK $level", 32f)
        root.addView(title)
        Ui.animateIn(title, 70)
        val sub = Ui.subtitle(this, "Study words, flashcards, listening, texts, grammar, quizzes, and official exam planning.")
        root.addView(sub, sub.matchWrapMargin(this, bottom = 22))
        Ui.animateIn(sub, 120)

        val vocab = button(this, "Vocabulary + Favorites + Speak", true)
        val flash = button(this, "Flashcards Mode", false)
        val listen = button(this, "Listening Practice", true)
        val texts = button(this, "Short Chinese Texts", false)
        val quiz = button(this, "Level Test", true)
        val exam = button(this, "Official HSK Exam / Appointment", false)
        val back = button(this, "Back Home", false)

        val buttons = listOf(vocab, flash, listen, texts, quiz, exam, back)
        buttons.forEachIndexed { index, item ->
            root.addView(item, item.matchWrapMargin(this, bottom = if (index == buttons.lastIndex) 0 else 12))
            Ui.animateIn(item, (180L + index * 65L))
        }

        vocab.setOnClickListener { startActivity(Intent(this, WordsActivity::class.java).putExtra("level", level)) }
        flash.setOnClickListener { startActivity(Intent(this, FlashcardsActivity::class.java).putExtra("level", level)) }
        listen.setOnClickListener { startActivity(Intent(this, ListeningPracticeActivity::class.java).putExtra("level", level)) }
        texts.setOnClickListener { startActivity(Intent(this, TextsActivity::class.java).putExtra("level", level)) }
        quiz.setOnClickListener { startActivity(Intent(this, QuizActivity::class.java).putExtra("level", level)) }
        exam.setOnClickListener { startActivity(Intent(this, ExamActivity::class.java)) }
        back.setOnClickListener { finish() }

        setContentView(root)
    }
}
