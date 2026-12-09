package com.claudio.tvlauncher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.claudio.tvlauncher.databinding.ActivityHomeBinding
import java.util.concurrent.Executors

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var prefs: Prefs
    private lateinit var adapter: AppsAdapter

    private val io = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    private var allApps: List<AppInfo> = emptyList()
    private var currentList = mutableListOf<AppInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        adapter = AppsAdapter(
            accent = prefs.accentColor,
            onClick = ::launchApp,
            onLongClick = ::showContextMenu
        )
        binding.recycler.adapter = adapter
        binding.recycler.setHasFixedSize(true)
    }

    override fun onResume() {
        super.onResume()
        applyAppearance()
        loadApps()
    }

    private fun applyAppearance() {
        adapter.accent = prefs.accentColor
        val rowMode = prefs.layoutMode == Prefs.LAYOUT_ROW
        adapter.rowMode = rowMode
        binding.recycler.layoutManager = if (rowMode) {
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        } else {
            GridLayoutManager(this, computeSpan())
        }

        val wp = prefs.wallpaperUri
        val bmp = if (wp != null) decodeWallpaper(Uri.parse(wp)) else null
        if (bmp != null) {
            binding.wallpaper.setImageBitmap(bmp)
            binding.wallpaper.visibility = View.VISIBLE
            binding.scrim.visibility = View.VISIBLE
        } else {
            binding.wallpaper.setImageDrawable(null)
            binding.wallpaper.visibility = View.GONE
            binding.scrim.visibility = View.GONE
        }

        val textColor = if (bmp != null) Color.WHITE else themeOnSurface()
        binding.clock.setTextColor(textColor)
        binding.dateText.setTextColor(textColor)
        binding.settingsButton.setTextColor(textColor)
        adapter.labelColor = textColor
    }

    private fun loadApps() {
        io.execute {
            val apps = AppRepository.loadApps(this)
            main.post {
                allApps = apps
                refreshList(focusFirst = true)
            }
        }
    }

    private fun refreshList(focusFirst: Boolean) {
        val hidden = prefs.hidden
        val favs = prefs.favorites
        val orderIndex = prefs.order.withIndex().associate { (i, p) -> p to i }

        currentList = allApps
            .filter { it.packageName !in hidden }
            .sortedWith(
                compareByDescending<AppInfo> { it.packageName in favs }
                    .thenBy { orderIndex[it.packageName] ?: Int.MAX_VALUE }
                    .thenBy { it.label.lowercase() }
            )
            .toMutableList()

        adapter.submit(currentList)
        binding.empty.visibility = if (currentList.isEmpty()) View.VISIBLE else View.GONE

        if (focusFirst && currentList.isNotEmpty()) {
            binding.recycler.post {
                binding.recycler.layoutManager?.findViewByPosition(0)?.requestFocus()
            }
        }
    }

    private fun launchApp(app: AppInfo) {
        try {
            startActivity(app.launchIntent)
        } catch (e: Exception) {
            packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                try { startActivity(it) } catch (_: Exception) {}
            }
        }
    }

    private fun showContextMenu(app: AppInfo, anchor: View) {
        val menu = PopupMenu(this, anchor)
        val isFav = app.packageName in prefs.favorites
        menu.menu.add(0, 1, 0, if (isFav) "Quitar de favoritos" else "Marcar favorito")
        menu.menu.add(0, 2, 1, "Ocultar")
        menu.menu.add(0, 3, 2, "Mover a la izquierda")
        menu.menu.add(0, 4, 3, "Mover a la derecha")
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> {
                    val f = prefs.favorites
                    if (isFav) f.remove(app.packageName) else f.add(app.packageName)
                    prefs.favorites = f
                    refreshList(focusFirst = false)
                }
                2 -> {
                    val h = prefs.hidden
                    h.add(app.packageName)
                    prefs.hidden = h
                    refreshList(focusFirst = false)
                }
                3 -> move(app, -1)
                4 -> move(app, +1)
            }
            true
        }
        menu.show()
    }

    private fun move(app: AppInfo, dir: Int) {
        val idx = currentList.indexOfFirst { it.packageName == app.packageName }
        val target = idx + dir
        if (idx < 0 || target < 0 || target >= currentList.size) return
        val tmp = currentList[idx]
        currentList[idx] = currentList[target]
        currentList[target] = tmp
        prefs.order = currentList.map { it.packageName }
        adapter.submit(currentList)
        binding.recycler.post {
            binding.recycler.layoutManager?.findViewByPosition(target)?.requestFocus()
        }
    }

    private fun computeSpan(): Int {
        val dm = resources.displayMetrics
        val widthDp = dm.widthPixels / dm.density
        return (widthDp / 170f).toInt().coerceIn(3, 8)
    }

    private fun themeOnSurface(): Int {
        val tv = TypedValue()
        theme.resolveAttribute(
            com.google.android.material.R.attr.colorOnSurface, tv, true
        )
        return tv.data
    }

    private fun decodeWallpaper(uri: Uri): Bitmap? {
        return try {
            val dm = resources.displayMetrics
            val reqW = dm.widthPixels
            val reqH = dm.heightPixels
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > reqW * 1.2 ||
                bounds.outHeight / sample > reqH * 1.2
            ) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (e: Exception) {
            null
        }
    }

    @Deprecated("Launcher stays on home; back must not exit.")
    override fun onBackPressed() {
        // Intentionally do nothing: a home launcher should not be dismissible with Back.
    }

    override fun onDestroy() {
        super.onDestroy()
        io.shutdownNow()
    }
}
