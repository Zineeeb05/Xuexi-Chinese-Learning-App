package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.matchWrapMargin

class ProgressTrackerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(Ui.RED)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        val root = Ui.vertical(this, 18)
        scroll.addView(root)
        root.addView(Ui.title(this, "Progress Tracker", 28f))
        root.addView(Ui.subtitle(this, "Your learned words, favorites, best test scores, and study plan progress."), Ui.subtitle(this, "").matchWrapMargin(this, bottom = 14))

        val overview = Ui.card(this)
        overview.addView(Ui.label(this, "Overall Level: ${ProgressUtil.currentLevelName(this)}", 21f, true))
        overview.addView(Ui.label(this, "Total learned words: ${ProgressUtil.totalLearned(this)} / ${ProgressUtil.allWords().size}\nFavorite words: ${ProgressUtil.favoriteCount(this)}\nReview words: ${ProgressUtil.reviewedCount(this)}\nWriting practice: ${ProgressUtil.practicedWritingCount(this)} / ${FeatureData.writingChars.size}\nStudy plan: ${ProgressUtil.completedStudyDays(this)} / 30 days", 15f, false))
        root.addView(overview, overview.matchWrapMargin(this, bottom = 12))

        for (level in 1..4) {
            val card = Ui.card(this)
            val total = AppData.words(level).size.coerceAtLeast(1)
            val learned = ProgressUtil.learnedCount(this, level)
            val percent = learned * 100 / total
            card.addView(Ui.label(this, "HSK $level Progress", 20f, true))
            card.addView(Ui.label(this, "$learned / $total words learned ($percent%)", 15f, false))
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100
                progress = percent
            }
            card.addView(bar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(14)).apply { setMargins(0, dp(8), 0, dp(8)) })
            card.addView(Ui.label(this, "Best quiz score: ${ProgressUtil.bestScore(this, level)} / 10", 15f, true))
            root.addView(card, card.matchWrapMargin(this, bottom = 10))
        }

        val back = button(this, "Back Home", false)
        back.setOnClickListener { finish() }
        root.addView(back, back.matchWrapMargin(this, bottom = 20))
        setContentView(scroll)
    }
}
