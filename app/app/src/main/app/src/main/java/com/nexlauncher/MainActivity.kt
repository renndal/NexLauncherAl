
package com.nexlauncher

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var grid: GridLayout

    private val clockUpdater = object : Runnable {
        override fun run() {
            clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            date.text = SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            ).format(Date()).replaceFirstChar { it.uppercase() }

            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(10, 14, 29)
        window.navigationBarColor = Color.rgb(10, 14, 29)

        createHomeScreen()
        handler.post(clockUpdater)
    }

    private fun glass(): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.argb(105, 255, 255, 255),
                Color.argb(35, 180, 210, 255),
                Color.argb(75, 255, 255, 255)
            )
        ).apply {
            cornerRadius = 45f
            setStroke(2, Color.argb(100, 255, 255, 255))
        }
    }

    private fun createHomeScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 35, 22, 18)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(9, 17, 43),
                    Color.rgb(44, 49, 91),
                    Color.rgb(12, 21, 43)
                )
            )
        }

        val header = TextView(this).apply {
            text = "NexLauncher"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(header)

        clock = TextView(this).apply {
            text = "22:00"
            textSize = 76f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }

        val clockBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(10, 55, 10, 35)
        }

        clockBox.addView(clock)

        date = TextView(this).apply {
            text = "Sunday, 13 December"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        clockBox.addView(date)
        root.addView(clockBox)

        val title = TextView(this).apply {
            text = "Приложения"
            textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 10, 0, 18)
        }
        root.addView(title)

        val scroll = ScrollView(this)

        grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
        }

        scroll.addView(grid)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = glass()
            setPadding(8, 12, 8, 12)
        }

        root.addView(
            dock,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                85
            ).apply {
                setMargins(0, 18, 0, 0)
            }
        )

        setContentView(root)

        loadApps()
        loadDock(dock)

        root.alpha = 0f
        root.animate()
            .alpha(1f)
            .setDuration(700)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun loadApps() {
        grid.removeAllViews()

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val apps = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }

        for (app in apps) {
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(3, 10, 3, 14)
                background = glass()
                isClickable = true
                isFocusable = true
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            item.addView(
                icon,
                LinearLayout.LayoutParams(53, 53)
            )

            val name = TextView(this).apply {
                text = app.loadLabel(packageManager).toString()
                textSize = 10f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(0, 6, 0, 0)
            }

            item.addView(
                name,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )

            item.setOnClickListener {
                try {
                    val launch = packageManager.getLaunchIntentForPackage(
                        app.activityInfo.packageName
                    )
                    if (launch != null) startActivity(launch)
                    animateClick(item)
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "Не удалось открыть приложение",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(
                    GridLayout.UNDEFINED,
                    1f
                )
                setMargins(4, 5, 4, 8)
            }

            grid.addView(item, params)
        }
    }

    private fun loadDock(dock: LinearLayout) {
        val packages = listOf(
            "com.google.android.dialer",
            "com.google.android.apps.messaging",
            "com.android.chrome",
            "com.android.camera2"
        )

        for (pkg in packages) {
            val icon = ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(9, 9, 9, 9)
            }

            try {
                icon.setImageDrawable(
                    packageManager.getApplicationIcon(pkg)
                )
            } catch (_: Exception) {
                icon.setImageResource(
                    android.R.drawable.sym_def_app_icon
                )
            }

            icon.setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    startActivity(launch)
                } else {
                    Toast.makeText(
                        this,
                        "Приложение не найдено",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                animateClick(icon)
            }

            dock.addView(
                icon,
                LinearLayout.LayoutParams(0, 58, 1f)
            )
        }
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(180)
                    .start()
            }
            .start()
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockUpdater)
        super.onDestroy()
    }
}
