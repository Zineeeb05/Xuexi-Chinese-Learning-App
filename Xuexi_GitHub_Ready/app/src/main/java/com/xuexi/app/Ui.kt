package com.xuexi.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

object Ui {
    const val RED = "#E60026"
    const val DARK_RED = "#B00020"
    const val YELLOW = "#FFD23F"
    const val BLACK = "#111111"
    const val SOFT_BLACK = "#1C1C1C"
    const val WHITE = "#FFFFFF"
    const val OFF_WHITE = "#FFF8F8"
    const val GRAY = "#666666"

    private const val DARK_BG = "#111111"
    private const val DARK_CARD = "#1E1E1E"
    private const val DARK_TEXT = "#FFFFFF"
    private const val DARK_SUB = "#D6D6D6"

    fun Activity.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    fun isDark(activity: Activity): Boolean =
        activity.getSharedPreferences("xuexi_progress", Activity.MODE_PRIVATE).getBoolean("dark_mode", false)

    fun textColor(activity: Activity): String = if (isDark(activity)) DARK_TEXT else BLACK
    fun subTextColor(activity: Activity): String = if (isDark(activity)) DARK_SUB else GRAY
    fun bgColor(activity: Activity): String = if (isDark(activity)) DARK_BG else OFF_WHITE
    fun cardColor(activity: Activity): String = if (isDark(activity)) DARK_CARD else WHITE
    fun cardStroke(activity: Activity): String = if (isDark(activity)) "#333333" else "#F1D9D9"

    fun rounded(color: String, radius: Int = 18, strokeColor: String? = null, strokeWidth: Int = 1): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = radius.toFloat()
            strokeColor?.let { setStroke(strokeWidth, Color.parseColor(it)) }
        }
    }

    fun title(activity: Activity, text: String, size: Float = 30f): TextView = TextView(activity).apply {
        this.text = text
        textSize = size
        setTextColor(Color.parseColor(textColor(activity)))
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        includeFontPadding = false
    }

    fun subtitle(activity: Activity, text: String): TextView = TextView(activity).apply {
        this.text = text
        textSize = 15f
        setTextColor(Color.parseColor(subTextColor(activity)))
        gravity = Gravity.CENTER
        setLineSpacing(3f, 1.05f)
    }

    fun label(activity: Activity, text: String, size: Float = 16f, bold: Boolean = false): TextView = TextView(activity).apply {
        this.text = text
        textSize = size
        setTextColor(Color.parseColor(if (bold) textColor(activity) else if (isDark(activity)) DARK_SUB else BLACK))
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setLineSpacing(3f, 1.05f)
    }

    fun button(activity: Activity, text: String, primary: Boolean = true): TextView = TextView(activity).apply {
        this.text = text
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(activity.dp(18), activity.dp(14), activity.dp(18), activity.dp(14))
        setTextColor(Color.parseColor(if (primary) WHITE else RED))
        background = if (primary) rounded(RED, activity.dp(18)) else rounded(if (isDark(activity)) DARK_CARD else WHITE, activity.dp(18), RED, activity.dp(2))
        isClickable = true
        isFocusable = true
        minHeight = activity.dp(54)
    }

    fun smallPill(activity: Activity, text: String): TextView = TextView(activity).apply {
        this.text = text
        textSize = 12f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor(BLACK))
        setPadding(activity.dp(10), activity.dp(6), activity.dp(10), activity.dp(6))
        background = rounded(YELLOW, activity.dp(100))
    }

    fun edit(activity: Activity, hintText: String): EditText = EditText(activity).apply {
        hint = hintText
        textSize = 15f
        setSingleLine(true)
        setPadding(activity.dp(16), activity.dp(12), activity.dp(16), activity.dp(12))
        background = rounded(if (isDark(activity)) DARK_CARD else WHITE, activity.dp(16), if (isDark(activity)) "#444444" else "#EEEEEE", activity.dp(1))
        setTextColor(Color.parseColor(textColor(activity)))
        setHintTextColor(Color.parseColor(if (isDark(activity)) "#AAAAAA" else "#999999"))
    }

    fun vertical(activity: Activity, padding: Int = 20): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(activity.dp(padding), activity.dp(padding), activity.dp(padding), activity.dp(padding))
        background = rounded(bgColor(activity), 0)
    }

    fun card(activity: Activity): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardColor(activity), activity.dp(22), cardStroke(activity), activity.dp(1))
        setPadding(activity.dp(16), activity.dp(14), activity.dp(16), activity.dp(14))
        elevation = activity.dp(2).toFloat()
    }

    fun addSpace(parent: LinearLayout, h: Int) {
        Space(parent.context).also { parent.addView(it, LinearLayout.LayoutParams(1, (parent.context as Activity).dp(h))) }
    }

    fun View.matchWrap(): LinearLayout.LayoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    fun View.matchWrapMargin(activity: Activity, top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, activity.dp(top), 0, activity.dp(bottom))
        }

    fun animateIn(view: View, delayMs: Long = 0L) {
        view.alpha = 0f
        view.translationY = 28f
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(420L)
            .setStartDelay(delayMs)
            .start()
    }
}
