package com.xuexi.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class MainActivity : Activity() {
    private val accounts by lazy { getSharedPreferences("xuexi_accounts", MODE_PRIVATE) }
    private val progress by lazy { getSharedPreferences("xuexi_progress", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val outer = Ui.vertical(this, 0)
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 20)
        root.gravity = Gravity.CENTER_HORIZONTAL
        scroll.addView(root)

        val user = progress.getString("profile_name", accounts.getString("current_user", "Student")) ?: "Student"
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(this).apply {
            setImageResource(resources.getIdentifier("logo_xuexi", "drawable", packageName))
            adjustViewBounds = true
        }
        top.addView(logo, LinearLayout.LayoutParams(dp(92), dp(92)))
        val names = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        names.addView(Ui.label(this, "Welcome, $user", 23f, true))
        names.addView(Ui.label(this, ProgressUtil.currentLevelName(this), 15f, true))
        names.addView(Ui.label(this, "Learn Chinese with pinyin, characters, tests, and HSK planning", 13f, false))
        top.addView(names, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(top, top.matchWrapMargin(this, bottom = 16))
        Ui.animateIn(top, 0)

        val profileCard = featureCard(
            "My Profile & Level",
            "Create your profile • target HSK • progress summary",
            "Profile"
        ) { startActivity(Intent(this, ProfileActivity::class.java)) }
        root.addView(profileCard, profileCard.matchWrapMargin(this, bottom = 12))

        val progressCard = featureCard(
            "Progress Tracker",
            "Learned words • best scores • favorites • writing progress",
            "Track"
        ) { startActivity(Intent(this, ProgressTrackerActivity::class.java)) }
        root.addView(progressCard, progressCard.matchWrapMargin(this, bottom = 12))

        val dailyCard = featureCard(
            "Word of the Day",
            "Daily Chinese word with pinyin, English, favorite, and speaking",
            "Today"
        ) { startActivity(Intent(this, DailyWordActivity::class.java)) }
        root.addView(dailyCard, dailyCard.matchWrapMargin(this, bottom = 12))

        val examCard = featureCard(
            "HSK Exam Center",
            "Offline appointment plan • rules • checklist • official website later",
            "Exam"
        ) { startActivity(Intent(this, ExamActivity::class.java)) }
        root.addView(examCard, examCard.matchWrapMargin(this, bottom = 12))

        for (level in 1..4) {
            val card = levelCard(level)
            root.addView(card, card.matchWrapMargin(this, bottom = 12))
            Ui.animateIn(card, (110L + level * 70L))
        }

        val toolsTitle = Ui.label(this, "Learning Tools", 22f, true)
        root.addView(toolsTitle, toolsTitle.matchWrapMargin(this, top = 6, bottom = 10))

        val tools = listOf(
            Triple("Favorite Words", "Review difficult words saved with ★", Intent(this, FavoritesActivity::class.java)),
            Triple("Mini Grammar Lessons", "HSK 1–4 grammar cards and example sentences", Intent(this, GrammarActivity::class.java)),
            Triple("Chinese Dialogues", "Greetings, restaurant, shopping, school, travel, HSK", Intent(this, DialoguesActivity::class.java)),
            Triple("Writing Practice", "Practice important Chinese characters", Intent(this, WritingPracticeActivity::class.java)),
            Triple("Quiz History & Mistakes", "See scores and wrong answers", Intent(this, QuizHistoryActivity::class.java)),
            Triple("30-Day Study Plan", "Daily HSK study roadmap", Intent(this, StudyPlanActivity::class.java)),
            Triple("Achievement Badges", "Unlock learning achievements", Intent(this, AchievementsActivity::class.java)),
            Triple("Study Reminder", "Save preferred study time", Intent(this, ReminderActivity::class.java)),
            Triple("Settings", "Light / dark mode and reset progress", Intent(this, SettingsActivity::class.java))
        )

        tools.forEachIndexed { index, item ->
            val card = featureCard(item.first, item.second, "Open") { startActivity(item.third) }
            root.addView(card, card.matchWrapMargin(this, bottom = 10))
            if (index < 8) Ui.animateIn(card, 420L + index * 45L)
        }

        addSpace(root, 8)
        val logout = button(this, "Log out", false)
        logout.setOnClickListener {
            accounts.edit().remove("current_user").apply()
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
        }
        root.addView(logout, logout.matchWrapMargin(this, bottom = 20))
        Ui.animateIn(logout, 820)

        outer.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(outer)
    }

    private fun featureCard(title: String, subtitle: String, pillText: String, action: () -> Unit): LinearLayout {
        val card = Ui.card(this)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val textBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textBox.addView(Ui.label(this, title, 21f, true))
        textBox.addView(Ui.label(this, subtitle, 14f, false))
        row.addView(textBox, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(Ui.smallPill(this, pillText))
        card.addView(row)
        card.setOnClickListener { action() }
        return card
    }

    private fun levelCard(level: Int): LinearLayout {
        val words = AppData.words(level).size
        val learned = ProgressUtil.learnedCount(this, level)
        return featureCard(
            "HSK $level",
            "$learned / $words learned • words • flashcards • listening • quiz",
            "Start"
        ) { startActivity(Intent(this, LevelActivity::class.java).putExtra("level", level)) }
    }
}
