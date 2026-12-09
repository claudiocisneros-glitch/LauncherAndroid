package com.claudio.tvlauncher

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.claudio.tvlauncher.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var b: ActivitySettingsBinding
    private lateinit var prefs: Prefs

    private val palette = listOf(
        "#4FC3F7", "#81C784", "#FFB74D", "#E57373", "#BA68C8",
        "#FFD54F", "#4DB6AC", "#F06292", "#90A4AE", "#FFFFFF"
    )

    private val pickWallpaper = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == RESULT_OK) {
            val uri = res.data?.data ?: return@registerForActivityResult
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            prefs.wallpaperUri = uri.toString()
            toast("Fondo actualizado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        b = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnThemeSystem.setOnClickListener { applyThemeMode(Prefs.THEME_SYSTEM) }
        b.btnThemeLight.setOnClickListener { applyThemeMode(Prefs.THEME_LIGHT) }
        b.btnThemeDark.setOnClickListener { applyThemeMode(Prefs.THEME_DARK) }

        b.btnLayoutGrid.setOnClickListener {
            prefs.layoutMode = Prefs.LAYOUT_GRID; toast("Disposición: grilla")
        }
        b.btnLayoutRow.setOnClickListener {
            prefs.layoutMode = Prefs.LAYOUT_ROW; toast("Disposición: filas")
        }

        b.btnPickWallpaper.setOnClickListener {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
            }
            try {
                pickWallpaper.launch(i)
            } catch (e: Exception) {
                toast("No hay selector de archivos en esta tele")
            }
        }
        b.btnClearWallpaper.setOnClickListener {
            prefs.wallpaperUri = null; toast("Fondo quitado")
        }

        b.btnResetHidden.setOnClickListener {
            prefs.hidden = mutableSetOf(); toast("Apps ocultas restablecidas")
        }

        buildAccentSwatches()
    }

    private fun applyThemeMode(mode: Int) {
        prefs.themeMode = mode
        App.applyNightMode(mode)
        toast("Tema aplicado")
    }

    private fun buildAccentSwatches() {
        val size = dp(56f)
        val margin = dp(8f)
        palette.forEach { hex ->
            val color = Color.parseColor(hex)
            val v = View(this)
            val lp = LinearLayout.LayoutParams(size, size)
            lp.setMargins(margin, margin, margin, margin)
            v.layoutParams = lp
            v.isFocusable = true
            v.isClickable = true
            v.background = swatch(color, false)
            v.setOnFocusChangeListener { vv, f ->
                vv.background = swatch(color, f)
                val s = if (f) 1.15f else 1f
                vv.animate().scaleX(s).scaleY(s).setDuration(100).start()
            }
            v.setOnClickListener {
                prefs.accentColor = color; toast("Color de acento aplicado")
            }
            b.accentRow.addView(v)
        }
    }

    private fun swatch(color: Int, focused: Boolean): GradientDrawable {
        val d = GradientDrawable()
        d.shape = GradientDrawable.OVAL
        d.setColor(color)
        if (focused) d.setStroke(dp(3f), Color.WHITE)
        else d.setStroke(dp(1f), 0x55FFFFFF)
        return d
    }

    private fun dp(value: Float): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
