package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.matchWrapMargin
import kotlin.random.Random

class QuizActivity : Activity() {
    private var level = 1
    private lateinit var words: List<Word>
    private var index = 0
    private var score = 0
    private val wrongAnswers = mutableListOf<String>()
    private val prefs by lazy { getSharedPreferences("xuexi_progress", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        words = AppData.words(level).shuffled().take(10)
        window.statusBarColor = Color.parseColor(Ui.RED)
        drawQuestion()
    }

    private fun drawQuestion() {
        if (index >= words.size) {
            drawResult()
            return
        }
        val root = Ui.vertical(this, 20)
        root.gravity = Gravity.CENTER_HORIZONTAL
        val word = words[index]
        val progress = "Question ${index + 1}/${words.size}"
        root.addView(Ui.smallPill(this, progress))
        addSpace(root, 18)
        root.addView(Ui.title(this, word.chinese, 44f))
        root.addView(Ui.subtitle(this, word.pinyin), Ui.subtitle(this, "").matchWrapMargin(this, top = 8, bottom = 24))
        root.addView(Ui.label(this, "Choose the correct English meaning:", 17f, true))
        addSpace(root, 12)

        val options = makeOptions(word)
        for (opt in options) {
            val b = button(this, opt, false)
            b.setOnClickListener {
                if (opt == word.english) {
                    score++
                    Toast.makeText(this, "Correct ✅", Toast.LENGTH_SHORT).show()
                } else {
                    wrongAnswers.add("${word.chinese}|${word.pinyin}|$opt|${word.english}|$level")
                    Toast.makeText(this, "Wrong. Correct: ${word.english}", Toast.LENGTH_SHORT).show()
                }
                index++
                drawQuestion()
            }
            root.addView(b, b.matchWrapMargin(this, bottom = 10))
        }
        setContentView(root)
    }

    private fun drawResult() {
        saveResult()
        val bestKey = "best_hsk_$level"
        val best = prefs.getInt(bestKey, 0)
        if (score > best) prefs.edit().putInt(bestKey, score).apply()
        val root = Ui.vertical(this, 24)
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.addView(Ui.title(this, "Test Finished", 30f))
        root.addView(
            Ui.subtitle(this, "HSK $level score: $score/${words.size}\nBest score: ${maxOf(best, score)}/${words.size}\nMistakes: ${wrongAnswers.size}"),
            Ui.subtitle(this, "").matchWrapMargin(this, top = 12, bottom = 24)
        )
        val retry = button(this, "Try Again", true)
        retry.setOnClickListener {
            index = 0
            score = 0
            wrongAnswers.clear()
            words = AppData.words(level).shuffled().take(10)
            drawQuestion()
        }
        val history = button(this, "Review History & Mistakes", false)
        history.setOnClickListener { startActivity(android.content.Intent(this, QuizHistoryActivity::class.java)) }
        val back = button(this, "Back", false)
        back.setOnClickListener { finish() }
        root.addView(retry, retry.matchWrapMargin(this, bottom = 10))
        root.addView(history, history.matchWrapMargin(this, bottom = 10))
        root.addView(back, back.matchWrapMargin(this))
        setContentView(root)
    }

    private fun saveResult() {
        val oldHistory = prefs.getString("quiz_history", "") ?: ""
        val line = "${ProgressUtil.today()} • HSK $level • Score $score/${words.size}"
        val oldMistakes = prefs.getString("mistakes", "") ?: ""
        val newMistakes = if (wrongAnswers.isEmpty()) oldMistakes else (oldMistakes + wrongAnswers.joinToString("\n", postfix = "\n"))
        prefs.edit()
            .putString("quiz_history", (oldHistory + line + "\n").lines().takeLast(30).joinToString("\n"))
            .putString("mistakes", newMistakes.lines().takeLast(80).joinToString("\n"))
            .putString("last_study_date", ProgressUtil.today())
            .apply()
    }

    private fun makeOptions(correct: Word): List<String> {
        val pool = AppData.words(level).filter { it.english != correct.english }.shuffled(Random(System.currentTimeMillis()))
        return (pool.take(3).map { it.english } + correct.english).shuffled()
    }
}
