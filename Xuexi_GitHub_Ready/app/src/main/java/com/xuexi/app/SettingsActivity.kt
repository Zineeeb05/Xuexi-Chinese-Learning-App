package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Toast
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.matchWrapMargin

class SettingsActivity : Activity() {
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 24)
        root.gravity = Gravity.CENTER_HORIZONTAL
        val dark = prefs.getBoolean("dark_mode", false)

        root.addView(Ui.title(this, "App Settings", 29f))
        root.addView(Ui.subtitle(this, "Customize your Xuexi study experience."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 20))

        val card = Ui.card(this)
        card.addView(Ui.label(this, "Display Mode", 21f, true))
        card.addView(Ui.label(this, if (dark) "Current mode: Dark Mode" else "Current mode: Light Mode", 16f, false))
        val toggle = button(this, if (dark) "Switch to Light Mode" else "Switch to Dark Mode", true)
        toggle.setOnClickListener {
            prefs.edit().putBoolean("dark_mode", !dark).apply()
            Toast.makeText(this, "Mode saved. Reopen screens to see the new style.", Toast.LENGTH_SHORT).show()
            draw()
        }
        card.addView(toggle, toggle.matchWrapMargin(this, top = 12))
        root.addView(card, card.matchWrapMargin(this, bottom = 14))

        val reset = button(this, "Reset Learning Progress", false)
        reset.setOnClickListener {
            prefs.edit().clear().apply()
            Toast.makeText(this, "Learning progress reset.", Toast.LENGTH_SHORT).show()
            draw()
        }
        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(reset, reset.matchWrapMargin(this, bottom = 10))
        root.addView(back, back.matchWrapMargin(this))
        setContentView(root)
    }
}
