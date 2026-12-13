
package com.nexlauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.TranslateAnimation
import android.content.Intent
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(13, 16, 29)
    private val panel = Color.rgb(30, 35, 54)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 35, 22, 20)
            setBackgroundColor(bg)
        }

        fun text(value: String, size: Float): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(white)
            }
        }

        val header = text("NEX", 38f).apply {
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = text("LAUNCHER  •  2.0", 12f).apply {
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        val clock = text(
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
            65f
        ).apply {
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_LIGHT
        }

        val date = text(
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
                .format(Date()), 16f
        ).apply {
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        val search = EditText(this).apply {
            hint = "⌕  Поиск приложений..."
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            textSize = 15f
            singleLine = true
            setPadding(20, 15, 20, 15)
            setBackgroundColor(panel)
        }

        val heading = text("Приложения", 23f).apply {
            typeface = Typeface.DEFAULT_BOLD
        }

        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val apps = packageManager.getInstalledApplications(0)
            .filter {
                packageManager.getLaunchIntentForPackage(it.packageName) != null
            }
            .sortedBy {
                packageManager.getApplicationLabel(it).toString()
                    .lowercase(Locale.getDefault())
            }

        fun showApps(query: String) {
            list.removeAllViews()

            val filtered = apps.filter {
                packageManager.getApplicationLabel(it).toString()
                    .contains(query, ignoreCase = true)
            }

            filtered.forEach { app ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(12, 10, 12, 10)
                    setBackgroundColor(panel)
                }

                val icon = ImageView(this).apply {
                    setImageDrawable(packageManager.getApplicationIcon(app))
                }

                row.addView(icon, LinearLayout.LayoutParams(48, 48))

                val name = text(
                    packageManager.getApplicationLabel(app).toString(),
                    16f
                ).apply {
                    setPadding(15, 0, 0, 0)
                }

                row.addView(name)

                row.setOnClickListener {
                    val intent = packageManager
                        .getLaunchIntentForPackage(app.packageName)
                    if (intent != null) startActivity(intent)
                }

                list.addView(row, LinearLayout.LayoutParams(
                    -1, -2
                ).apply {
                    bottomMargin = 8
                })
            }
        }

        search.addTextChangedListener(object :
            android.text.TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int,
                count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int,
                before: Int, count: Int
            ) {
                showApps(s.toString())
            }

            override fun afterTextChanged(
                s: android.text.Editable?
            ) {}
        })

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
            setBackgroundColor(panel)
        }

        listOf("☎", "✉", "◎", "⚙").forEach { symbol ->
            val item = text(symbol, 25f).apply {
                gravity = Gravity.CENTER
            }
            dock.addView(item, LinearLayout.LayoutParams(
                0, 55, 1f
            ))
        }

        root.addView(header)
        root.addView(subtitle)
        root.addView(clock)
        root.addView(date)

        root.addView(Space(this),
            LinearLayout.LayoutParams(1, 35))

        root.addView(search,
            LinearLayout.LayoutParams(-1, -2))

        root.addView(Space(this),
            LinearLayout.LayoutParams(1, 25))

        root.addView(heading)
        root.addView(Space(this),
            LinearLayout.LayoutParams(1, 12))

        val scroll = ScrollView(this).apply {
            addView(list)
        }

        root.addView(scroll,
            LinearLayout.LayoutParams( -1, 0, 1f))

        root.addView(dock)

        root.startAnimation(AlphaAnimation(0f, 1f).apply {
            duration = 700
        })

        showApps("")
        setContentView(root)
    }
}
