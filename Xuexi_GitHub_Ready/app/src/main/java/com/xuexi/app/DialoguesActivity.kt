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

class DialoguesActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "Chinese Dialogues", 28f))
        root.addView(Ui.subtitle(this, "Conversation practice for greetings, restaurant, shopping, school, travel, and HSK exam."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        FeatureData.dialogues.forEachIndexed { index, item ->
            val card = Ui.card(this)
            card.addView(Ui.smallPill(this, item.topic))
            card.addView(Ui.label(this, item.chinese, 22f, true))
            card.addView(Ui.label(this, item.pinyin, 15f, false))
            card.addView(Ui.label(this, item.english, 15f, false))
            root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) })
            Ui.animateIn(card, index * 50L)
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
