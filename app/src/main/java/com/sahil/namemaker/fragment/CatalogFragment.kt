package com.sahil.namemaker.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sahil.namemaker.R
import com.sahil.namemaker.adapter.StyleDisplayItem
import com.sahil.namemaker.adapter.StyleRowAdapter
import com.sahil.namemaker.data.CatalogSection
import com.sahil.namemaker.data.OfflineRepository
import com.sahil.namemaker.utils.FontUtils
import com.sahil.namemaker.utils.LocalStore
import com.sahil.namemaker.utils.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CatalogFragment : Fragment() {
    companion object {
        private const val PAGE_SIZE = 200
    }

    private var rootView: View? = null
    private var headerView: View? = null
    private var tvTitle: TextView? = null
    private var tvCount: TextView? = null
    private var btnCopyAll: Button? = null
    private var etSearch: EditText? = null
    private var chipsRow: LinearLayout? = null
    private var recycler: RecyclerView? = null

    private lateinit var adapter: StyleRowAdapter
    private var sections: List<CatalogSection> = emptyList()
    private val chipViews = mutableListOf<TextView>()
    private var activeChipIndex = 0
    private var searchQuery = ""
    private var pendingFilter: String? = null

    private var fullFiltered: List<String> = emptyList()
    private var displayedCount = 0
    private var filterJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_catalog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rootView = view.findViewById(R.id.catalogRoot)
        headerView = view.findViewById(R.id.catalogHeader)
        tvTitle = view.findViewById(R.id.tvCatalogTitle)
        tvCount = view.findViewById(R.id.tvCatalogCount)
        btnCopyAll = view.findViewById(R.id.btnCopyAll)
        etSearch = view.findViewById(R.id.etCatalogSearch)
        chipsRow = view.findViewById(R.id.catalogChipsRow)
        recycler = view.findViewById(R.id.rvCatalog)

        adapter = StyleRowAdapter(requireContext(), Typeface.DEFAULT) {
            updateSavedChipText()
            if (activeChipIndex == sections.size + 1) {
                renderItems(immediate = true)
            }
        }
        val lm = LinearLayoutManager(requireContext())
        recycler?.layoutManager = lm
        recycler?.adapter = adapter
        recycler?.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val total = lm.itemCount
                val lastVisible = lm.findLastVisibleItemPosition()
                if (displayedCount < fullFiltered.size && lastVisible >= total - 15) {
                    loadNextPage()
                }
            }
        })

        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                renderItems(immediate = false)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnCopyAll?.setOnClickListener {
            val all = fullFiltered
            if (all.isNotEmpty()) {
                val sb = StringBuilder()
                var count = 0
                for (item in all) {
                    if (sb.length + item.length + 1 > 350_000) break
                    if (sb.isNotEmpty()) sb.append("\n")
                    sb.append(item)
                    count++
                }
                LocalStore.copyAndTrack(requireContext(), sb.toString(), "Copied $count items")
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = requireContext()
            val tfJob = async { FontUtils.loadSymbolTypefaceAsync(ctx) }
            val catalogJob = async { OfflineRepository.getCatalog(ctx) }
            adapter.setTypeface(tfJob.await())
            sections = catalogJob.await().filter { it.id == "names" || it.id == "bios" }
            buildChips()
            pendingFilter?.let {
                applyFilterMode(it)
                pendingFilter = null
            } ?: renderItems(immediate = true)
            applyTheme()
        }
    }

    override fun onResume() {
        super.onResume()
        updateSavedChipText()
        if (activeChipIndex == sections.size + 1 && sections.isNotEmpty()) {
            renderItems(immediate = true)
        }
        applyTheme()
    }

    fun selectFilter(mode: String) {
        if (sections.isEmpty()) {
            pendingFilter = mode
            return
        }
        applyFilterMode(mode)
    }

    private fun applyFilterMode(mode: String) {
        activeChipIndex = when (mode) {
            "names" -> (sections.indexOfFirst { it.id == "names" } + 1).coerceAtLeast(0)
            "bios" -> (sections.indexOfFirst { it.id == "bios" } + 1).coerceAtLeast(0)
            "saved" -> sections.size + 1
            else -> 0
        }
        updateChipStyles()
        renderItems(immediate = true)
    }

    fun selectSavedTab() = selectFilter("saved")

    fun applyTheme() {
        val ctx = context ?: return
        val theme = ThemeManager.getCurrent(ctx)
        val stroke = if (theme.isDark) 0xFF2B2340.toInt() else 0x1A4A148C
        val onCard = ThemeManager.contrastOn(theme.cardBg)

        rootView?.setBackgroundColor(theme.bg)
        headerView?.setBackgroundColor(theme.dark)
        val onHeader = ThemeManager.contrastOn(theme.dark)
        tvTitle?.setTextColor(onHeader)
        tvCount?.setTextColor(if (theme.isDark) 0xFFCBD5E1.toInt() else 0xFFE9D5FF.toInt())
        btnCopyAll?.setTextColor(if (theme.isDark) theme.accent else 0xFFFFFFFF.toInt())

        val searchFill = if (theme.isDark) 0xFF141120.toInt() else 0xFFFFFFFF.toInt()
        etSearch?.background = ThemeManager.roundedCard(searchFill, stroke, 32f)
        etSearch?.setTextColor(if (theme.isDark) 0xFFFFFFFF.toInt() else onCard)
        etSearch?.setHintTextColor(if (theme.isDark) 0xFF94A3B8.toInt() else 0xFF6B7280.toInt())

        if (::adapter.isInitialized) adapter.setTheme(theme)
        updateChipStyles()
    }

    private fun buildChips() {
        val row = chipsRow ?: return
        val ctx = context ?: return
        row.removeAllViews()
        chipViews.clear()

        val labels = mutableListOf("All")
        sections.forEach { labels.add("${it.title} (${it.items.size})") }
        labels.add("Saved ★ (${getSavedItems().size})")

        val density = resources.displayMetrics.density
        labels.forEachIndexed { index, label ->
            val chip = TextView(ctx).apply {
                text = label
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gravity = android.view.Gravity.CENTER
                setPadding((14 * density).toInt(), (7 * density).toInt(), (14 * density).toInt(), (7 * density).toInt())
                setOnClickListener {
                    activeChipIndex = index
                    updateChipStyles()
                    renderItems(immediate = true)
                }
            }
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.marginEnd = (8 * density).toInt()
            row.addView(chip, lp)
            chipViews.add(chip)
        }
        updateChipStyles()
    }

    private fun getSavedItems(): List<String> {
        val ctx = context ?: return emptyList()
        return (LocalStore.getFavorites(ctx) + LocalStore.getSavedTexts(ctx)).distinct()
    }

    private fun updateSavedChipText() {
        val savedChip = chipViews.lastOrNull() ?: return
        if (chipViews.size >= 2) {
            savedChip.text = "Saved ★ (${getSavedItems().size})"
        }
    }

    private fun updateChipStyles() {
        val ctx = context ?: return
        val theme = ThemeManager.getCurrent(ctx)
        chipViews.forEachIndexed { idx, tv ->
            val selected = idx == activeChipIndex
            val fill = if (selected) (if (theme.isDark) theme.accent else theme.dark) else theme.cardBg
            val stroke = if (selected) fill else (if (theme.isDark) 0xFF2B2340.toInt() else 0x1A4A148C)
            tv.background = ThemeManager.roundedCard(fill, stroke, 40f)
            tv.setTextColor(ThemeManager.contrastOn(fill))
        }
    }

    private fun renderItems(immediate: Boolean) {
        if (!::adapter.isInitialized) return
        filterJob?.cancel()
        val savedTabIndex = sections.size + 1
        val querySnap = searchQuery
        val tabSnap = activeChipIndex

        val source = when {
            tabSnap == 0 -> sections.flatMap { it.items }
            tabSnap == savedTabIndex -> getSavedItems()
            else -> sections.getOrNull(tabSnap - 1)?.items ?: emptyList()
        }

        filterJob = viewLifecycleOwner.lifecycleScope.launch {
            if (!immediate) delay(110L)
            val filtered = withContext(Dispatchers.Default) {
                if (querySnap.isEmpty()) source
                else source.filter { it.contains(querySnap, ignoreCase = true) }
            }
            fullFiltered = filtered
            val initialEnd = minOf(PAGE_SIZE, filtered.size)
            displayedCount = initialEnd
            adapter.submitList(filtered.subList(0, initialEnd).map { StyleDisplayItem(it) })
            recycler?.scrollToPosition(0)
            tvCount?.text = String.format("%,d items", filtered.size)
        }
    }

    private fun loadNextPage() {
        if (displayedCount >= fullFiltered.size) return
        val nextEnd = minOf(displayedCount + PAGE_SIZE, fullFiltered.size)
        val chunk = fullFiltered.subList(displayedCount, nextEnd).map { StyleDisplayItem(it) }
        displayedCount = nextEnd
        adapter.appendItems(chunk)
    }
}
