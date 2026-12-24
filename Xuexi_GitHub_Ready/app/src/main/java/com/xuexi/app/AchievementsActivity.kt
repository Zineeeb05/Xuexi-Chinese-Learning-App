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

class AchievementsActivity : Activity() {
    private val progress by lazy { ProgressUtil.progressPrefs(this) }
    private val exam by lazy { getSharedPreferences("hsk_offline_appointment", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "Achievement Badges", 28f))
        root.addView(Ui.subtitle(this, "Unlock badges as you learn Chinese."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        val learned = ProgressUtil.totalLearned(this)
        val fav = ProgressUtil.favoriteCount(this)
        val days = ProgressUtil.completedStudyDays(this)
        val writing = ProgressUtil.practicedWritingCount(this)
        val history = progress.getString("quiz_history", "") ?: ""
        val savedProfile = progress.getString("profile_name", null) != null
        val savedExam = exam.getString("date", "").orEmpty().isNotBlank()

        val badges = listOf(
            Triple("New Chinese Learner", "Create an account and open the app.", true),
            Triple("Profile Ready", "Save your profile and target HSK level.", savedProfile),
            Triple("First 10 Words", "Learn 10 Chinese words.", learned >= 10),
            Triple("50 Words Learned", "Learn 50 words.", learned >= 50),
            Triple("HSK 1 Starter", "Learn 40+ words.", learned >= 40),
            Triple("Favorite Collector", "Save 10 favorite words.", fav >= 10),
            Triple("First Quiz", "Finish your first level test.", history.isNotBlank()),
            Triple("Writing Beginner", "Practice 10 characters.", writing >= 10),
            Triple("Study Streak Builder", "Complete 7 study-plan days.", days >= 7),
            Triple("30-Day Finisher", "Complete the 30-day study plan.", days >= 30),
            Triple("Exam Planner", "Save your HSK exam appointment plan.", savedExam),
            Triple("HSK 4 Explorer", "Reach 450 learned words.", learned >= 450)
        )

        badges.forEachIndexed { index, badge ->
            val card = Ui.card(this)
            card.addView(Ui.smallPill(this, if (badge.third) "Unlocked" else "Locked"))
            card.addView(Ui.label(this, if (badge.third) "🏆 ${badge.first}" else "🔒 ${badge.first}", 21f, true))
            card.addView(Ui.label(this, badge.second, 15f, false))
            root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) })
            Ui.animateIn(card, index * 45L)
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
