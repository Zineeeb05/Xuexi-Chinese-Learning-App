package com.xuexi.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.*
import com.xuexi.app.Ui.addSpace
import com.xuexi.app.Ui.button
import com.xuexi.app.Ui.dp
import com.xuexi.app.Ui.edit
import com.xuexi.app.Ui.matchWrapMargin
import com.xuexi.app.Ui.subtitle
import com.xuexi.app.Ui.title

class AuthActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("xuexi_accounts", MODE_PRIVATE) }
    private var signUpMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.parseColor(Ui.RED)

        if (prefs.getString("current_user", null) != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        draw()
    }

    private fun draw() {
        val root = Ui.vertical(this, 24)
        root.gravity = Gravity.CENTER_HORIZONTAL

        val logo = ImageView(this).apply {
            setImageResource(resources.getIdentifier("logo_xuexi", "drawable", packageName))
            adjustViewBounds = true
        }
        root.addView(logo, LinearLayout.LayoutParams(dp(148), dp(148)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        addSpace(root, 10)
        root.addView(title(this, "Xuexi", 34f), title(this, "").matchWrapMargin(this))
        root.addView(subtitle(this, "Learn Chinese words, pinyin, characters, and English meaning."))
        addSpace(root, 20)

        val username = edit(this, "Username")
        val email = edit(this, "Email (only for sign up)")
        val password = edit(this, "Password").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        root.addView(username, username.matchWrapMargin(this, bottom = 10))
        if (signUpMode) root.addView(email, email.matchWrapMargin(this, bottom = 10))
        root.addView(password, password.matchWrapMargin(this, bottom = 16))

        val action = button(this, if (signUpMode) "Create Account" else "Log In", true)
        val switch = button(this, if (signUpMode) "I already have an account" else "Create new account", false)
        root.addView(action, action.matchWrapMargin(this, bottom = 10))
        root.addView(switch, switch.matchWrapMargin(this))

        val note = Ui.subtitle(this, "Accounts are saved offline on this phone using SharedPreferences.")
        root.addView(note, note.matchWrapMargin(this, top = 18))

        action.setOnClickListener {
            val u = username.text.toString().trim()
            val e = email.text.toString().trim()
            val p = password.text.toString()
            if (u.length < 3 || p.length < 4) {
                toast("Username must be 3+ letters and password 4+ letters.")
                return@setOnClickListener
            }
            if (signUpMode) {
                if (prefs.contains("pass_$u")) {
                    toast("This account already exists. Please log in.")
                    return@setOnClickListener
                }
                prefs.edit()
                    .putString("pass_$u", p)
                    .putString("email_$u", e)
                    .putString("current_user", u)
                    .apply()
                openHome()
            } else {
                val saved = prefs.getString("pass_$u", null)
                if (saved == p) {
                    prefs.edit().putString("current_user", u).apply()
                    openHome()
                } else {
                    toast("Wrong username or password.")
                }
            }
        }

        switch.setOnClickListener {
            signUpMode = !signUpMode
            draw()
        }

        setContentView(root)
    }

    private fun openHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
