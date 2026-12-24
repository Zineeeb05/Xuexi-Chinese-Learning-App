package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class QuizHistoryActivity : Activity() {
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "Quiz History & Mistakes", 28f))
        root.addView(Ui.subtitle(this, "Review your latest scores and wrong answers."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        val history = prefs.getString("quiz_history", "") ?: ""
        val historyCard = Ui.card(this)
        historyCard.addView(Ui.label(this, "Score History", 21f, true))
        if (history.isBlank()) {
            historyCard.addView(Ui.label(this, "No quiz history yet. Take a Level Test first.", 15f, false))
        } else {
            history.trim().lines().takeLast(12).reversed().forEach { line ->
                historyCard.addView(Ui.label(this, line, 15f, false))
            }
        }
        root.addView(historyCard, historyCard.matchWrapMargin(this, bottom = 12))

        val mistakes = prefs.getString("mistakes", "") ?: ""
        val mistakeCard = Ui.card(this)
        mistakeCard.addView(Ui.label(this, "Mistake Review", 21f, true))
        if (mistakes.isBlank()) {
            mistakeCard.addView(Ui.label(this, "No saved mistakes. Wrong answers will appear here after tests.", 15f, false))
        } else {
            mistakes.trim().lines().takeLast(20).reversed().forEach { line ->
                val parts = line.split("|")
                val text = if (parts.size >= 5) {
                    "HSK ${parts[4]} • ${parts[0]} (${parts[1]})\nYour answer: ${parts[2]}\nCorrect: ${parts[3]}"
                } else line
                mistakeCard.addView(Ui.label(this, text, 15f, false), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(8)) })
            }
        }
        val clear = button(this, "Clear History & Mistakes", false)
        clear.setOnClickListener {
            prefs.edit().remove("quiz_history").remove("mistakes").apply()
            Toast.makeText(this, "History cleared.", Toast.LENGTH_SHORT).show()
            draw()
        }
        mistakeCard.addView(clear, clear.matchWrapMargin(this, top = 8))
        root.addView(mistakeCard, mistakeCard.matchWrapMargin(this, bottom = 12))

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
