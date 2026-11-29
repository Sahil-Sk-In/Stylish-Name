package com.sahil.namemaker.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sahil.namemaker.R
import com.sahil.namemaker.ui.EditorActivity
import com.sahil.namemaker.utils.LocalStore
import com.sahil.namemaker.utils.S2Theme
import com.sahil.namemaker.utils.StyledNameResult
import com.sahil.namemaker.utils.ThemeManager

class QuickStyleAdapter(
    private val context: Context,
    private var typeface: Typeface
) : RecyclerView.Adapter<QuickStyleAdapter.Holder>() {

    private val items = mutableListOf<StyledNameResult>()
    private var theme: S2Theme = ThemeManager.getCurrent(context)

    fun setTypeface(newTypeface: Typeface) {
        typeface = newTypeface
        notifyDataSetChanged()
    }

    fun setTheme(newTheme: S2Theme) {
        theme = newTheme
        notifyDataSetChanged()
    }

    fun submitResults(list: List<StyledNameResult>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_quick_style, parent, false)
        return Holder(v)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val cardFill = theme.cardBg
        val stroke = if (theme.isDark) 0xFF2B2340.toInt() else 0x1A4A148C
        holder.cardRoot.background = ThemeManager.roundedCard(cardFill, stroke, 24f)

        val onCard = ThemeManager.contrastOn(cardFill)
        holder.tvLabel.setTextColor(theme.accent)
        holder.tvLabel.text = item.styleName
        holder.tvValue.typeface = typeface
        holder.tvValue.setTextColor(onCard)
        holder.tvValue.text = item.styledText

        holder.btnEdit.setColorFilter((onCard and 0x00FFFFFF) or 0xAA000000.toInt())
        holder.btnCopy.setColorFilter(theme.accent)

        holder.cardRoot.setOnClickListener {
            it.animate().cancel()
            it.animate().scaleX(0.97f).scaleY(0.97f).setDuration(60L).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(90L).start()
            }.start()
            LocalStore.copyAndTrack(context, item.styledText)
        }
        holder.btnCopy.setOnClickListener {
            it.animate().cancel()
            it.animate().scaleX(0.85f).scaleY(0.85f).setDuration(60L).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100L).setInterpolator(android.view.animation.OvershootInterpolator(1.4f)).start()
            }.start()
            LocalStore.copyAndTrack(context, item.styledText)
        }
        holder.btnEdit.setOnClickListener {
            val intent = Intent(context, EditorActivity::class.java)
            intent.putExtra("preset_text", item.styledText)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = items.size

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val cardRoot: LinearLayout = view.findViewById(R.id.quickCardRoot)
        val tvLabel: TextView = view.findViewById(R.id.tvQuickStyleLabel)
        val tvValue: TextView = view.findViewById(R.id.tvQuickValue)
        val btnEdit: ImageButton = view.findViewById(R.id.btnQuickEdit)
        val btnCopy: ImageButton = view.findViewById(R.id.btnQuickCopy)
    }
}
