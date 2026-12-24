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

class FavoritesActivity : Activity() {
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }
    private lateinit var ttsSpeaker: TtsSpeaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        ttsSpeaker = TtsSpeaker(this)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "My Favorite Words", 28f))
        root.addView(Ui.subtitle(this, "Difficult words you saved with the star button."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        val favorites = ProgressUtil.allWords().filter { prefs.getBoolean(ProgressUtil.favoriteKey(it), false) }
        if (favorites.isEmpty()) {
            val empty = Ui.card(this)
            empty.gravity = Gravity.CENTER_HORIZONTAL
            empty.addView(Ui.label(this, "No favorite words yet.", 18f, true))
            empty.addView(Ui.label(this, "Open Vocabulary and press Add to Favorites ★ on difficult words.", 15f, false))
            root.addView(empty, empty.matchWrapMargin(this, bottom = 14))
        } else {
            favorites.forEachIndexed { index, word ->
                val card = Ui.card(this)
                card.addView(Ui.label(this, "HSK ${word.level} • ${word.chinese}", 24f, true))
                card.addView(Ui.label(this, word.pinyin, 17f, true))
                card.addView(Ui.label(this, word.english, 15f, false))
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                val speak = button(this, "Speak", false)
                val remove = button(this, "Remove", false)
                speak.setOnClickListener { ttsSpeaker.speak(word.chinese, word.pinyin) }
                remove.setOnClickListener {
                    prefs.edit().putBoolean(ProgressUtil.favoriteKey(word), false).apply()
                    Toast.makeText(this, "Removed from favorites.", Toast.LENGTH_SHORT).show()
                    draw()
                }
                row.addView(speak, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, dp(8), dp(6), 0) })
                row.addView(remove, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(6), dp(8), 0, 0) })
                card.addView(row)
                root.addView(card, card.matchWrapMargin(this, bottom = 10))
                if (index < 10) Ui.animateIn(card, index * 45L)
            }
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 18))
        setContentView(scroll)
    }

    override fun onDestroy() {
        ttsSpeaker.shutdown()
        super.onDestroy()
    }
}
