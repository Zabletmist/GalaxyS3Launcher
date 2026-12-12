package com.zabletmist.galaxys3launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher
import java.text.Collator
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private var clockView: TextView? = null
    private var dateView: TextView? = null
    private var drawerDialog: AlertDialog? = null
    private var downY = 0f

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = updateClock()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideStatusBar()
        window.decorView.setBackgroundColor(BLACK)
        window.setBackgroundDrawableResource(android.R.color.black)
        buildHomeScreen()
        updateClock()
    }

    private fun hideStatusBar() {
        // API 18: oculta la barra de estado sin ocultar la navegación física del teléfono.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideStatusBar()
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        registerReceiver(timeReceiver, filter)
        updateClock()
    }

    override fun onPause() {
        try {
            unregisterReceiver(timeReceiver)
        } catch (_: IllegalArgumentException) {
            // El receptor no estaba registrado.
        }
        super.onPause()
    }

    private fun buildHomeScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(BLACK)
            setPadding(dp(24), dp(24), dp(24), dp(18))
            setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> downY = event.y
                    MotionEvent.ACTION_UP -> {
                        val distance = downY - event.y
                        if (distance > dp(72)) {
                            showAppDrawer()
                            true
                        } else false
                    }
                    else -> false
                }
            }
        }

        clockView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 48f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        dateView = TextView(this).apply {
            setTextColor(Color.rgb(125, 165, 185))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(28))
        }

        val appsButton = TextView(this).apply {
            text = "⌃"
            contentDescription = "Abrir aplicaciones"
            setTextColor(Color.rgb(105, 205, 235))
            textSize = 25f
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(4), dp(18), dp(4))
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { showAppDrawer() }
        }

        root.addView(clockView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(dateView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(appsButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        setContentView(root)
    }

    private fun updateClock() {
        val clock = clockView ?: return
        val date = dateView ?: return
        val now = Date()
        clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        date.text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            showLauncherMenu()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun showLauncherMenu() {
        val options = arrayOf(getString(R.string.menu_apps), getString(R.string.menu_about))
        val dialog = AlertDialog.Builder(this)
            .setItems(options) { _: DialogInterface, which: Int ->
                if (which == 0) showAppDrawer() else showAbout()
            }
            .setNegativeButton("Cerrar", null)
            .create()
        showBlackDialog(dialog)
    }

    private fun showAbout() {
        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.app_name))
            .setMessage("Versión 0.2.0\n\nLauncher ligero para Galaxy S III.\nAndroid 4.3 (API 18).")
            .setPositiveButton("Aceptar", null)
            .create()
        showBlackDialog(dialog)
    }

    private fun showAppDrawer() {
        if (drawerDialog?.isShowing == true) return
        val allApps = loadLaunchableApps()
        if (allApps.isEmpty()) {
            val empty = AlertDialog.Builder(this)
                .setMessage(getString(R.string.empty_apps))
                .setPositiveButton("Aceptar", null)
                .create()
            showBlackDialog(empty)
            return
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BLACK)
            setPadding(dp(14), dp(10), dp(14), dp(8))
        }
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "APLICACIONES"
            setTextColor(Color.WHITE)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        }
        val countView = TextView(this).apply {
            text = allApps.size.toString()
            setTextColor(Color.rgb(90, 190, 225))
            textSize = 12f
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
        }
        heading.addView(title, LinearLayout.LayoutParams(0, dp(42), 1f))
        heading.addView(countView, LinearLayout.LayoutParams(dp(42), dp(42)))

        val search = EditText(this).apply {
            hint = "Buscar aplicaciones"
            setHintTextColor(Color.rgb(125, 125, 125))
            setTextColor(Color.WHITE)
            textSize = 14f
            singleLine = true
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.rgb(20, 20, 20))
        }
        val grid = GridView(this).apply {
            numColumns = 4
            columnWidth = dp(68)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            verticalSpacing = dp(14)
            horizontalSpacing = dp(4)
            setPadding(0, dp(14), 0, dp(12))
            clipToPadding = false
            setBackgroundColor(BLACK)
        }
        val adapter = AppGridAdapter(this, allApps)
        grid.adapter = adapter
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s?.toString() ?: "")
                this@MainActivity.runOnUiThread { countView.text = adapter.count.toString() }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        content.addView(heading)
        content.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
        ))
        content.addView(grid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        drawerDialog = AlertDialog.Builder(this).setView(content).create()
        drawerDialog?.setOnShowListener {
            drawerDialog?.window?.apply {
                setBackgroundDrawable(ColorDrawable(BLACK))
                setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            }
        }
        grid.setOnItemClickListener { _, _, position, _ ->
            try {
                startActivity(adapter.getItem(position).launchIntent)
                drawerDialog?.dismiss()
            } catch (_: Exception) {
                // La aplicación pudo desaparecer después de cargar el listado.
            }
        }
        drawerDialog?.show()
        drawerDialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(BLACK))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
    }

    private fun showBlackDialog(dialog: AlertDialog) {
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(BLACK))
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
    }

    private fun loadLaunchableApps(): List<LaunchableApp> {
        val pm = packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(query, 0)
        val apps = ArrayList<LaunchableApp>(resolved.size)
        for (info: ResolveInfo in resolved) {
            val packageName = info.activityInfo.packageName
            val launch = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(packageName, info.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            apps.add(LaunchableApp(info.loadLabel(pm).toString(), info.loadIcon(pm), launch))
        }
        val collator = Collator.getInstance()
        Collections.sort(apps) { first, second -> collator.compare(first.label, second.label) }
        return apps
    }

    override fun onBackPressed() {
        if (drawerDialog?.isShowing == true) drawerDialog?.dismiss()
        // Sin una vista secundaria, el launcher permanece abierto.
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private data class LaunchableApp(val label: String, val icon: Drawable, val launchIntent: Intent)

    private inner class AppGridAdapter(
        context: Context,
        private val allApps: List<LaunchableApp>
    ) : BaseAdapter() {
        private val adapterContext = context
        private var visibleApps: List<LaunchableApp> = allApps

        fun filter(query: String) {
            val needle = query.trim().toLowerCase(Locale.getDefault())
            visibleApps = if (needle.isEmpty()) allApps else allApps.filter {
                it.label.toLowerCase(Locale.getDefault()).contains(needle)
            }
            notifyDataSetChanged()
        }

        override fun getCount(): Int = visibleApps.size
        override fun getItem(position: Int): LaunchableApp = visibleApps[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val cell: LinearLayout
            if (convertView is LinearLayout) {
                cell = convertView
            } else {
                cell = LinearLayout(adapterContext).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(7), dp(3), dp(7))
                    isFocusable = true
                    isClickable = true
                }
                val icon = ImageView(adapterContext).apply {
                    id = android.R.id.icon
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                cell.addView(icon, LinearLayout.LayoutParams(dp(50), dp(50)))
                val label = TextView(adapterContext).apply {
                    id = android.R.id.text1
                    setTextColor(Color.rgb(225, 225, 225))
                    textSize = 10.5f
                    gravity = Gravity.CENTER
                    maxLines = 2
                    setPadding(0, dp(6), 0, 0)
                }
                cell.addView(label, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ))
            }
            val app = visibleApps[position]
            cell.findViewById<ImageView>(android.R.id.icon).setImageDrawable(app.icon)
            cell.findViewById<TextView>(android.R.id.text1).text = app.label
            return cell
        }
    }

    companion object {
        private const val BLACK = Color.BLACK
    }
}
