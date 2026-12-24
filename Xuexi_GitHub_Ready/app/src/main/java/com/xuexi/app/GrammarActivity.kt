package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class GrammarActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "Mini Grammar Lessons", 28f))
        root.addView(Ui.subtitle(this, "Simple HSK 1–4 grammar patterns with Chinese, pinyin, and English."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        FeatureData.grammarLessons.forEachIndexed { index, lesson ->
            val card = Ui.card(this)
            card.addView(Ui.smallPill(this, "HSK ${lesson.level}"))
            card.addView(Ui.label(this, lesson.title, 21f, true))
            card.addView(Ui.label(this, "Pattern: ${lesson.pattern}", 16f, true))
            card.addView(Ui.label(this, lesson.chinese, 25f, true))
            card.addView(Ui.label(this, lesson.pinyin, 16f, false))
            card.addView(Ui.label(this, lesson.english, 15f, false))
            root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) })
            if (index < 10) Ui.animateIn(card, index * 45L)
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
