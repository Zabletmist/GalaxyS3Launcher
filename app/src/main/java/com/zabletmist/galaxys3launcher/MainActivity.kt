package com.zabletmist.galaxys3launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.LruCache
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.zabletmist.galaxys3launcher.core.LauncherLogic
import java.text.Collator
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Collections
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : Activity() {
    private var clockView: TextView? = null
    private var dateView: TextView? = null
    private var drawerDialog: AlertDialog? = null
    private var cachedApps: List<LaunchableApp>? = null
    private var timeFormatter: SimpleDateFormat? = null
    private var dateFormatter: SimpleDateFormat? = null
    private var formatterLocale: Locale? = null
    private var downY = 0f

    // Caché acotada: conserva estados de iconos recientes, no todos los iconos instalados.
    private val iconCache = LruCache<String, Drawable.ConstantState>(24)

    private val timeReceiver = object : android.content.BroadcastReceiver() {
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
        // API 18: pantalla completa sin intentar ocultar los botones físicos/capacitivos.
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
        val filter = android.content.IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_LOCALE_CHANGED)
        }
        registerReceiver(timeReceiver, filter)
        // Al volver de otra aplicación, permite detectar instalaciones y cambios recientes.
        cachedApps = null
        iconCache.evictAll()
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
            setPadding(dp(24), dp(20), dp(24), dp(12))
            setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downY = event.y
                        true
                    }
                    MotionEvent.ACTION_MOVE -> true
                    MotionEvent.ACTION_UP -> {
                        if (LauncherLogic.isUpwardSwipe(downY, event.y, dp(72).toFloat())) {
                            showAppDrawer()
                        }
                        true
                    }
                    MotionEvent.ACTION_CANCEL -> true
                    else -> false
                }
            }
        }

        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(BLACK)
        }

        val accent = View(this).apply {
            val gradient = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(ELECTRIC_BLUE, CYAN)
            )
            gradient.cornerRadius = dp(2).toFloat()
            background = gradient
        }
        center.addView(accent, LinearLayout.LayoutParams(dp(34), dp(3)).apply {
            bottomMargin = dp(18)
        })

        clockView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 58f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        dateView = TextView(this).apply {
            setTextColor(SECONDARY_TEXT)
            textSize = 12.5f
            gravity = Gravity.CENTER
            setPadding(0, dp(9), 0, 0)
        }

        center.addView(clockView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        center.addView(dateView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(center, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val appsButton = TextView(this).apply {
            text = "APLICACIONES   ↑"
            contentDescription = getString(R.string.open_apps)
            setTextColor(CYAN)
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setBackgroundDrawable(outlinedBackground(BUTTON_SURFACE, ELECTRIC_BLUE, dp(22).toFloat()))
            setPadding(dp(22), 0, dp(22), 0)
            isFocusable = true
            isClickable = true
            setOnClickListener { showAppDrawer() }
        }
        root.addView(appsButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(18)
        })
        setContentView(root)
    }

    private fun updateClock() {
        val clock = clockView ?: return
        val date = dateView ?: return
        val locale = Locale.getDefault()
        if (formatterLocale != locale || timeFormatter == null || dateFormatter == null) {
            formatterLocale = locale
            timeFormatter = SimpleDateFormat("HH:mm", locale)
            dateFormatter = SimpleDateFormat("EEEE, d MMMM yyyy", locale)
        }
        val zone = TimeZone.getDefault()
        timeFormatter?.timeZone = zone
        dateFormatter?.timeZone = zone
        val now = Date()
        clock.text = timeFormatter?.format(now)
        date.text = dateFormatter?.format(now)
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
            .setNegativeButton(getString(R.string.close), null)
            .create()
        showBlackDialog(dialog)
    }

    private fun showAbout() {
        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.app_name))
            .setMessage("Versión 0.3.0\n\nLauncher ligero para Galaxy S III.\nAndroid 4.3 (API 18).")
            .setPositiveButton(getString(R.string.accept), null)
            .create()
        showBlackDialog(dialog)
    }

    private fun showAppDrawer() {
        if (drawerDialog?.isShowing == true) return
        val allApps = loadLaunchableApps()
        if (allApps.isEmpty()) {
            val empty = AlertDialog.Builder(this)
                .setMessage(getString(R.string.empty_apps))
                .setPositiveButton(getString(R.string.accept), null)
                .create()
            showBlackDialog(empty)
            return
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BLACK)
            setPadding(dp(16), dp(12), dp(16), dp(8))
        }
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = getString(R.string.apps_title)
            setTextColor(Color.WHITE)
            textSize = 17f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            includeFontPadding = false
        }
        val countView = TextView(this).apply {
            text = allApps.size.toString()
            setTextColor(CYAN)
            textSize = 12f
            gravity = Gravity.CENTER
            setBackgroundDrawable(outlinedBackground(BUTTON_SURFACE, BORDER_BLUE, dp(14).toFloat()))
            setPadding(dp(8), 0, dp(8), 0)
        }
        heading.addView(title, LinearLayout.LayoutParams(0, dp(42), 1f))
        heading.addView(countView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(28)
        ))

        val accentLine = View(this).apply {
            val gradient = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(ELECTRIC_BLUE, CYAN, Color.TRANSPARENT)
            )
            gradient.cornerRadius = dp(1).toFloat()
            background = gradient
        }

        val search = EditText(this).apply {
            hint = getString(R.string.search_apps)
            setHintTextColor(SECONDARY_TEXT)
            setTextColor(Color.WHITE)
            textSize = 14f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setBackgroundDrawable(outlinedBackground(SEARCH_SURFACE, BORDER_BLUE, dp(8).toFloat()))
            setPadding(dp(12), 0, dp(12), 0)
        }
        val grid = GridView(this).apply {
            numColumns = 4
            columnWidth = dp(68)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            verticalSpacing = dp(10)
            horizontalSpacing = dp(3)
            setPadding(0, dp(12), 0, dp(12))
            clipToPadding = false
            setBackgroundColor(BLACK)
            isVerticalScrollBarEnabled = true
        }
        val adapter = AppGridAdapter(this, allApps)
        grid.adapter = adapter

        val resultsLabel = TextView(this).apply {
            text = allApps.size.toString() + " " + getString(R.string.results_suffix)
            setTextColor(SECONDARY_TEXT)
            textSize = 11f
            setPadding(dp(2), dp(6), 0, dp(2))
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val resultCount = adapter.filter(s?.toString() ?: "")
                resultsLabel.text = "$resultCount ${getString(R.string.results_suffix)}"
                countView.text = resultCount.toString()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        content.addView(heading)
        content.addView(accentLine, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(2)
        ).apply { bottomMargin = dp(12) })
        content.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
        ))
        content.addView(resultsLabel)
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
        grid.setOnItemClickListener { _, _, position, _ -> launchApp(adapter.getItem(position)) }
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
        cachedApps?.let { return it }

        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(query, 0)
        val apps = ArrayList<LaunchableApp>(resolved.size)
        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val label = info.loadLabel(packageManager)?.toString() ?: activityInfo.name
            apps.add(
                LaunchableApp(
                    packageName = activityInfo.packageName,
                    activityName = activityInfo.name,
                    label = label,
                    searchKey = LauncherLogic.normalizeForSearch(label)
                )
            )
        }
        val collator = Collator.getInstance()
        Collections.sort(apps) { first, second -> collator.compare(first.label, second.label) }
        cachedApps = apps
        return apps
    }

    private fun loadAppIcon(app: LaunchableApp): Drawable {
        val key = app.packageName + "/" + app.activityName
        val cachedState = iconCache.get(key)
        if (cachedState != null) return cachedState.newDrawable(resources)

        return try {
            val icon = packageManager.getActivityIcon(ComponentName(app.packageName, app.activityName))
            val state = icon.constantState
            if (state != null) {
                iconCache.put(key, state)
                state.newDrawable(resources)
            } else {
                icon
            }
        } catch (_: Exception) {
            resources.getDrawable(android.R.drawable.sym_def_app_icon)
        }
    }

    private fun launchApp(app: LaunchableApp) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.packageName, app.activityName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            drawerDialog?.dismiss()
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, R.string.app_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        if (drawerDialog?.isShowing == true) drawerDialog?.dismiss()
        // Sin una vista secundaria, el launcher permanece abierto.
    }

    private fun outlinedBackground(fill: Int, stroke: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            setCornerRadius(radius)
            setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private data class LaunchableApp(
        val packageName: String,
        val activityName: String,
        val label: String,
        val searchKey: String
    )

    private data class AppViewHolder(val icon: ImageView, val label: TextView)

    private inner class AppGridAdapter(
        context: Context,
        private val allApps: List<LaunchableApp>
    ) : BaseAdapter() {
        private val adapterContext = context
        private var visibleApps: List<LaunchableApp> = allApps

        fun filter(query: String): Int {
            val normalizedQuery = LauncherLogic.normalizeForSearch(query)
            visibleApps = allApps.filter {
                LauncherLogic.matchesNormalizedApp(it.searchKey, normalizedQuery)
            }
            notifyDataSetChanged()
            return visibleApps.size
        }

        override fun getCount(): Int = visibleApps.size
        override fun getItem(position: Int): LaunchableApp = visibleApps[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val cell: LinearLayout
            val holder: AppViewHolder
            if (convertView is LinearLayout && convertView.tag is AppViewHolder) {
                cell = convertView
                holder = cell.tag as AppViewHolder
            } else {
                cell = LinearLayout(adapterContext).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(7), dp(3), dp(7))
                }
                val icon = ImageView(adapterContext).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                cell.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
                val label = TextView(adapterContext).apply {
                    setTextColor(ITEM_TEXT)
                    textSize = 10.5f
                    gravity = Gravity.CENTER
                    maxLines = 2
                    setPadding(0, dp(6), 0, 0)
                }
                cell.addView(label, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ))
                holder = AppViewHolder(icon, label)
                cell.tag = holder
            }

            val app = visibleApps[position]
            holder.icon.setImageDrawable(loadAppIcon(app))
            holder.label.text = app.label
            return cell
        }
    }

    companion object {
        private const val BLACK = Color.BLACK
        private val CYAN = Color.rgb(83, 211, 239)
        private val ELECTRIC_BLUE = Color.rgb(43, 112, 255)
        private val BORDER_BLUE = Color.rgb(26, 65, 86)
        private val BUTTON_SURFACE = Color.rgb(5, 13, 19)
        private val SEARCH_SURFACE = Color.rgb(8, 15, 20)
        private val SECONDARY_TEXT = Color.rgb(126, 151, 165)
        private val ITEM_TEXT = Color.rgb(225, 232, 236)
    }
}
