package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.edit
import com.xuexi.app.Ui.matchWrapMargin

class WordsActivity : Activity() {

    private var level = 1
    private lateinit var list: LinearLayout
    private var currentQuery = ""
    private lateinit var ttsSpeaker: TtsSpeaker

    private val progressPrefs by lazy {
        getSharedPreferences("xuexi_progress", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        ttsSpeaker = TtsSpeaker(this)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 16)
        root.addView(
            Ui.title(this, "HSK $level Vocabulary", 26f),
            Ui.title(this, "").matchWrapMargin(this, bottom = 12)
        )

        val search = edit(this, "Search Chinese, pinyin, or English")
        root.addView(search, search.matchWrapMargin(this, bottom = 12))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(
            list,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString().orEmpty()
                render(currentQuery)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        render("")
        setContentView(root)
    }

    private fun render(query: String) {
        list.removeAllViews()

        val q = query.trim().lowercase()
        val words = AppData.words(level).filter {
            q.isBlank() ||
                it.chinese.contains(q) ||
                it.pinyin.lowercase().contains(q) ||
                it.english.lowercase().contains(q)
        }

        for ((index, word) in words.withIndex()) {
            val card = wordCard(word, index)
            list.addView(
                card,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, dp(10))
                }
            )
            if (index < 12) Ui.animateIn(card, (index * 35).toLong())
        }

        if (words.isEmpty()) {
            list.addView(Ui.subtitle(this, "No words found."))
        }
    }

    private fun wordCard(word: Word, index: Int): LinearLayout {
        val card = Ui.card(this)

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val chinese = TextView(this).apply {
            text = word.chinese
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(if (Ui.isDark(this@WordsActivity)) Ui.WHITE else Ui.BLACK))
        }

        val learnedKey = ProgressUtil.learnedKey(word)
        val favoriteKey = ProgressUtil.favoriteKey(word)
        val learned = progressPrefs.getBoolean(learnedKey, false)
        val favorite = progressPrefs.getBoolean(favoriteKey, false)

        val pill = Ui.smallPill(this, if (learned) "Learned" else "Word ${index + 1}")

        top.addView(
            chinese,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        top.addView(pill)
        card.addView(top)

        card.addView(TextView(this).apply {
            text = word.pinyin
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(Ui.RED))
        })

        card.addView(TextView(this).apply {
            text = word.english
            textSize = 15f
            setTextColor(Color.parseColor(if (Ui.isDark(this@WordsActivity)) "#DDDDDD" else Ui.SOFT_BLACK))
            setPadding(0, dp(4), 0, dp(6))
        })

        val speak = Ui.button(this, "Speak 🔊", false)
        speak.textSize = 13f
        speak.setOnClickListener {
            ttsSpeaker.speak(word.chinese, word.pinyin)
        }

        val mark = Ui.button(this, if (learned) "Remove Learned" else "Mark Learned", false)
        mark.textSize = 13f
        mark.setOnClickListener {
            progressPrefs.edit()
                .putBoolean(learnedKey, !learned)
                .putString("last_study_date", ProgressUtil.today())
                .apply()
            render(currentQuery)
        }

        val fav = Ui.button(this, if (favorite) "Unfavorite ★" else "Add Favorite ★", false)
        fav.textSize = 13f
        fav.setOnClickListener {
            progressPrefs.edit()
                .putBoolean(favoriteKey, !favorite)
                .putString("last_study_date", ProgressUtil.today())
                .apply()
            Toast.makeText(this, if (favorite) "Removed from favorites." else "Added to favorites.", Toast.LENGTH_SHORT).show()
            render(currentQuery)
        }

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(speak, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, dp(8), dp(4), 0) })
        row.addView(mark, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(4), dp(8), dp(4), 0) })
        row.addView(fav, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(4), dp(8), 0, 0) })
        card.addView(row)

        return card
    }

    override fun onDestroy() {
        ttsSpeaker.shutdown()
        super.onDestroy()
    }
}
