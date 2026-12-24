package com.xuexi.app

import android.app.Activity
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProgressUtil {
    fun progressPrefs(activity: Activity): SharedPreferences =
        activity.getSharedPreferences("xuexi_progress", Activity.MODE_PRIVATE)

    fun accountPrefs(activity: Activity): SharedPreferences =
        activity.getSharedPreferences("xuexi_accounts", Activity.MODE_PRIVATE)

    fun learnedKey(word: Word): String = "learned_${word.level}_${word.chinese}"
    fun favoriteKey(word: Word): String = "favorite_${word.level}_${word.chinese}"
    fun reviewedKey(word: Word): String = "review_${word.level}_${word.chinese}"
    fun writingKey(char: String): String = "writing_$char"

    fun allWords(): List<Word> = (1..4).flatMap { AppData.words(it) }

    fun learnedCount(activity: Activity, level: Int): Int {
        val prefs = progressPrefs(activity)
        return AppData.words(level).count { prefs.getBoolean(learnedKey(it), false) }
    }

    fun favoriteCount(activity: Activity): Int {
        val prefs = progressPrefs(activity)
        return allWords().count { prefs.getBoolean(favoriteKey(it), false) }
    }

    fun reviewedCount(activity: Activity): Int {
        val prefs = progressPrefs(activity)
        return allWords().count { prefs.getBoolean(reviewedKey(it), false) }
    }

    fun totalLearned(activity: Activity): Int = (1..4).sumOf { learnedCount(activity, it) }

    fun completedStudyDays(activity: Activity): Int {
        val prefs = progressPrefs(activity)
        return (1..30).count { prefs.getBoolean("study_day_$it", false) }
    }

    fun practicedWritingCount(activity: Activity): Int {
        val prefs = progressPrefs(activity)
        return FeatureData.writingChars.count { prefs.getBoolean(writingKey(it), false) }
    }

    fun bestScore(activity: Activity, level: Int): Int =
        progressPrefs(activity).getInt("best_hsk_$level", 0)

    fun currentLevelName(activity: Activity): String {
        val learned = totalLearned(activity)
        return when {
            learned >= 450 -> "HSK 4 Explorer"
            learned >= 300 -> "HSK 3 Builder"
            learned >= 150 -> "HSK 2 Learner"
            learned >= 40 -> "HSK 1 Starter"
            else -> "New Chinese Learner"
        }
    }

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
