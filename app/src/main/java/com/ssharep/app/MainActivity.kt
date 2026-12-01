package com.ssharep.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(13, 17, 26)
    private val card = Color.rgb(25, 32, 45)
    private val blue = Color.rgb(35, 120, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 170, 190)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(bg)
        root.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val scroll = ScrollView(this)

        val content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(20, 25, 20, 30)
        content.layoutDirection = View.LAYOUT_DIRECTION_RTL

        // Header
        val header = TextView(this)
        header.text = "S.Share.P"
        header.textSize = 30f
        header.setTextColor(white)
        header.typeface = Typeface.DEFAULT_BOLD
        header.gravity = Gravity.CENTER
        content.addView(header)

        val subtitle = TextView(this)
        subtitle.text = "نقل الملفات بسرعة وسهولة"
        subtitle.textSize = 15f
        subtitle.setTextColor(muted)
        subtitle.gravity = Gravity.CENTER
        subtitle.setPadding(0, 8, 0, 30)
        content.addView(subtitle)

        // Main logo
        val logo = TextView(this)
        logo.text = "S"
        logo.textSize = 55f
        logo.typeface = Typeface.DEFAULT_BOLD
        logo.setTextColor(white)
        logo.gravity = Gravity.CENTER
        logo.background = shape(blue, 35)
        val logoParams = LinearLayout.LayoutParams(130, 130)
        logoParams.gravity = Gravity.CENTER
        logoParams.bottomMargin = 30
        content.addView(logo, logoParams)

        // Send button
        content.addView(
            createButton(
                "➤   إرسال الملفات",
                blue
            ) {
                showMessage("سيتم تفعيل إرسال الملفات قريباً")
            }
        )

        // Receive button
        content.addView(
            createButton(
                "⬇   استقبال الملفات",
                Color.rgb(35, 45, 65)
            ) {
                showMessage("سيتم تفعيل استقبال الملفات قريباً")
            }
        )

        // Section title
        val section = TextView(this)
        section.text = "استكشف الملفات"
        section.textSize = 21f
        section.setTextColor(white)
        section.typeface = Typeface.DEFAULT_BOLD
        section.setPadding(0, 30, 0, 15)
        content.addView(section)

        // Categories
        addCategory(content, "📱", "التطبيقات APK")
        addCategory(content, "🖼️", "الصور")
        addCategory(content, "🎬", "الفيديوهات")
        addCategory(content, "🎵", "الموسيقى")
        addCategory(content, "📁", "المستندات")
        addCategory(content, "📦", "جميع الملفات")

        // History
        val history = TextView(this)
        history.text = "سجل عمليات النقل"
        history.textSize = 20f
        history.setTextColor(white)
        history.typeface = Typeface.DEFAULT_BOLD
        history.setPadding(0, 30, 0, 15)
        content.addView(history)

        val historyInfo = TextView(this)
        historyInfo.text = "لا توجد عمليات نقل حتى الآن"
        historyInfo.textSize = 15f
        historyInfo.setTextColor(muted)
        historyInfo.gravity = Gravity.CENTER
        historyInfo.setPadding(10, 25, 10, 25)
        historyInfo.background = shape(card, 18)
        content.addView(historyInfo)

        // Footer
        val footer = TextView(this)
        footer.text = "S.Share.P  •  Premium"
        footer.textSize = 13f
        footer.setTextColor(muted)
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, 35, 0, 10)
        content.addView(footer)

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1, 0, 1f
            )
        )

        setContentView(root)
    }

    private fun createButton(
        title: String,
        color: Int,
        action: () -> Unit
    ): TextView {

        val button = TextView(this)
        button.text = title
        button.textSize = 19f
        button.typeface = Typeface.DEFAULT_BOLD
        button.setTextColor(white)
        button.gravity = Gravity.CENTER
        button.background = shape(color, 18)
        button.setPadding(15, 22, 15, 22)

        val params = LinearLayout.LayoutParams(
            -1, -2
        )
        params.bottomMargin = 14

        button.setOnClickListener { action() }

        button.layoutParams = params
        return button
    }

    private fun addCategory(
        parent: LinearLayout,
        icon: String,
        title: String
    ) {
        val item = TextView(this)
        item.text = "$icon     $title       ›"
        item.textSize = 17f
        item.setTextColor(white)
        item.gravity = Gravity.CENTER_VERTICAL
        item.background = shape(card, 16)
        item.setPadding(20, 22, 20, 22)

        val params = LinearLayout.LayoutParams(
            -1, -2
        )
        params.bottomMargin = 10

        item.setOnClickListener {
            showMessage("سيتم تفعيل $title")
        }

        parent.addView(item, params)
    }

    private fun shape(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}