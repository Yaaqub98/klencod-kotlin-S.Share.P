package com.remover.apk

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.database.Cursor
import android.provider.OpenableColumns

class MainActivity : Activity() {

    private lateinit var result: TextView

    companion object {
        private const val REQUEST_APK = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)

            // إصلاح اتجاه اللغة العربية
            layoutDirection = View.LAYOUT_DIRECTION_RTL

            setBackgroundColor(
                android.graphics.Color.rgb(18, 20, 27)
            )
        }

        val title = TextView(this).apply {
            text = "أداة تحليل ملفات APK"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
            setPadding(10, 20, 10, 20)
        }

        val subtitle = TextView(this).apply {
            text = "اختر ملف APK لفحص معلوماته"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(10, 15, 10, 30)
        }

        val select = Button(this).apply {
            text = "اختيار ملف APK"
            textSize = 18f
            setOnClickListener {
                selectApk()
            }
        }

        result = TextView(this).apply {
            text = "لم يتم اختيار أي ملف بعد"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
            setPadding(15, 30, 15, 30)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(select)
        layout.addView(result)

        setContentView(layout)
    }

    private fun selectApk() {

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.android.package-archive"
        }

        startActivityForResult(intent, REQUEST_APK)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_APK &&
            resultCode == Activity.RESULT_OK
        ) {

            val uri: Uri = data?.data ?: return

            val fileName = getFileName(uri)
            val fileSize = getFileSize(uri)

            result.text = """
                تم اختيار الملف بنجاح

                اسم الملف:
                $fileName

                حجم الملف:
                $fileSize

                مسار الملف:
                $uri

                يمكنك متابعة تحليل معلومات الملف.
            """.trimIndent()
        }
    }

    private fun getFileName(uri: Uri): String {

        var name = "APK"

        val cursor: Cursor? = contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

                if (index >= 0) {
                    name = it.getString(index) ?: "APK"
                }
            }
        }

        return name
    }

    private fun getFileSize(uri: Uri): String {

        var size = 0L

        val cursor = contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(
                    OpenableColumns.SIZE
                )

                if (index >= 0 && !it.isNull(index)) {
                    size = it.getLong(index)
                }
            }
        }

        if (size <= 0) {
            return "غير معروف"
        }

        return String.format(
            "%.2f MB",
            size / (1024.0 * 1024.0)
        )
    }
}