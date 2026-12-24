package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class StudyPlanActivity : Activity() {
    private val prefs by lazy { ProgressUtil.progressPrefs(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "30-Day HSK Study Plan", 28f))
        root.addView(Ui.subtitle(this, "Follow the plan, mark days complete, and track your consistency."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        val top = Ui.card(this)
        top.addView(Ui.label(this, "Completed: ${ProgressUtil.completedStudyDays(this)} / 30 days", 20f, true))
        top.addView(Ui.label(this, "Daily goal: ${prefs.getString("daily_goal", "10")} words", 15f, false))
        root.addView(top, top.matchWrapMargin(this, bottom = 12))

        FeatureData.studyPlan.forEach { item ->
            val done = prefs.getBoolean("study_day_${item.day}", false)
            val card = Ui.card(this)
            card.addView(Ui.smallPill(this, if (done) "Done" else "Day ${item.day}"))
            card.addView(Ui.label(this, item.title, 20f, true))
            card.addView(Ui.label(this, item.task, 15f, false))
            val mark = button(this, if (done) "Remove Complete" else "Mark Day Complete", false)
            mark.setOnClickListener {
                prefs.edit().putBoolean("study_day_${item.day}", !done).putString("last_study_date", ProgressUtil.today()).apply()
                Toast.makeText(this, if (done) "Day unchecked." else "Day completed.", Toast.LENGTH_SHORT).show()
                draw()
            }
            card.addView(mark, mark.matchWrapMargin(this, top = 8))
            root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) })
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
