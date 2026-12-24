package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.edit
import com.xuexi.app.Ui.matchWrapMargin

class ProfileActivity : Activity() {
    private val accounts by lazy { ProgressUtil.accountPrefs(this) }
    private val progress by lazy { ProgressUtil.progressPrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 20)
        root.gravity = Gravity.CENTER_HORIZONTAL
        scroll.addView(root)

        val logo = ImageView(this).apply {
            setImageResource(resources.getIdentifier("logo_xuexi", "drawable", packageName))
            adjustViewBounds = true
        }
        root.addView(logo, LinearLayout.LayoutParams(dp(128), dp(128)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        Ui.animateIn(logo, 0)

        val username = accounts.getString("current_user", "Student") ?: "Student"
        val savedName = progress.getString("profile_name", username) ?: username
        root.addView(Ui.title(this, "My Xuexi Profile", 30f))
        root.addView(Ui.subtitle(this, "Track your Chinese level, goal, and study progress."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 16))

        val form = Ui.card(this)
        form.addView(Ui.label(this, "Profile information", 20f, true))
        val nameInput = edit(this, "Your display name").apply { setText(savedName) }
        val goalSpinner = Spinner(this)
        val goals = listOf("HSK 1", "HSK 2", "HSK 3", "HSK 4")
        goalSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, goals)
        val savedGoal = progress.getString("target_hsk", "HSK 1") ?: "HSK 1"
        goalSpinner.setSelection(goals.indexOf(savedGoal).coerceAtLeast(0))
        val dailyGoal = edit(this, "Daily word goal, example: 10").apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(progress.getString("daily_goal", "10"))
        }
        form.addView(nameInput, nameInput.matchWrapMargin(this, top = 12, bottom = 10))
        form.addView(goalSpinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) })
        form.addView(dailyGoal, dailyGoal.matchWrapMargin(this, bottom = 10))
        val save = button(this, "Save Profile", true)
        save.setOnClickListener {
            progress.edit()
                .putString("profile_name", nameInput.text.toString().trim().ifBlank { username })
                .putString("target_hsk", goalSpinner.selectedItem.toString())
                .putString("daily_goal", dailyGoal.text.toString().ifBlank { "10" })
                .apply()
            Toast.makeText(this, "Profile saved.", Toast.LENGTH_SHORT).show()
            draw()
        }
        form.addView(save, save.matchWrapMargin(this, top = 6))
        root.addView(form, form.matchWrapMargin(this, bottom = 14))

        val stats = Ui.card(this)
        stats.addView(Ui.label(this, "Current level: ${ProgressUtil.currentLevelName(this)}", 21f, true))
        stats.addView(Ui.label(this, "Target: ${progress.getString("target_hsk", "HSK 1")}", 15f, false))
        addSpace(stats, 8)
        for (level in 1..4) {
            val total = AppData.words(level).size.coerceAtLeast(1)
            val learned = ProgressUtil.learnedCount(this, level)
            stats.addView(Ui.label(this, "HSK $level: $learned / $total words learned", 15f, true))
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = total
                progress = learned
            }
            stats.addView(bar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(12)).apply { setMargins(0, dp(5), 0, dp(10)) })
        }
        stats.addView(summaryText())
        root.addView(stats, stats.matchWrapMargin(this, bottom = 14))

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))

        setContentView(scroll)
    }

    private fun summaryText(): TextView {
        return Ui.label(
            this,
            "Total learned: ${ProgressUtil.totalLearned(this)} words\nFavorites: ${ProgressUtil.favoriteCount(this)}\nWriting practiced: ${ProgressUtil.practicedWritingCount(this)} characters\nStudy plan: ${ProgressUtil.completedStudyDays(this)} / 30 days\nLast study date: ${progress.getString("last_study_date", "Not saved")}",
            15f,
            false
        )
    }
}
