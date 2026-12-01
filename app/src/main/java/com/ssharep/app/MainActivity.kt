package com.ssharep.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.net.Uri
import android.database.Cursor
import android.provider.OpenableColumns

class MainActivity : Activity() {

    private val bg = Color.rgb(13, 17, 26)
    private val card = Color.rgb(25, 32, 45)
    private val blue = Color.rgb(35, 120, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 170, 190)

    private val selectedFiles = mutableListOf<Uri>()
    private lateinit var historyInfo: TextView

    companion object {
        private const val PICK_FILES = 1001
    }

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

        content.addView(
            createButton("➤   إرسال الملفات", blue) {
                openPicker("*/*")
            }
        )

        content.addView(
            createButton("⬇   استقبال الملفات", Color.rgb(35, 45, 65)) {
                showMessage("ميزة استقبال الملفات ستكون في المرحلة التالية")
            }
        )

        val section = createTitle("استكشف الملفات")
        content.addView(section)

        addCategory(content, "📱", "التطبيقات APK",
            "application/vnd.android.package-archive")

        addCategory(content, "🖼️", "الصور", "image/*")
        addCategory(content, "🎬", "الفيديوهات", "video/*")
        addCategory(content, "🎵", "الموسيقى", "audio/*")
        addCategory(content, "📁", "المستندات", "application/pdf")
        addCategory(content, "📦", "جميع الملفات", "*/*")

        content.addView(createTitle("الملفات المحددة"))

        historyInfo = TextView(this)
        historyInfo.text = "لم يتم اختيار أي ملفات"
        historyInfo.textSize = 15f
        historyInfo.setTextColor(muted)
        historyInfo.gravity = Gravity.CENTER
        historyInfo.setPadding(10, 25, 10, 25)
        historyInfo.background = shape(card, 18)
        content.addView(historyInfo)

        content.addView(
            createButton("إلغاء التحديد", Color.rgb(65, 70, 85)) {
                selectedFiles.clear()
                updateSelectedFiles()
            }
        )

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
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)
    }

    private fun openPicker(mimeType: String) {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.type = mimeType
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)

            startActivityForResult(
                Intent.createChooser(intent, "اختر الملفات"),
                PICK_FILES
            )
        } catch (e: Exception) {
            showMessage("تعذر فتح مدير الملفات")
        }
    }

    @Deprecated("Deprecated Android callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_FILES &&
            resultCode == RESULT_OK &&
            data != null
        ) {
            selectedFiles.clear()

            val clipData = data.clipData

            if (clipData != null) {
                for (i in 0 until clipData.itemCount) {
                    selectedFiles.add(clipData.getItemAt(i).uri)
                }
            } else {
                data.data?.let {
                    selectedFiles.add(it)
                }
            }

            updateSelectedFiles()
        }
    }

    private fun updateSelectedFiles() {
        historyInfo.text =
            if (selectedFiles.isEmpty()) {
                "لم يتم اختيار أي ملفات"
            } else {
                "تم اختيار ${selectedFiles.size} ملف بنجاح"
            }

        if (selectedFiles.isNotEmpty()) {
            showMessage("تم اختيار ${selectedFiles.size} ملف")
        }
    }

    private fun createTitle(text: String): TextView {
        val title = TextView(this)
        title.text = text
        title.textSize = 21f
        title.setTextColor(white)
        title.typeface = Typeface.DEFAULT_BOLD
        title.setPadding(0, 30, 0, 15)
        return title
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

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 14

        button.setOnClickListener { action() }
        button.layoutParams = params

        return button
    }

    private fun addCategory(
        parent: LinearLayout,
        icon: String,
        title: String,
        mimeType: String
    ) {
        val item = TextView(this)
        item.text = "$icon     $title       ›"
        item.textSize = 17f
        item.setTextColor(white)
        item.gravity = Gravity.CENTER_VERTICAL
        item.background = shape(card, 16)
        item.setPadding(20, 22, 20, 22)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 10

        item.setOnClickListener {
            openPicker(mimeType)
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