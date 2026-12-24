package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.edit
import com.xuexi.app.Ui.matchWrapMargin

class ReminderActivity : Activity() {
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 24)
        root.gravity = Gravity.CENTER_HORIZONTAL

        val logo = ImageView(this).apply { setImageResource(resources.getIdentifier("logo_xuexi", "drawable", packageName)) }
        root.addView(logo, LinearLayout.LayoutParams(dp(118), dp(118)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        root.addView(Ui.title(this, "Study Reminder", 29f))
        root.addView(Ui.subtitle(this, "Save your preferred study time. This offline version stores the time inside the app."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 20))

        val time = edit(this, "Example: 20:00").apply {
            setText(prefs.getString("reminder_time", "20:00"))
            inputType = InputType.TYPE_CLASS_DATETIME
        }
        val note = edit(this, "Reminder note").apply { setText(prefs.getString("reminder_note", "Study 10 Chinese words today.")) }
        root.addView(time, time.matchWrapMargin(this, bottom = 10))
        root.addView(note, note.matchWrapMargin(this, bottom = 16))

        val save = button(this, "Save Reminder", true)
        save.setOnClickListener {
            prefs.edit().putString("reminder_time", time.text.toString()).putString("reminder_note", note.text.toString()).apply()
            Toast.makeText(this, "Reminder saved inside the app.", Toast.LENGTH_SHORT).show()
            draw()
        }
        val preview = Ui.card(this)
        preview.addView(Ui.label(this, "Saved Reminder", 20f, true))
        preview.addView(Ui.label(this, "Time: ${prefs.getString("reminder_time", "20:00")}\nNote: ${prefs.getString("reminder_note", "Study 10 Chinese words today.")}", 15f, false))
        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }

        root.addView(save, save.matchWrapMargin(this, bottom = 14))
        root.addView(preview, preview.matchWrapMargin(this, bottom = 14))
        root.addView(back, back.matchWrapMargin(this))
        setContentView(root)
    }
}
