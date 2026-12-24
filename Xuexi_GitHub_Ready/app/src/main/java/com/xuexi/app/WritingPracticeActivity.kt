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
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class WritingPracticeActivity : Activity() {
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

        root.addView(Ui.title(this, "Writing Practice", 28f))
        root.addView(Ui.subtitle(this, "Practice characters on paper. Mark each character after writing it 5 times."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        val tips = Ui.card(this)
        tips.addView(Ui.label(this, "Stroke Order Tips", 20f, true))
        tips.addView(Ui.label(this, "1. Write from top to bottom.\n2. Write from left to right.\n3. Horizontal stroke usually comes before vertical stroke.\n4. Practice slowly and keep the character inside an invisible square.", 15f, false))
        root.addView(tips, tips.matchWrapMargin(this, bottom = 14))

        FeatureData.writingChars.forEachIndexed { index, char ->
            val done = prefs.getBoolean(ProgressUtil.writingKey(char), false)
            val card = Ui.card(this)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(Ui.title(this, char, 42f), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(Ui.smallPill(this, if (done) "Done" else "Write 5x"))
            card.addView(row)
            val mark = button(this, if (done) "Remove Done" else "Mark Practiced", false)
            mark.setOnClickListener {
                prefs.edit().putBoolean(ProgressUtil.writingKey(char), !done).putString("last_study_date", ProgressUtil.today()).apply()
                Toast.makeText(this, if (done) "Removed." else "Writing practice saved.", Toast.LENGTH_SHORT).show()
                draw()
            }
            card.addView(mark, mark.matchWrapMargin(this, top = 8))
            root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) })
            if (index < 10) Ui.animateIn(card, index * 35L)
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
