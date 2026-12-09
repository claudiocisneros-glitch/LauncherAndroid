package com.claudio.tvlauncher

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.claudio.tvlauncher.databinding.ItemAppBinding

class AppsAdapter(
    var accent: Int,
    private val onClick: (AppInfo) -> Unit,
    private val onLongClick: (AppInfo, View) -> Unit
) : RecyclerView.Adapter<AppsAdapter.VH>() {

    private val items = mutableListOf<AppInfo>()
    var labelColor: Int = 0xFFFFFFFF.toInt()
    var rowMode: Boolean = false

    @Suppress("NotifyDataSetChanged")
    fun submit(list: List<AppInfo>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemAppBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val app = items[position]
        val b = holder.b
        b.appIcon.setImageDrawable(app.icon)
        b.appLabel.text = app.label
        b.appLabel.setTextColor(labelColor)

        val lp = b.root.layoutParams
        lp.width = if (rowMode) dp(b.root, 150f) else ViewGroup.LayoutParams.MATCH_PARENT
        b.root.layoutParams = lp

        b.root.background = bg(false)
        b.root.setOnClickListener { onClick(app) }
        b.root.setOnLongClickListener { onLongClick(app, b.root); true }
        b.root.setOnFocusChangeListener { v, hasFocus ->
            v.background = bg(hasFocus)
            val s = if (hasFocus) 1.12f else 1f
            v.animate().scaleX(s).scaleY(s).setDuration(120).start()
            v.elevation = if (hasFocus) dp(v, 8f).toFloat() else 0f
        }
    }

    private fun bg(focused: Boolean): GradientDrawable {
        val d = GradientDrawable()
        d.cornerRadius = 28f
        if (focused) {
            d.setColor((accent and 0x00FFFFFF) or 0x40000000) // accent @ ~25% alpha
            d.setStroke(4, accent)
        } else {
            d.setColor(0x33000000)
        }
        return d
    }

    private fun dp(v: View, value: Float): Int =
        (value * v.resources.displayMetrics.density).toInt()
}
