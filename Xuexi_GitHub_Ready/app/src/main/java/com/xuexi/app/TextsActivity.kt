package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class TextsActivity : Activity() {
    private var level = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        level = intent.getIntExtra("level", 1)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 16)
        root.addView(Ui.title(this, "HSK $level Reading", 26f), Ui.title(this, "").matchWrapMargin(this, bottom = 12))
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        for (text in AppData.texts(level)) {
            content.addView(textCard(text), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, dp(12))
            })
        }
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun textCard(item: ReadingText): LinearLayout {
        val card = Ui.card(this)
        card.addView(TextView(this).apply {
            text = item.chinese
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(Ui.BLACK))
            setLineSpacing(5f, 1.05f)
        })
        card.addView(TextView(this).apply {
            text = item.pinyin
            textSize = 15f
            setTextColor(Color.parseColor(Ui.RED))
            setPadding(0, dp(8), 0, dp(6))
            setLineSpacing(4f, 1.05f)
        })
        card.addView(TextView(this).apply {
            text = item.english
            textSize = 15f
            setTextColor(Color.parseColor(Ui.SOFT_BLACK))
            setLineSpacing(4f, 1.05f)
        })
        return card
    }
}
