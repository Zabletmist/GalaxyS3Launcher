package com.zabletmist.galaxys3launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.Collator
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private var clockView: TextView? = null
    private var dateView: TextView? = null
    private var drawerDialog: AlertDialog? = null

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateClock()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(BLACK)
        window.setBackgroundDrawableResource(android.R.color.black)
        buildHomeScreen()
        updateClock()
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
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }

        clockView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 48f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }

        dateView = TextView(this).apply {
            setTextColor(Color.rgb(145, 185, 205))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(28))
        }

        val appsButton = TextView(this).apply {
            text = "APLICACIONES"
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(12), dp(20), dp(12))
            setBackgroundColor(Color.rgb(15, 32, 40))
            setOnClickListener { showAppDrawer() }
        }

        root.addView(clockView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(dateView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(appsButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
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
        val options = arrayOf(
            getString(R.string.menu_apps),
            getString(R.string.menu_about)
        )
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
            .setMessage(
                "Versión 0.1.0\n\n" +
                    "Launcher mínimo para Galaxy S III.\n" +
                    "Diseñado para Android 4.3 (API 18)."
            )
            .setPositiveButton("Aceptar", null)
            .create()
        showBlackDialog(dialog)
    }

    private fun showAppDrawer() {
        val apps = loadLaunchableApps()
        if (apps.isEmpty()) {
            val dialog = AlertDialog.Builder(this)
                .setMessage(getString(R.string.empty_apps))
                .setPositiveButton("Aceptar", null)
                .create()
            showBlackDialog(dialog)
            return
        }

        val grid = GridView(this).apply {
            numColumns = 4
            columnWidth = dp(64)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            verticalSpacing = dp(12)
            horizontalSpacing = dp(4)
            setPadding(dp(8), dp(12), dp(8), dp(12))
            setBackgroundColor(BLACK)
            adapter = AppGridAdapter(this@MainActivity, apps)
        }

        drawerDialog = AlertDialog.Builder(this)
            .setTitle("Aplicaciones")
            .setView(grid)
            .setNegativeButton("Cerrar", null)
            .create()

        grid.setOnItemClickListener { _, _, position, _ ->
            val launch = apps[position].launchIntent
            try {
                startActivity(launch)
                drawerDialog?.dismiss()
            } catch (_: Exception) {
                // La aplicación pudo desaparecer después de cargar el listado.
            }
        }
        showBlackDialog(drawerDialog!!)
    }

    private fun showBlackDialog(dialog: AlertDialog) {
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(BLACK))
    }

    private fun loadLaunchableApps(): List<LaunchableApp> {
        val pm = packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(query, 0)
        val apps = ArrayList<LaunchableApp>(resolved.size)

        for (info: ResolveInfo in resolved) {
            val packageName = info.activityInfo.packageName
            val className = info.activityInfo.name
            val launch = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(packageName, className)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            apps.add(
                LaunchableApp(
                    info.loadLabel(pm).toString(),
                    info.loadIcon(pm),
                    launch
                )
            )
        }

        val collator = Collator.getInstance()
        Collections.sort(apps) { first, second ->
            collator.compare(first.label, second.label)
        }
        return apps
    }

    override fun onBackPressed() {
        // Los diálogos gestionan Atrás. Sin una vista secundaria, Home permanece abierto.
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private data class LaunchableApp(
        val label: String,
        val icon: Drawable,
        val launchIntent: Intent
    )

    private inner class AppGridAdapter(
        context: Context,
        private val apps: List<LaunchableApp>
    ) : BaseAdapter() {
        private val adapterContext = context

        override fun getCount(): Int = apps.size
        override fun getItem(position: Int): Any = apps[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val cell: LinearLayout
            if (convertView is LinearLayout) {
                cell = convertView
            } else {
                cell = LinearLayout(adapterContext).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(5), dp(3), dp(5))
                }

                val icon = ImageView(adapterContext).apply {
                    id = android.R.id.icon
                }
                cell.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))

                val label = TextView(adapterContext).apply {
                    id = android.R.id.text1
                    setTextColor(Color.WHITE)
                    textSize = 10f
                    gravity = Gravity.CENTER
                    maxLines = 2
                    setPadding(0, dp(4), 0, 0)
                }
                cell.addView(label, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ))
            }

            val app = apps[position]
            cell.findViewById<ImageView>(android.R.id.icon).setImageDrawable(app.icon)
            cell.findViewById<TextView>(android.R.id.text1).text = app.label
            return cell
        }
    }

    companion object {
        private const val BLACK = Color.BLACK
    }
}
