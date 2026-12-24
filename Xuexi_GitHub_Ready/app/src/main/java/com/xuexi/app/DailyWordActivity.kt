package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin
import java.util.Calendar

class DailyWordActivity : Activity() {
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }
    private lateinit var ttsSpeaker: TtsSpeaker
    private lateinit var word: Word

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        ttsSpeaker = TtsSpeaker(this)
        val all = ProgressUtil.allWords()
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        word = all[day % all.size]
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 22)
        root.gravity = Gravity.CENTER_HORIZONTAL

        val logo = ImageView(this).apply { setImageResource(resources.getIdentifier("logo_xuexi", "drawable", packageName)) }
        root.addView(logo, LinearLayout.LayoutParams(dp(118), dp(118)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        root.addView(Ui.title(this, "Word of the Day", 30f))
        root.addView(Ui.subtitle(this, ProgressUtil.today()), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 18))

        val card = Ui.card(this)
        card.gravity = Gravity.CENTER_HORIZONTAL
        card.addView(Ui.title(this, word.chinese, 56f))
        card.addView(Ui.label(this, word.pinyin, 22f, true))
        card.addView(Ui.label(this, word.english, 18f, false))
        root.addView(card, card.matchWrapMargin(this, bottom = 14))
        Ui.animateIn(card, 90)

        val speak = button(this, "Speak Chinese 🔊", true)
        val learned = button(this, "Mark as Learned", false)
        val fav = button(this, "Add to Favorites ★", false)
        val back = button(this, "Back Home", false)

        speak.setOnClickListener { speak(word.chinese) }
        learned.setOnClickListener {
            prefs.edit().putBoolean(ProgressUtil.learnedKey(word), true).putString("last_study_date", ProgressUtil.today()).apply()
            Toast.makeText(this, "Saved as learned.", Toast.LENGTH_SHORT).show()
        }
        fav.setOnClickListener {
            prefs.edit().putBoolean(ProgressUtil.favoriteKey(word), true).putString("last_study_date", ProgressUtil.today()).apply()
            Toast.makeText(this, "Added to favorites.", Toast.LENGTH_SHORT).show()
        }
        back.setOnClickListener { finish() }

        root.addView(speak, speak.matchWrapMargin(this, bottom = 10))
        root.addView(learned, learned.matchWrapMargin(this, bottom = 10))
        root.addView(fav, fav.matchWrapMargin(this, bottom = 10))
        addSpace(root, 8)
        root.addView(back, back.matchWrapMargin(this))
        setContentView(root)
    }

    private fun speak(text: String) {
        ttsSpeaker.speak(text, word.pinyin)
    }

    override fun onDestroy() {
        ttsSpeaker.shutdown()
        super.onDestroy()
    }
}
