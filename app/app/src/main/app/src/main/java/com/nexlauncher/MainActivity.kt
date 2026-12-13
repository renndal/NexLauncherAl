
package com.nexlauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 17, 28)
        window.navigationBarColor = Color.rgb(15, 17, 28)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 55, 24, 24)
            setBackgroundColor(Color.rgb(15, 17, 28))
        }

        val title = TextView(this).apply {
            text = "NEX"
            textSize = 42f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "LAUNCHER"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val clock = TextView(this).apply {
            text = java.text.SimpleDateFormat(
                "HH:mm",
                java.util.Locale.getDefault()
            ).format(java.util.Date())
            textSize = 68f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val date = TextView(this).apply {
            text = java.text.SimpleDateFormat(
                "EEEE, d MMMM",
                java.util.Locale.getDefault()
            ).format(java.util.Date())
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val search = EditText(this).apply {
            hint = "Поиск приложений..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine()
            setPadding(20, 15, 20, 15)
            setBackgroundColor(Color.rgb(38, 41, 56))
        }

        val apps = TextView(this).apply {
            text = "Приложения"
            textSize = 23f
            setTextColor(Color.WHITE)
        }

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(38, 41, 56))
            setPadding(12, 20, 12, 20)
        }

        listOf("Телефон", "Сообщения", "Камера", "Настройки")
            .forEach { name ->
                val item = TextView(this).apply {
                    text = name
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    setPadding(5, 10, 5, 10)
                }
                dock.addView(
                    item,
                    LinearLayout.LayoutParams(0, -2, 1f)
                )
            }

        root.addView(title)
        root.addView(subtitle)
        root.addView(clock)
        root.addView(date)

        val space = TextView(this)
        root.addView(space, LinearLayout.LayoutParams(1, 45))

        root.addView(
            search,
            LinearLayout.LayoutParams(-1, -2)
        )

        val space2 = TextView(this)
        root.addView(space2, LinearLayout.LayoutParams(1, 35))

        root.addView(apps)

        val space3 = TextView(this)
        root.addView(space3, LinearLayout.LayoutParams(1, 30))

        root.addView(
            dock,
            LinearLayout.LayoutParams(-1, -2)
        )

        setContentView(root)
    }
}
