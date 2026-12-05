package com.ssharep.app

import android.app.Activity
import android.os.Bundle
import android.os.Environment
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.*
import java.net.ServerSocket
import java.net.Socket
import java.io.DataInputStream
import java.io.DataOutputStream

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var ipInput: EditText

    private var server: ServerSocket? = null
    private var serverThread: Thread? = null

    private val port = 8988
    private val requestCode = 200

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 30, 25, 30)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setBackgroundColor(android.graphics.Color.rgb(18, 20, 27))
        }

        val title = TextView(this).apply {
            text = "S.Share.P"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
        }

        val subtitle = TextView(this).apply {
            text = "نقل الملفات بين هاتفين عبر Wi-Fi"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(10, 20, 10, 25)
        }

        val receiveButton = Button(this).apply {
            text = "استقبال الملفات"
            textSize = 17f
            setOnClickListener {
                startReceiver()
            }
        }

        ipInput = EditText(this).apply {
            hint = "أدخل IP الهاتف المستقبل"
            textSize = 16f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            setPadding(15, 15, 15, 15)
        }

        val sendButton = Button(this).apply {
            text = "اختيار ملف وإرساله"
            textSize = 17f
            setOnClickListener {
                chooseFile()
            }
        }

        status = TextView(this).apply {
            text = "الحالة: جاهز"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
            setPadding(10, 30, 10, 10)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(receiveButton)
        layout.addView(ipInput)
        layout.addView(sendButton)
        layout.addView(status)

        setContentView(layout)
    }

    private fun startReceiver() {

        if (server != null) {
            showStatus("الاستقبال يعمل بالفعل")
            return
        }

        serverThread = Thread {
            try {
                val socketServer = ServerSocket(port)
                server = socketServer

                showStatus(
                    "الاستقبال يعمل\nIP: ${getWifiIp()}\nPort: $port"
                )

                while (!socketServer.isClosed) {
                    val client = socketServer.accept()

                    Thread {
                        receiveFile(client)
                    }.start()
                }

            } catch (e: Exception) {
                showStatus("خطأ في الاستقبال: ${e.message}")
            }
        }

        serverThread?.start()
    }

    private fun receiveFile(socket: Socket) {

        try {
            socket.use { client ->

                val input = DataInputStream(
                    BufferedInputStream(client.getInputStream())
                )

                val fileName = input.readUTF()
                    .replace(Regex("[^a-zA-Z0-9._ -]"), "_")
                    .take(120)

                val fileSize = input.readLong()

                if (fileSize < 0) {
                    throw IOException("حجم الملف غير صحيح")
                }

                val folder = File(
                    getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "S.Share.P/Received"
                )

                if (!folder.exists()) folder.mkdirs()

                val outputFile = File(folder, fileName)

                FileOutputStream(outputFile).use { output ->
                    val buffer = ByteArray(8192)
                    var remaining = fileSize

                    while (remaining > 0) {
                        val count = input.read(
                            buffer,
                            0,
                            minOf(buffer.size.toLong(), remaining).toInt()
                        )

                        if (count == -1) {
                            throw IOException("انقطع الاتصال أثناء النقل")
                        }

                        output.write(buffer, 0, count)
                        remaining -= count
                    }
                }

                showStatus("تم استقبال الملف بنجاح:\n$fileName")
            }

        } catch (e: Exception) {
            showStatus("فشل استقبال الملف: ${e.message}")
        }
    }

    private fun chooseFile() {

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        startActivityForResult(intent, requestCode)
    }

    @Deprecated("Deprecated Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == this.requestCode &&
            resultCode == RESULT_OK
        ) {
            val uri = data?.data ?: return
            sendFile(uri)
        }
    }

    private fun sendFile(uri: Uri) {

        val ip = ipInput.text.toString().trim()

        if (ip.isEmpty()) {
            showStatus("أدخل IP الهاتف المستقبل أولاً")
            return
        }

        Thread {
            try {
                val fileName = getFileName(uri)
                val fileSize = getFileSize(uri)

                if (fileSize < 0) {
                    throw IOException("تعذر معرفة حجم الملف")
                }

                Socket(ip, port).use { socket ->

                    socket.soTimeout = 30000

                    val output = DataOutputStream(
                        BufferedOutputStream(socket.getOutputStream())
                    )

                    contentResolver.openInputStream(uri).use { input ->

                        if (input == null) {
                            throw IOException("تعذر فتح الملف")
                        }

                        output.writeUTF(fileName)
                        output.writeLong(fileSize)

                        val buffer = ByteArray(8192)
                        var total = 0L

                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break

                            output.write(buffer, 0, count)
                            total += count
                        }

                        output.flush()

                        if (total != fileSize) {
                            throw IOException("حجم الملف المرسل غير مكتمل")
                        }
                    }
                }

                showStatus("تم إرسال الملف بنجاح:\n$fileName")

            } catch (e: Exception) {
                showStatus("فشل الإرسال: ${e.message}")
            }
        }.start()

        showStatus("جارٍ إرسال الملف...")
    }

    private fun getFileName(uri: Uri): String {

        var name = "file"

        val cursor: Cursor? = contentResolver.query(
            uri, null, null, null, null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    name = it.getString(index) ?: "file"
                }
            }
        }

        return name
    }

    private fun getFileSize(uri: Uri): Long {

        var size = -1L

        val cursor = contentResolver.query(
            uri, null, null, null, null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0 && !it.isNull(index)) {
                    size = it.getLong(index)
                }
            }
        }

        return size
    }

    private fun getWifiIp(): String {

        val wifi = applicationContext.getSystemService(
            Context.WIFI_SERVICE
        ) as WifiManager

        val ip = wifi.connectionInfo.ipAddress

        return if (ip == 0) {
            "تعذر تحديد IP"
        } else {
            "${ip and 255}.${ip shr 8 and 255}." +
            "${ip shr 16 and 255}.${ip shr 24 and 255}"
        }
    }

    private fun showStatus(message: String) {
        runOnUiThread {
            status.text = message
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        try {
            server?.close()
        } catch (_: Exception) {
        }
    }
}