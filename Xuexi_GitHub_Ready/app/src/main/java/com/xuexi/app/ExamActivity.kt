package com.xuexi.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class ExamActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("hsk_offline_appointment", MODE_PRIVATE)
    }

    private val red = "#E4002B"
    private val yellow = "#FFD21E"
    private val black = "#111111"
    private val softBlack = "#333333"
    private val white = "#FFFFFF"
    private val light = "#F7F7F7"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor(red)
        draw()
    }

    private fun draw() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.parseColor(light))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
        }

        scroll.addView(
            root,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(title("HSK Exam Center", 28f))
        root.addView(space(8))

        root.addView(
            normalText(
                "Offline mode: the real HSK appointment must be booked on the official ChineseTest server, so it needs internet later. This page works offline for planning, checklist, rules, and saved exam information.",
                15f
            )
        )

        root.addView(space(18))

        val formCard = card()
        formCard.addView(sectionTitle("Save Your HSK Appointment Plan"))

        val levelSpinner = Spinner(this)
        val levels = listOf("HSK 1", "HSK 2", "HSK 3", "HSK 4")
        levelSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            levels
        )

        val savedLevel = prefs.getString("level", "HSK 1") ?: "HSK 1"
        levelSpinner.setSelection(levels.indexOf(savedLevel).coerceAtLeast(0))

        val countryCity = input("Country / City", prefs.getString("city", "") ?: "")
        val testCenter = input("Test center name", prefs.getString("center", "") ?: "")
        val examDate = input("Exam date example: 2026-07-20", prefs.getString("date", "") ?: "")
        val accountEmail = input("ChineseTest account email", prefs.getString("email", "") ?: "")
        val notes = input("Notes", prefs.getString("notes", "") ?: "")
        notes.minLines = 3
        notes.gravity = Gravity.TOP

        formCard.addView(label("HSK Level"))
        formCard.addView(levelSpinner, fullParams())

        formCard.addView(label("Country / City"))
        formCard.addView(countryCity, fullParams())

        formCard.addView(label("Test Center"))
        formCard.addView(testCenter, fullParams())

        formCard.addView(label("Exam Date"))
        formCard.addView(examDate, fullParams())

        formCard.addView(label("ChineseTest Account Email"))
        formCard.addView(accountEmail, fullParams())

        formCard.addView(label("Notes"))
        formCard.addView(notes, fullParams())

        val saveButton = mainButton("Save Appointment Plan")
        saveButton.setOnClickListener {
            prefs.edit()
                .putString("level", levelSpinner.selectedItem.toString())
                .putString("city", countryCity.text.toString())
                .putString("center", testCenter.text.toString())
                .putString("date", examDate.text.toString())
                .putString("email", accountEmail.text.toString())
                .putString("notes", notes.text.toString())
                .apply()

            Toast.makeText(this, "Appointment plan saved offline.", Toast.LENGTH_LONG).show()
            draw()
        }

        formCard.addView(saveButton, fullParams())
        root.addView(formCard)

        root.addView(space(14))

        val infoCard = card()
        infoCard.addView(sectionTitle("Important HSK Options"))

        val stepsButton = secondButton("How to Book the HSK Exam")
        stepsButton.setOnClickListener {
            showInfoDialog(
                "How to Book the HSK Exam",
                """
                1. Open the official ChineseTest website when internet is available.
                2. Create an account or log in.
                3. Choose HSK.
                4. Choose your HSK level.
                5. Choose country, city, and test center.
                6. Choose an available exam date.
                7. Fill in your personal information.
                8. Upload a photo if required.
                9. Confirm registration.
                10. Pay if the test center requires online payment.
                11. Before exam day, download or print the admission ticket.
                """.trimIndent()
            )
        }

        val checklistButton = secondButton("Exam Day Checklist")
        checklistButton.setOnClickListener {
            showInfoDialog(
                "Exam Day Checklist",
                """
                Bring these things:

                • Passport or valid ID
                • Admission ticket
                • Pencil and eraser if paper exam
                • Water
                • Test center address
                • Arrive early

                Do not bring cheating materials, notes, or unauthorized devices.
                """.trimIndent()
            )
        }

        val scoreButton = secondButton("HSK 1–4 Passing Scores")
        scoreButton.setOnClickListener {
            showInfoDialog(
                "HSK Passing Scores",
                """
                HSK 1:
                Passing score: 120 / 200

                HSK 2:
                Passing score: 120 / 200

                HSK 3:
                Passing score: 180 / 300

                HSK 4:
                Passing score: 180 / 300
                """.trimIndent()
            )
        }

        val websiteButton = secondButton("Open Official Website Later")
        websiteButton.setOnClickListener {
            showWebsiteDialog()
        }

        val resultsButton = secondButton("Results / Certificate Reminder")
        resultsButton.setOnClickListener {
            showInfoDialog(
                "Results / Certificate Reminder",
                """
                After the exam, use the official ChineseTest website to:

                • Check your score
                • Verify certificate information
                • Request extra score reports when available
                • Review exam service information

                Save your admission ticket and ID information because you may need them for score services.
                """.trimIndent()
            )
        }

        infoCard.addView(stepsButton, fullParams())
        infoCard.addView(checklistButton, fullParams())
        infoCard.addView(scoreButton, fullParams())
        infoCard.addView(resultsButton, fullParams())
        infoCard.addView(websiteButton, fullParams())

        root.addView(infoCard)

        root.addView(space(14))

        val savedCard = card()
        savedCard.addView(sectionTitle("Saved Plan"))

        savedCard.addView(
            normalText(
                """
                Level: ${prefs.getString("level", "Not saved")}
                City: ${prefs.getString("city", "Not saved")}
                Center: ${prefs.getString("center", "Not saved")}
                Date: ${prefs.getString("date", "Not saved")}
                Email: ${prefs.getString("email", "Not saved")}
                Notes: ${prefs.getString("notes", "Not saved")}
                """.trimIndent(),
                15f
            )
        )

        val clearButton = secondButton("Clear Saved Plan")
        clearButton.setOnClickListener {
            prefs.edit().clear().apply()
            Toast.makeText(this, "Saved plan cleared.", Toast.LENGTH_SHORT).show()
            draw()
        }
        savedCard.addView(clearButton, fullParams())

        root.addView(savedCard)

        root.addView(space(14))

        val backButton = mainButton("Back Home")
        backButton.setOnClickListener { finish() }
        root.addView(backButton, fullParams())

        setContentView(scroll)
        animateCards(root)
    }

    private fun openOfficialWebsite() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.chinesetest.cn/hsk"))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No browser found.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showInfoDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showWebsiteDialog() {
        AlertDialog.Builder(this)
            .setTitle("Internet Required")
            .setMessage(
                "Real HSK booking cannot work offline.\n\nWhen your phone or emulator has internet, press Open and the app will open the official ChineseTest HSK website.\n\nhttps://www.chinesetest.cn/hsk"
            )
            .setPositiveButton("Open") { _, _ -> openOfficialWebsite() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun animateCards(root: LinearLayout) {
        for (i in 0 until root.childCount) {
            val child = root.getChildAt(i)
            child.alpha = 0f
            child.translationY = dp(20).toFloat()
            child.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .setStartDelay(i * 70L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun title(text: String, size: Float): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(black))
        }
    }

    private fun sectionTitle(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(red))
            setPadding(0, 0, 0, dp(10))
        }
    }

    private fun normalText(text: String, size: Float): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(Color.parseColor(softBlack))
            setLineSpacing(4f, 1f)
        }
    }

    private fun label(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(black))
            setPadding(0, dp(10), 0, dp(4))
        }
    }

    private fun input(hint: String, value: String): EditText {
        return EditText(this).apply {
            this.hint = hint
            setText(value)
            textSize = 15f
            setTextColor(Color.parseColor(black))
            setHintTextColor(Color.GRAY)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(Color.WHITE)
                setStroke(dp(1), Color.parseColor("#DDDDDD"))
            }
        }
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor(white))
                setStroke(dp(1), Color.parseColor("#EEEEEE"))
            }
            elevation = dp(3).toFloat()
        }
    }

    private fun mainButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.parseColor(red))
            }
        }
    }

    private fun secondButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor(black))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.parseColor(yellow))
            }
        }
    }

    private fun fullParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, dp(8))
        }
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(height)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
