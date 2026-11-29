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
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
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
import com.sahil.namemaker.utils.S2Theme
import com.sahil.namemaker.utils.ThemeManager
import kotlin.random.Random

class CustomBuilderDialog(
    private val context: Context,
    initialText: String,
    private val symbolTypeface: Typeface,
    private val intros: List<String>,
    private val outros: List<String>,
    private val crowns: List<String>,
    private val stars: List<String>,
    private val alphabet: Map<String, List<String>>,
    private val onSavedVaultChanged: (() -> Unit)? = null,
    private val onDismissed: (() -> Unit)? = null
) {

    private var currentName: String = initialText.trim().ifEmpty { "Sahil" }
    private var letterTokens: MutableList<String> = mutableListOf()
    private val crownsByIndex: MutableMap<Int, String> = mutableMapOf()
    private var selectedSlotIndex: Int = 0
    private var selectedUnderline: String = NameStyler.underlineOptions[0].first
    private var selectedIntro: String = ""
    private var selectedOutro: String = ""
    private var selectedEmoji: String = ""
    private var isSpaced: Boolean = false
    private var combineIntroMode: Boolean = false
    private var combineOutroMode: Boolean = false
    private var remixSeed: Int = (System.currentTimeMillis() and 0x7FFF).toInt()
    private var activeTabIndex: Int = 0

    private lateinit var dialog: BottomSheetDialog
    private lateinit var rootView: View
    private lateinit var tvLivePreview: TextView
    private lateinit var rowUnderlineOptions: LinearLayout
    private lateinit var rowLetterSlots: LinearLayout
    private lateinit var rowCrownLetterSlots: LinearLayout
    private lateinit var rowPresets: LinearLayout
    private lateinit var rowEmojiChips: LinearLayout
    private lateinit var rvLetterGlyphs: RecyclerView
    private lateinit var rvCrownGrid: RecyclerView
    private lateinit var rvIntroGrid: RecyclerView
    private lateinit var rvOutroGrid: RecyclerView
    private lateinit var lblGlyphGrid: TextView
    private lateinit var lblSelectedCrown: TextView
    private lateinit var btnSpacingToggle: TextView
    private lateinit var btnCombineIntro: TextView
    private lateinit var btnCombineOutro: TextView
    private lateinit var btnPreviewSave: TextView

    private lateinit var tabViews: List<TextView>
    private lateinit var paneViews: List<View>

    private lateinit var glyphAdapter: TileGridAdapter
    private lateinit var crownAdapter: TileGridAdapter
    private lateinit var introAdapter: TileGridAdapter
    private lateinit var outroAdapter: TileGridAdapter

    private val loadedTabs = BooleanArray(4)

    private val density = context.resources.displayMetrics.density
    private val theme: S2Theme = ThemeManager.getCurrent(context)
    private val accentColor = theme.accent
    private val chipIdleFill = if (theme.isDark) 0xFF1F1A2C.toInt() else 0xFFFFFFFF.toInt()
    private val chipStroke = if (theme.isDark) 0xFF33294D.toInt() else 0x224A148C

    fun show() {
        dialog = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_custom_builder, null, false)
        dialog.setContentView(view)
        rootView = view

        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { sheet ->
                val targetHeight = (context.resources.displayMetrics.heightPixels * 0.93f).toInt()
                sheet.layoutParams = sheet.layoutParams.apply { height = targetHeight }
                sheet.background = ThemeManager.roundedCard(theme.bg, 0x00000000, 26f)
                BottomSheetBehavior.from(sheet).apply {
                    peekHeight = targetHeight
                    state = BottomSheetBehavior.STATE_EXPANDED
                    skipCollapsed = true
                    isDraggable = true
                }
            }
        }
        dialog.setOnDismissListener { onDismissed?.invoke() }

        bindViews(view)
        initDefaultState()
        applyTheme()
        selectWorkspaceTab(0, animate = false)
        updateLivePreview()
        dialog.show()

        view.post {
            if (dialog.isShowing) {
                buildPresetStrip()
            }
        }
    }

    private fun bindViews(v: View) {
        tvLivePreview = v.findViewById(R.id.tvLivePreview)
        rowUnderlineOptions = v.findViewById(R.id.rowUnderlineOptions)
        rowLetterSlots = v.findViewById(R.id.rowLetterSlots)
        rowCrownLetterSlots = v.findViewById(R.id.rowCrownLetterSlots)
        rowPresets = v.findViewById(R.id.rowPresets)
        rowEmojiChips = v.findViewById(R.id.rowEmojiChips)
        rvLetterGlyphs = v.findViewById(R.id.rvLetterGlyphs)
        rvCrownGrid = v.findViewById(R.id.rvCrownGrid)
        rvIntroGrid = v.findViewById(R.id.rvIntroGrid)
        rvOutroGrid = v.findViewById(R.id.rvOutroGrid)
        lblGlyphGrid = v.findViewById(R.id.lblGlyphGrid)
        lblSelectedCrown = v.findViewById(R.id.lblSelectedCrown)
        btnSpacingToggle = v.findViewById(R.id.btnSpacingToggle)
        btnCombineIntro = v.findViewById(R.id.btnCombineIntro)
        btnCombineOutro = v.findViewById(R.id.btnCombineOutro)
        btnPreviewSave = v.findViewById(R.id.btnPreviewSave)

        tvLivePreview.typeface = symbolTypeface

        tabViews = listOf(
            v.findViewById<TextView>(R.id.tabLetters),
            v.findViewById<TextView>(R.id.tabCrowns),
            v.findViewById<TextView>(R.id.tabIntros),
            v.findViewById<TextView>(R.id.tabOutros)
        )
        paneViews = listOf(
            v.findViewById<View>(R.id.paneLetters),
            v.findViewById<View>(R.id.paneCrowns),
            v.findViewById<View>(R.id.paneIntros),
            v.findViewById<View>(R.id.paneOutros)
        )
        tabViews.forEachIndexed { idx, tv ->
            tv.setOnClickListener { selectWorkspaceTab(idx, animate = true) }
        }

        // Adapter 0: Letter Glyphs (6-column)
        glyphAdapter = TileGridAdapter(
            cellHeightDp = 46,
            textSizeSp = 17f,
            useSymbolFont = true
        ) { chosenGlyph ->
            if (selectedSlotIndex in letterTokens.indices) {
                letterTokens[selectedSlotIndex] = chosenGlyph
                updateLivePreview()
                val next = findNextLetterIndex(selectedSlotIndex)
                if (next != selectedSlotIndex) {
                    selectedSlotIndex = next
                }
                buildLetterSlots()
                refreshGlyphGrid()
                if (loadedTabs[1]) refreshCrownGrid()
            }
        }
        rvLetterGlyphs.layoutManager = GridLayoutManager(context, 6)
        rvLetterGlyphs.adapter = glyphAdapter

        // Adapter 1: Crowns (6-column)
        crownAdapter = TileGridAdapter(
            cellHeightDp = 48,
            textSizeSp = 15f,
            useSymbolFont = true
        ) { chosenCrown ->
            if (chosenCrown == "None") {
                crownsByIndex.remove(selectedSlotIndex)
            } else {
                crownsByIndex[selectedSlotIndex] = chosenCrown
            }
            refreshCrownGrid()
            buildLetterSlots()
            updateLivePreview()
        }
        rvCrownGrid.layoutManager = GridLayoutManager(context, 6)
        rvCrownGrid.adapter = crownAdapter

        // Adapter 2: Intros (2-column wide cards)
        introAdapter = TileGridAdapter(
            cellHeightDp = 48,
            textSizeSp = 14f,
            useSymbolFont = true
        ) { item ->
            selectedIntro = if (item == "None") "" else if (combineIntroMode && selectedIntro.isNotEmpty()) "$selectedIntro$item" else item
            refreshIntroGrid()
            updateLivePreview()
        }
        rvIntroGrid.layoutManager = GridLayoutManager(context, 2)
        rvIntroGrid.adapter = introAdapter

        // Adapter 3: Outros (2-column wide cards)
        outroAdapter = TileGridAdapter(
            cellHeightDp = 48,
            textSizeSp = 14f,
            useSymbolFont = true
        ) { item ->
            selectedOutro = if (item == "None") "" else if (combineOutroMode && selectedOutro.isNotEmpty()) "$selectedOutro$item" else item
            refreshOutroGrid()
            updateLivePreview()
        }
        rvOutroGrid.layoutManager = GridLayoutManager(context, 2)
        rvOutroGrid.adapter = outroAdapter

        val etName = v.findViewById<EditText>(R.id.etCustomName)
        etName.setText(currentName)
        etName.setSelection(currentName.length)
        etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val nextText = s?.toString()?.trim().orEmpty().ifEmpty { "Sahil" }
                syncNameLength(nextText)
                buildLetterSlots()
                if (activeTabIndex == 0) refreshGlyphGrid()
                if (loadedTabs[1]) refreshCrownGrid()
                updateLivePreview()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        v.findViewById<View>(R.id.btnSheetClose).setOnClickListener { dialog.dismiss() }
        v.findViewById<View>(R.id.btnSheetRemix).setOnClickListener { btn ->
            pulseView(btn)
            remixSeed += 17
            randomizeAll()
        }

        tvLivePreview.setOnClickListener { copyPreview(it) }
        v.findViewById<View>(R.id.btnPreviewCopy).setOnClickListener { copyPreview(it) }
        btnPreviewSave.setOnClickListener { btn ->
            pulseView(btn)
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
            btnCombineIntro.text = if (combineIntroMode) "+ Layer: ON" else "+ Layer"
        }
        v.findViewById<View>(R.id.btnComplexIntro).setOnClickListener { btn ->
            pulseView(btn)
            remixSeed += 13
            val rng = Random(remixSeed.toLong())
            selectedIntro = NameStyler.buildComplexIntro(intros, stars, rng, allowEmoji = true)
            refreshIntroGrid()
            updateLivePreview()
        }
        v.findViewById<View>(R.id.btnClearIntro).setOnClickListener {
            selectedIntro = ""
            refreshIntroGrid()
            updateLivePreview()
        }

        btnCombineOutro.setOnClickListener {
            combineOutroMode = !combineOutroMode
            styleChip(btnCombineOutro, combineOutroMode)
            btnCombineOutro.text = if (combineOutroMode) "+ Layer: ON" else "+ Layer"
        }
        v.findViewById<View>(R.id.btnComplexOutro).setOnClickListener { btn ->
            pulseView(btn)
            remixSeed += 19
            val rng = Random(remixSeed.toLong())
            selectedOutro = NameStyler.buildComplexOutro(outros, stars, rng, allowEmoji = true)
            refreshOutroGrid()
            updateLivePreview()
        }
        v.findViewById<View>(R.id.btnClearOutro).setOnClickListener {
            selectedOutro = ""
            refreshOutroGrid()
            updateLivePreview()
        }
    }

    private fun selectWorkspaceTab(index: Int, animate: Boolean) {
        if (index !in tabViews.indices) return
        activeTabIndex = index

        val idleTabFill = if (theme.isDark) 0xFF1F1A2C.toInt() else 0xFFEDE7F6.toInt()
        tabViews.forEachIndexed { idx, tv ->
            val selected = idx == activeTabIndex
            val fill = if (selected) accentColor else idleTabFill
            tv.background = ThemeManager.roundedCard(fill, if (selected) accentColor else chipStroke, 16f)
            tv.setTextColor(ThemeManager.contrastOn(fill))
        }

        if (!loadedTabs[index]) {
            loadedTabs[index] = true
            when (index) {
                0 -> {
                    buildLetterSlots()
                    refreshGlyphGrid()
                }
                1 -> {
                    buildUnderlineOptions()
                    buildLetterSlots()
                    refreshCrownGrid()
                }
                2 -> refreshIntroGrid()
                3 -> {
                    refreshOutroGrid()
                    buildEmojiChips()
                }
            }
        }

        val targetPane = paneViews[index]
        paneViews.forEachIndexed { idx, pane ->
            if (idx != index) pane.visibility = View.GONE
        }
        targetPane.visibility = View.VISIBLE
        if (animate) {
            targetPane.animate().cancel()
            targetPane.alpha = 0f
            targetPane.translationY = 14f
            targetPane.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(150L)
                .setInterpolator(DecelerateInterpolator(1.4f))
                .start()
        } else {
            targetPane.alpha = 1f
            targetPane.translationY = 0f
        }
    }

    private fun initDefaultState() {
        letterTokens = NameStyler.tokensForPreset(currentName, "Calligraphic Duo").toMutableList()
        selectedSlotIndex = findFirstLetterIndex()
        val safeCrowns = NameStyler.safeCrowns(crowns)
        val midIdx = findMidLetterIndex()
        if (midIdx >= 0 && safeCrowns.isNotEmpty()) {
            crownsByIndex[midIdx] = safeCrowns[0]
        }
        val rng = Random(remixSeed.toLong())
        selectedIntro = NameStyler.buildComplexIntro(intros, stars, rng, allowEmoji = true)
        selectedOutro = NameStyler.buildComplexOutro(outros, stars, rng, allowEmoji = false)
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
        if (mid >= 0 && safeCrowns.isNotEmpty()) crownsByIndex[mid] = safeCrowns[rng.nextInt(safeCrowns.size)]

        selectedIntro = NameStyler.buildComplexIntro(intros, stars, rng, allowEmoji = true)
        selectedOutro = NameStyler.buildComplexOutro(outros, stars, rng, allowEmoji = true)

        buildLetterSlots()
        if (loadedTabs[0]) refreshGlyphGrid()
        if (loadedTabs[1]) refreshCrownGrid()
        if (loadedTabs[2]) refreshIntroGrid()
        if (loadedTabs[3]) refreshOutroGrid()
        updateLivePreview()
    }

    private fun syncNameLength(newName: String) {
        val prev = letterTokens
        val freshDefault = NameStyler.tokensForPreset(newName, "Calligraphic Duo")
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

    private fun buildUnderlineOptions() {
        rowUnderlineOptions.removeAllViews()
        NameStyler.underlineOptions.forEach { (mark, label) ->
            val tv = createPillChip(label, selectedUnderline == mark)
            tv.typeface = symbolTypeface
            tv.setOnClickListener {
                selectedUnderline = mark
                buildUnderlineOptions()
                buildLetterSlots()
                updateLivePreview()
            }
            rowUnderlineOptions.addView(tv)
        }
    }

    private fun buildLetterSlots() {
        populateSlotsInto(rowLetterSlots)
        if (loadedTabs[1]) {
            populateSlotsInto(rowCrownLetterSlots)
        }
    }

    private fun populateSlotsInto(container: LinearLayout) {
        container.removeAllViews()
        currentName.forEachIndexed { idx, ch ->
            if (ch == ' ') {
                val spacer = View(context).apply {
                    layoutParams = LinearLayout.LayoutParams((10 * density).toInt(), (40 * density).toInt())
                }
                container.addView(spacer)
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
                textSize = 16f
                gravity = Gravity.CENTER
                minWidth = (44 * density).toInt()
                setPadding((12 * density).toInt(), (6 * density).toInt(), (12 * density).toInt(), (6 * density).toInt())
                setOnClickListener {
                    selectedSlotIndex = idx
                    buildLetterSlots()
                    if (loadedTabs[0]) refreshGlyphGrid()
                    if (loadedTabs[1]) refreshCrownGrid()
                }
            }
            styleChip(tv, selected)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (42 * density).toInt())
            lp.marginEnd = (7 * density).toInt()
            container.addView(tv, lp)
        }
    }

    private fun buildPresetStrip() {
        rowPresets.removeAllViews()
        val presets = listOf(
            "Calligraphic Duo", "Phantom Slash", "Miao Skyline", "Nordic Glyph",
            "VIP Mix", "Greek Velvet", "Sans Italic", "Bold Serif", "Small Caps",
            "Random Mix", "Plain"
        )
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

    private fun refreshGlyphGrid() {
        val ch = currentName.getOrNull(selectedSlotIndex) ?: 'A'
        lblGlyphGrid.text = if (ch in 'A'..'Z' || ch in 'a'..'z') {
            "2. Pick glyph style for '${ch.uppercaseChar()}':"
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

    private fun refreshCrownGrid() {
        val slotChar = currentName.getOrNull(selectedSlotIndex)?.uppercaseChar() ?: 'A'
        lblSelectedCrown.text = "Tap a letter slot, then pick a Crown for '${slotChar}':"
        val activeCrown = crownsByIndex[selectedSlotIndex] ?: "None"
        val items = listOf("None") + NameStyler.safeCrowns(crowns)
        crownAdapter.submit(items, activeCrown)
    }

    private fun refreshIntroGrid() {
        val rawList = NameStyler.generateComplexIntroList(intros, stars, count = 24, seed = remixSeed)
        val items = buildList {
            add("None")
            if (selectedIntro.isNotEmpty() && selectedIntro !in rawList) add(selectedIntro)
            addAll(rawList)
        }
        introAdapter.submit(items, selectedIntro.ifEmpty { "None" })
    }

    private fun refreshOutroGrid() {
        val rawList = NameStyler.generateComplexOutroList(outros, stars, count = 24, seed = remixSeed)
        val items = buildList {
            add("None")
            if (selectedOutro.isNotEmpty() && selectedOutro !in rawList) add(selectedOutro)
            addAll(rawList)
        }
        outroAdapter.submit(items, selectedOutro.ifEmpty { "None" })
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
            textSize = 12.5f
            gravity = Gravity.CENTER
            setPadding((13 * density).toInt(), (6 * density).toInt(), (13 * density).toInt(), (6 * density).toInt())
            maxLines = 1
        }
        styleChip(tv, selected)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (36 * density).toInt())
        lp.marginEnd = (7 * density).toInt()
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

    private fun copyPreview(view: View?) {
        pulseView(view)
        val out = buildFinalString()
        LocalStore.copyAndTrack(context, out)
    }

    private fun pulseView(view: View?) {
        view ?: return
        view.animate().cancel()
        view.animate().scaleX(0.93f).scaleY(0.93f).setDuration(60L).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(100L).setInterpolator(OvershootInterpolator(1.4f)).start()
        }.start()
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
        btnClose.background = ThemeManager.roundedCard(chipIdleFill, chipStroke, 17f)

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

        rootView.findViewById<LinearLayout>(R.id.customTabsRow).background =
            ThemeManager.roundedCard(t.cardBg, chipStroke, 20f)

        listOf(
            R.id.lblUnderlineAsk, R.id.lblLetterPicker, R.id.lblSelectedCrown,
            R.id.lblGlyphGrid, R.id.lblIntroPicker, R.id.lblOutroPicker, R.id.lblEmojiPicker
        ).forEach { id ->
            rootView.findViewById<TextView>(id).setTextColor(onBg)
        }

        styleChip(btnSpacingToggle, isSpaced)
        styleChip(btnCombineIntro, combineIntroMode)
        styleChip(btnCombineOutro, combineOutroMode)

        listOf(R.id.btnComplexIntro, R.id.btnComplexOutro, R.id.btnClearIntro, R.id.btnClearOutro).forEach { id ->
            val tv = rootView.findViewById<TextView>(id)
            tv.background = ThemeManager.roundedCard(pillSubFill, chipStroke, 16f)
            tv.setTextColor(accentColor)
        }
    }

    private inner class TileGridAdapter(
        private val cellHeightDp: Int,
        private val textSizeSp: Float,
        private val useSymbolFont: Boolean,
        private val onPick: (String) -> Unit
    ) : RecyclerView.Adapter<TileGridAdapter.Holder>() {

        private val items = mutableListOf<String>()
        private var activeValue = ""

        fun submit(list: List<String>, active: String) {
            items.clear()
            items.addAll(list)
            activeValue = active
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val tv = TextView(parent.context).apply {
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (cellHeightDp * density).toInt()
                ).apply {
                    val m = (4 * density).toInt()
                    setMargins(m, m, m, m)
                }
                gravity = Gravity.CENTER
                textSize = textSizeSp
                typeface = if (useSymbolFont) symbolTypeface else Typeface.DEFAULT
                setPadding((8 * density).toInt(), (4 * density).toInt(), (8 * density).toInt(), (4 * density).toInt())
                maxLines = 1
            }
            return Holder(tv)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val value = items[position]
            val selected = value == activeValue
            holder.tv.text = value
            val fill = if (selected) accentColor else chipIdleFill
            holder.tv.background = ThemeManager.roundedCard(fill, if (selected) accentColor else chipStroke, 16f)
            holder.tv.setTextColor(ThemeManager.contrastOn(fill))
            holder.tv.setOnClickListener { onPick(value) }
        }

        override fun getItemCount(): Int = items.size

        inner class Holder(val tv: TextView) : RecyclerView.ViewHolder(tv)
    }
}
