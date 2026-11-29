package com.sahil.namemaker.ui

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.sahil.namemaker.R
import com.sahil.namemaker.utils.LocalStore
import com.sahil.namemaker.utils.NameStyler
import com.sahil.namemaker.utils.ThemeManager
import kotlin.random.Random

class CustomBuilderDialog(
    private val context: Context,
    private val initialText: String,
    private val symbolTypeface: Typeface,
    private val intros: List<String>,
    private val outros: List<String>,
    private val crowns: List<String>,
    private val stars: List<String>,
    private val alphabet: Map<String, List<String>>,
    private val onSavedVaultChanged: (() -> Unit)? = null
) {
    private var currentName = initialText.trim().ifEmpty { "Sahil" }
    private var letterTokens: MutableList<String> = mutableListOf()
    private var crownsByIndex: MutableMap<Int, String> = mutableMapOf()
    private var selectedSlotIndex = 0
    private var selectedUnderline = "\uABED"
    private var isSpaced = false
    private var selectedIntro = ""
    private var selectedOutro = ""
    private var selectedEmoji = ""
    private var combineIntroMode = false
    private var combineOutroMode = false
    private var remixSeed = 101

    private lateinit var dialog: BottomSheetDialog
    private lateinit var rootView: View
    private lateinit var tvLivePreview: TextView
    private lateinit var rowUnderlineOptions: LinearLayout
    private lateinit var rowLetterSlots: LinearLayout
    private lateinit var rowPresets: LinearLayout
    private lateinit var rowCrownChips: LinearLayout
    private lateinit var rvLetterGlyphs: RecyclerView
    private lateinit var rowIntroChips: LinearLayout
    private lateinit var rowOutroChips: LinearLayout
    private lateinit var rowEmojiChips: LinearLayout
    private lateinit var lblGlyphGrid: TextView
    private lateinit var lblSelectedCrown: TextView
    private lateinit var btnSpacingToggle: TextView
    private lateinit var btnCombineIntro: TextView
    private lateinit var btnCombineOutro: TextView
    private lateinit var btnPreviewSave: TextView

    private lateinit var glyphAdapter: GlyphAdapter

    private val density get() = context.resources.displayMetrics.density
    private val theme get() = ThemeManager.getCurrent(context)
    private val accentColor get() = if (theme.isDark) theme.accent else theme.dark
    private val chipIdleFill get() = if (theme.isDark) 0xFF1A1626.toInt() else 0xFFFFFFFF.toInt()
    private val chipStroke get() = if (theme.isDark) 0xFF332A4A.toInt() else 0x224A148C

    fun show() {
        dialog = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_custom_builder, null, false)
        dialog.setContentView(view)
        rootView = view

        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { sheet ->
                sheet.setBackgroundColor(theme.bg)
                BottomSheetBehavior.from(sheet).apply {
                    state = BottomSheetBehavior.STATE_EXPANDED
                    skipCollapsed = true
                    isDraggable = true
                }
            }
        }

        bindViews(view)
        initDefaultState()
        applyTheme()
        buildUnderlineOptions()
        buildLetterSlots()
        refreshGlyphGrid()
        updateLivePreview()
        dialog.show()

        // Populate lower horizontal chip strips after sheet opens so entrance is instant & lag-free
        view.post {
            if (dialog.isShowing) {
                buildPresetStrip()
                buildCrownChips()
            }
        }
        view.postDelayed({
            if (dialog.isShowing) {
                buildIntroChips()
                buildOutroChips()
                buildEmojiChips()
            }
        }, 45L)
    }

    private fun bindViews(v: View) {
        tvLivePreview = v.findViewById(R.id.tvLivePreview)
        rowUnderlineOptions = v.findViewById(R.id.rowUnderlineOptions)
        rowLetterSlots = v.findViewById(R.id.rowLetterSlots)
        rowPresets = v.findViewById(R.id.rowPresets)
        rowCrownChips = v.findViewById(R.id.rowCrownChips)
        rvLetterGlyphs = v.findViewById(R.id.rvLetterGlyphs)
        rowIntroChips = v.findViewById(R.id.rowIntroChips)
        rowOutroChips = v.findViewById(R.id.rowOutroChips)
        rowEmojiChips = v.findViewById(R.id.rowEmojiChips)
        lblGlyphGrid = v.findViewById(R.id.lblGlyphGrid)
        lblSelectedCrown = v.findViewById(R.id.lblSelectedCrown)
        btnSpacingToggle = v.findViewById(R.id.btnSpacingToggle)
        btnCombineIntro = v.findViewById(R.id.btnCombineIntro)
        btnCombineOutro = v.findViewById(R.id.btnCombineOutro)
        btnPreviewSave = v.findViewById(R.id.btnPreviewSave)

        tvLivePreview.typeface = symbolTypeface

        glyphAdapter = GlyphAdapter { chosenGlyph ->
            if (selectedSlotIndex in letterTokens.indices) {
                letterTokens[selectedSlotIndex] = chosenGlyph
                updateLivePreview()
                val next = findNextLetterIndex(selectedSlotIndex)
                if (next != selectedSlotIndex) {
                    selectedSlotIndex = next
                }
                buildLetterSlots()
                refreshGlyphGrid()
                buildCrownChips()
            }
        }
        rvLetterGlyphs.layoutManager = GridLayoutManager(context, 6)
        rvLetterGlyphs.adapter = glyphAdapter

        val etName = v.findViewById<EditText>(R.id.etCustomName)
        etName.setText(currentName)
        etName.setSelection(currentName.length)
        etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val nextText = s?.toString()?.trim().orEmpty().ifEmpty { "Sahil" }
                syncNameLength(nextText)
                buildLetterSlots()
                refreshGlyphGrid()
                buildCrownChips()
                updateLivePreview()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        v.findViewById<View>(R.id.btnSheetClose).setOnClickListener { dialog.dismiss() }
        v.findViewById<View>(R.id.btnSheetRemix).setOnClickListener {
            remixSeed += 17
            randomizeAll()
        }

        tvLivePreview.setOnClickListener { copyPreview() }
        v.findViewById<View>(R.id.btnPreviewCopy).setOnClickListener { copyPreview() }
        btnPreviewSave.setOnClickListener {
            val out = buildFinalString()
            LocalStore.saveText(context, out)
            onSavedVaultChanged?.invoke()
            Toast.makeText(context, "Saved to Vault ★", Toast.LENGTH_SHORT).show()
        }
        v.findViewById<View>(R.id.btnPreviewStudio).setOnClickListener {
            val out = buildFinalString()
            dialog.dismiss()
            val intent = Intent(context, EditorActivity::class.java).apply {
                putExtra("preset_text", out)
            }
            val opts = ActivityOptions.makeCustomAnimation(context, android.R.anim.fade_in, android.R.anim.fade_out)
            context.startActivity(intent, opts.toBundle())
        }

        btnSpacingToggle.setOnClickListener {
            isSpaced = !isSpaced
            btnSpacingToggle.text = if (isSpaced) "Spaced: On" else "Spaced: Off"
            styleChip(btnSpacingToggle, isSpaced)
            updateLivePreview()
        }

        btnCombineIntro.setOnClickListener {
            combineIntroMode = !combineIntroMode
            styleChip(btnCombineIntro, combineIntroMode)
            btnCombineIntro.text = if (combineIntroMode) "+ Layer: ON" else "+ Combine"
        }
        v.findViewById<View>(R.id.btnComplexIntro).setOnClickListener {
            remixSeed += 13
            val rng = Random(remixSeed.toLong())
            selectedIntro = NameStyler.buildComplexIntro(intros, stars, rng, allowEmoji = true)
            buildIntroChips()
            updateLivePreview()
        }

        btnCombineOutro.setOnClickListener {
            combineOutroMode = !combineOutroMode
            styleChip(btnCombineOutro, combineOutroMode)
            btnCombineOutro.text = if (combineOutroMode) "+ Layer: ON" else "+ Combine"
        }
        v.findViewById<View>(R.id.btnComplexOutro).setOnClickListener {
            remixSeed += 19
            val rng = Random(remixSeed.toLong())
            selectedOutro = NameStyler.buildComplexOutro(outros, stars, rng, allowEmoji = true)
            buildOutroChips()
            updateLivePreview()
        }
    }

    private fun initDefaultState() {
        letterTokens = NameStyler.tokensForPreset(currentName, "VIP Mix").toMutableList()
        selectedSlotIndex = findFirstLetterIndex()
        val safeCrowns = NameStyler.safeCrowns(crowns)
        val midIdx = findMidLetterIndex()
        if (midIdx >= 0 && safeCrowns.isNotEmpty()) {
            crownsByIndex[midIdx] = safeCrowns[0]
        }
        val rng = Random(remixSeed.toLong())
        selectedIntro = NameStyler.buildComplexIntro(intros, stars, rng, allowEmoji = true)
        selectedOutro = NameStyler.buildComplexOutro(outros, stars, rng, allowEmoji = true)
    }

    private fun randomizeAll() {
        val rng = Random(remixSeed.toLong() + currentName.hashCode().toLong())
        letterTokens = currentName.map { ch ->
            if (ch in 'A'..'Z' || ch in 'a'..'z') {
                val pool = NameStyler.cleanGlyphsForLetter(ch, alphabet)
                val nonCjk = pool.filter {
                    val cp = Character.codePointAt(it, 0)
                    cp !in 0x4E00..0x9FFF && cp !in 0x1F100..0x1F1FF && cp !in 0x24B6..0x24EA
                }.ifEmpty { pool }
                if (nonCjk.isNotEmpty()) {
                    val top = if (nonCjk.size > 36) nonCjk.take(36) else nonCjk
                    top[rng.nextInt(top.size)]
                } else ch.toString()
            } else ch.toString()
        }.toMutableList()

        crownsByIndex.clear()
        val safeCrowns = NameStyler.safeCrowns(crowns)
        val mid = findMidLetterIndex()
        if (mid >= 0) crownsByIndex[mid] = safeCrowns[rng.nextInt(safeCrowns.size)]

        selectedIntro = NameStyler.buildComplexIntro(intros, stars, rng, allowEmoji = true)
        selectedOutro = NameStyler.buildComplexOutro(outros, stars, rng, allowEmoji = true)
        rebuildAllSections()
        updateLivePreview()
    }

    private fun syncNameLength(newName: String) {
        val prev = letterTokens
        val freshDefault = NameStyler.tokensForPreset(newName, "VIP Mix")
        val nextTokens = MutableList(newName.length) { i ->
            if (i < prev.size && i < currentName.length && currentName[i].equals(newName[i], ignoreCase = true)) {
                prev[i]
            } else {
                freshDefault.getOrElse(i) { newName[i].toString() }
            }
        }
        currentName = newName
        letterTokens = nextTokens
        if (selectedSlotIndex !in currentName.indices) {
            selectedSlotIndex = findFirstLetterIndex()
        }
        crownsByIndex.keys.removeAll { it !in currentName.indices }
    }

    private fun findFirstLetterIndex(): Int =
        currentName.indexOfFirst { it in 'A'..'Z' || it in 'a'..'z' }.let { if (it >= 0) it else 0 }

    private fun findMidLetterIndex(): Int {
        val letters = currentName.mapIndexedNotNull { idx, c -> if (c in 'A'..'Z' || c in 'a'..'z') idx else null }
        if (letters.isEmpty()) return -1
        return letters[(letters.size / 2).coerceIn(0, letters.size - 1)]
    }

    private fun findNextLetterIndex(after: Int): Int {
        for (i in (after + 1) until currentName.length) {
            if (currentName[i] in 'A'..'Z' || currentName[i] in 'a'..'z') return i
        }
        return after
    }

    private fun rebuildAllSections() {
        buildUnderlineOptions()
        buildLetterSlots()
        buildPresetStrip()
        buildCrownChips()
        refreshGlyphGrid()
        buildIntroChips()
        buildOutroChips()
        buildEmojiChips()
    }

    private fun buildUnderlineOptions() {
        rowUnderlineOptions.removeAllViews()
        NameStyler.underlineOptions.forEach { (mark, label) ->
            val tv = createPillChip(label, selectedUnderline == mark)
            tv.typeface = symbolTypeface
            tv.setOnClickListener {
                selectedUnderline = mark
                buildUnderlineOptions()
                updateLivePreview()
            }
            rowUnderlineOptions.addView(tv)
        }
    }

    private fun buildLetterSlots() {
        rowLetterSlots.removeAllViews()
        currentName.forEachIndexed { idx, ch ->
            if (ch == ' ') {
                val spacer = View(context).apply {
                    layoutParams = LinearLayout.LayoutParams((10 * density).toInt(), (36 * density).toInt())
                }
                rowLetterSlots.addView(spacer)
                return@forEachIndexed
            }
            val display = buildString {
                append(letterTokens.getOrElse(idx) { ch.toString() })
                if (selectedUnderline.isNotEmpty()) append(selectedUnderline)
                crownsByIndex[idx]?.let { append(it) }
            }
            val selected = idx == selectedSlotIndex
            val tv = TextView(context).apply {
                text = display
                typeface = symbolTypeface
                textSize = 15f
                gravity = Gravity.CENTER
                minWidth = (40 * density).toInt()
                setPadding((10 * density).toInt(), (6 * density).toInt(), (10 * density).toInt(), (6 * density).toInt())
                setOnClickListener {
                    selectedSlotIndex = idx
                    buildLetterSlots()
                    refreshGlyphGrid()
                    buildCrownChips()
                }
            }
            styleChip(tv, selected)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (38 * density).toInt())
            lp.marginEnd = (6 * density).toInt()
            rowLetterSlots.addView(tv, lp)
        }
    }

    private fun buildPresetStrip() {
        rowPresets.removeAllViews()
        val presets = listOf("VIP Mix", "Greek Velvet", "Miao Glow", "Sans Italic", "Bold Serif", "Small Caps", "Fullwidth", "Random Mix", "Plain")
        presets.forEach { name ->
            val tv = createPillChip(name, false)
            tv.setOnClickListener {
                if (name == "Random Mix") {
                    remixSeed += 11
                    val rng = Random(remixSeed.toLong())
                    letterTokens = currentName.map { ch ->
                        if (ch in 'A'..'Z' || ch in 'a'..'z') {
                            val pool = NameStyler.cleanGlyphsForLetter(ch, alphabet)
                            if (pool.isNotEmpty()) pool[rng.nextInt(minOf(pool.size, 36))] else ch.toString()
                        } else ch.toString()
                    }.toMutableList()
                } else {
                    letterTokens = NameStyler.tokensForPreset(currentName, name).toMutableList()
                }
                buildLetterSlots()
                refreshGlyphGrid()
                updateLivePreview()
            }
            rowPresets.addView(tv)
        }
    }

    private fun buildCrownChips() {
        rowCrownChips.removeAllViews()
        val slotChar = currentName.getOrNull(selectedSlotIndex)?.uppercaseChar() ?: 'A'
        lblSelectedCrown.text = "Crown on slot '${slotChar}':"
        val activeCrown = crownsByIndex[selectedSlotIndex] ?: ""

        val noneChip = createPillChip("No Crown", activeCrown.isEmpty())
        noneChip.setOnClickListener {
            crownsByIndex.remove(selectedSlotIndex)
            buildCrownChips()
            buildLetterSlots()
            updateLivePreview()
        }
        rowCrownChips.addView(noneChip)

        NameStyler.safeCrowns(crowns).take(40).forEach { crown ->
            val chip = createPillChip(crown, activeCrown == crown)
            chip.typeface = Typeface.DEFAULT
            chip.textSize = 14f
            chip.minWidth = (38 * density).toInt()
            chip.setOnClickListener {
                crownsByIndex[selectedSlotIndex] = crown
                buildCrownChips()
                buildLetterSlots()
                updateLivePreview()
            }
            rowCrownChips.addView(chip)
        }
    }

    private fun refreshGlyphGrid() {
        val ch = currentName.getOrNull(selectedSlotIndex) ?: 'A'
        lblGlyphGrid.text = if (ch in 'A'..'Z' || ch in 'a'..'z') {
            "Pick glyph for '${ch.uppercaseChar()}' (Studio alphabet):"
        } else {
            "Selected slot symbol:"
        }
        val currentGlyph = letterTokens.getOrElse(selectedSlotIndex) { ch.toString() }
        val glyphs = if (ch in 'A'..'Z' || ch in 'a'..'z') {
            val clean = NameStyler.cleanGlyphsForLetter(ch, alphabet)
            (listOf(ch.toString()) + clean).distinct()
        } else {
            listOf(ch.toString())
        }
        glyphAdapter.submit(glyphs, currentGlyph)
    }

    private fun buildIntroChips() {
        rowIntroChips.removeAllViews()
        val rawList = NameStyler.generateComplexIntroList(intros, stars, count = 16, seed = remixSeed)
        val complexList = if (selectedIntro.isNotEmpty() && selectedIntro !in rawList) {
            listOf(selectedIntro) + rawList
        } else {
            rawList
        }
        val noneTv = createPillChip("None", selectedIntro.isEmpty())
        noneTv.setOnClickListener {
            selectedIntro = ""
            buildIntroChips()
            updateLivePreview()
        }
        rowIntroChips.addView(noneTv)

        complexList.forEach { item ->
            val tv = createPillChip(item, selectedIntro == item)
            tv.typeface = symbolTypeface
            tv.setOnClickListener {
                selectedIntro = if (combineIntroMode && selectedIntro.isNotEmpty()) {
                    "$selectedIntro$item"
                } else {
                    item
                }
                buildIntroChips()
                updateLivePreview()
            }
            rowIntroChips.addView(tv)
        }
    }

    private fun buildOutroChips() {
        rowOutroChips.removeAllViews()
        val rawList = NameStyler.generateComplexOutroList(outros, stars, count = 16, seed = remixSeed)
        val complexList = if (selectedOutro.isNotEmpty() && selectedOutro !in rawList) {
            listOf(selectedOutro) + rawList
        } else {
            rawList
        }
        val noneTv = createPillChip("None", selectedOutro.isEmpty())
        noneTv.setOnClickListener {
            selectedOutro = ""
            buildOutroChips()
            updateLivePreview()
        }
        rowOutroChips.addView(noneTv)

        complexList.forEach { item ->
            val tv = createPillChip(item, selectedOutro == item)
            tv.typeface = symbolTypeface
            tv.setOnClickListener {
                selectedOutro = if (combineOutroMode && selectedOutro.isNotEmpty()) {
                    "$selectedOutro$item"
                } else {
                    item
                }
                buildOutroChips()
                updateLivePreview()
            }
            rowOutroChips.addView(tv)
        }
    }

    private fun buildEmojiChips() {
        rowEmojiChips.removeAllViews()
        val emojis = (listOf("") + listOf("🖤", "🦋", "👑", "⚡", "💗", "🕷️", "🌸", "🦇", "🔪", "🌙", "✨") +
            stars.filter { "\u25CC" !in it }.take(15)).distinct()
        emojis.forEach { em ->
            val label = em.ifEmpty { "None" }
            val tv = createPillChip(label, selectedEmoji == em)
            tv.typeface = symbolTypeface
            tv.setOnClickListener {
                selectedEmoji = em
                buildEmojiChips()
                updateLivePreview()
            }
            rowEmojiChips.addView(tv)
        }
    }

    private fun createPillChip(label: String, selected: Boolean): TextView {
        val tv = TextView(context).apply {
            text = label
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding((11 * density).toInt(), (5 * density).toInt(), (11 * density).toInt(), (5 * density).toInt())
            maxLines = 1
        }
        styleChip(tv, selected)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (32 * density).toInt())
        lp.marginEnd = (6 * density).toInt()
        tv.layoutParams = lp
        return tv
    }

    private fun styleChip(tv: TextView, selected: Boolean) {
        val fill = if (selected) accentColor else chipIdleFill
        tv.background = ThemeManager.roundedCard(fill, if (selected) accentColor else chipStroke, 18f)
        tv.setTextColor(ThemeManager.contrastOn(fill))
    }

    private fun buildFinalString(): String = NameStyler.assembleCustomName(
        rawInput = currentName,
        tokens = letterTokens,
        crownsByIndex = crownsByIndex,
        underlineMark = selectedUnderline,
        intro = selectedIntro,
        outro = selectedOutro,
        frameEmoji = selectedEmoji,
        spaced = isSpaced
    )

    private fun updateLivePreview() {
        tvLivePreview.text = buildFinalString()
    }

    private fun copyPreview() {
        val out = buildFinalString()
        LocalStore.copyAndTrack(context, out)
    }

    private fun applyTheme() {
        val t = theme
        val onBg = ThemeManager.contrastOn(t.bg)
        val onCard = ThemeManager.contrastOn(t.cardBg)
        val muted = (onBg and 0x00FFFFFF) or 0xAA000000.toInt()
        val pillSubFill = if (t.isDark) 0xFF2B1C45.toInt() else 0xFFF3E5F5.toInt()

        rootView.setBackgroundColor(t.bg)
        rootView.findViewById<TextView>(R.id.tvSheetTitle).setTextColor(onBg)
        val btnClose = rootView.findViewById<TextView>(R.id.btnSheetClose)
        btnClose.setTextColor(onBg)
        btnClose.background = ThemeManager.roundedCard(chipIdleFill, chipStroke, 14f)

        val btnRemix = rootView.findViewById<TextView>(R.id.btnSheetRemix)
        btnRemix.background = ThemeManager.roundedCard(pillSubFill, chipStroke, 18f)
        btnRemix.setTextColor(accentColor)

        val previewCard = rootView.findViewById<LinearLayout>(R.id.previewCard)
        previewCard.background = ThemeManager.roundedCard(t.cardBg, chipStroke, 24f)
        rootView.findViewById<TextView>(R.id.tvPreviewBadge).setTextColor(accentColor)
        tvLivePreview.setTextColor(onCard)

        val btnStudio = rootView.findViewById<TextView>(R.id.btnPreviewStudio)
        btnStudio.background = ThemeManager.roundedCard(pillSubFill, chipStroke, 18f)
        btnStudio.setTextColor(accentColor)

        btnPreviewSave.background = ThemeManager.roundedCard(pillSubFill, chipStroke, 18f)
        btnPreviewSave.setTextColor(accentColor)

        val btnCopy = rootView.findViewById<TextView>(R.id.btnPreviewCopy)
        btnCopy.background = ThemeManager.roundedCard(accentColor, accentColor, 18f)
        btnCopy.setTextColor(ThemeManager.contrastOn(accentColor))

        val etName = rootView.findViewById<EditText>(R.id.etCustomName)
        etName.background = ThemeManager.roundedCard(t.cardBg, chipStroke, 20f)
        etName.setTextColor(onCard)
        etName.setHintTextColor(muted)

        listOf(
            R.id.lblUnderlineAsk, R.id.lblLetterPicker, R.id.lblSelectedCrown,
            R.id.lblGlyphGrid, R.id.lblIntroPicker, R.id.lblOutroPicker, R.id.lblEmojiPicker
        ).forEach { id ->
            rootView.findViewById<TextView>(id).setTextColor(onBg)
        }

        styleChip(btnSpacingToggle, isSpaced)
        styleChip(btnCombineIntro, combineIntroMode)
        styleChip(btnCombineOutro, combineOutroMode)

        val cIntro = rootView.findViewById<TextView>(R.id.btnComplexIntro)
        cIntro.background = ThemeManager.roundedCard(pillSubFill, chipStroke, 18f)
        cIntro.setTextColor(accentColor)

        val cOutro = rootView.findViewById<TextView>(R.id.btnComplexOutro)
        cOutro.background = ThemeManager.roundedCard(pillSubFill, chipStroke, 18f)
        cOutro.setTextColor(accentColor)
    }

    private inner class GlyphAdapter(
        private val onPick: (String) -> Unit
    ) : RecyclerView.Adapter<GlyphAdapter.Holder>() {

        private val items = mutableListOf<String>()
        private var activeGlyph = ""

        fun submit(list: List<String>, active: String) {
            items.clear()
            items.addAll(list)
            activeGlyph = active
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val tv = TextView(parent.context).apply {
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (40 * density).toInt()
                ).apply {
                    val m = (3 * density).toInt()
                    setMargins(m, m, m, m)
                }
                gravity = Gravity.CENTER
                textSize = 16f
                typeface = symbolTypeface
                maxLines = 1
            }
            return Holder(tv)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val g = items[position]
            val selected = g == activeGlyph
            holder.tv.text = g
            styleChip(holder.tv, selected)
            holder.tv.setOnClickListener { onPick(g) }
        }

        override fun getItemCount(): Int = items.size

        inner class Holder(val tv: TextView) : RecyclerView.ViewHolder(tv)
    }
}
