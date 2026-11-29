package com.sahil.namemaker.fragment

import android.app.ActivityOptions
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sahil.namemaker.MainActivity
import com.sahil.namemaker.R
import com.sahil.namemaker.adapter.QuickStyleAdapter
import com.sahil.namemaker.data.OfflineRepository
import com.sahil.namemaker.ui.EditorActivity
import com.sahil.namemaker.utils.FontUtils
import com.sahil.namemaker.utils.LocalStore
import com.sahil.namemaker.utils.NameStyler
import com.sahil.namemaker.utils.ThemeManager
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var rootView: View? = null
    private var btnProfile: CardView? = null
    private var btnProfileIcon: ImageView? = null
    private var tvCenterTitle: TextView? = null
    private var tvGreeting: TextView? = null
    private var btnThemeToggle: LinearLayout? = null
    private var tvThemeBadge: TextView? = null

    private var btnEditor: CardView? = null
    private var btnEditOverlay: ImageView? = null
    private var tvStudioTitle: TextView? = null
    private var tvStudioSub: TextView? = null
    private var iconStudioArrow: ImageView? = null

    private var bentoStatsRow: View? = null
    private var cardBrowseNames: LinearLayout? = null
    private var tvNamesCount: TextView? = null
    private var tvNamesLabel: TextView? = null
    private var cardBrowseBios: LinearLayout? = null
    private var tvBiosCount: TextView? = null
    private var tvBiosLabel: TextView? = null
    private var cardSavedVault: LinearLayout? = null
    private var tvSavedCount: TextView? = null
    private var tvSavedLabel: TextView? = null

    private var quickStylerBar: LinearLayout? = null
    private var iconQuickSparkle: ImageView? = null
    private var tvQuickSectionTitle: TextView? = null
    private var btnCustomBuilder: TextView? = null
    private var btnShuffleQuick: TextView? = null
    private var etQuickName: EditText? = null
    private var btnClearQuick: ImageButton? = null
    private var rvQuickStyles: RecyclerView? = null

    private lateinit var quickAdapter: QuickStyleAdapter
    private var cachedSymbolTypeface: Typeface = Typeface.DEFAULT
    private var cachedIntros: List<String> = emptyList()
    private var cachedOutros: List<String> = emptyList()
    private var cachedCrowns: List<String> = emptyList()
    private var cachedStars: List<String> = emptyList()
    private var cachedAlphabet: Map<String, List<String>> = emptyMap()
    private var shuffleSeed = 1
    private var entrancePlayed = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)

        quickAdapter = QuickStyleAdapter(requireContext(), Typeface.DEFAULT)
        rvQuickStyles?.layoutManager = LinearLayoutManager(requireContext())
        rvQuickStyles?.adapter = quickAdapter

        btnProfile?.setOnClickListener {
            (activity?.findViewById<DrawerLayout>(R.id.drawerLayout))?.openDrawer(GravityCompat.START)
        }

        tvGreeting?.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            val items = arrayOf("Join Channel (t.me/sahil_stylish)", "Developer DM (@md_sahil_sk)")
            android.app.AlertDialog.Builder(ctx)
                .setTitle("Sahil Community")
                .setItems(items) { _, which ->
                    val url = if (which == 0) "https://t.me/sahil_stylish" else "https://t.me/md_sahil_sk"
                    (activity as? MainActivity)?.openExternalUrl(url)
                }
                .setNegativeButton("Close", null)
                .show()
        }

        btnThemeToggle?.setOnClickListener {
            val ctx = requireContext()
            val next = if (ThemeManager.getCurrentIndex(ctx) == 0) 1 else 0
            ThemeManager.setIndex(ctx, next)
            (activity as? MainActivity)?.applyCurrentTheme()
        }

        btnEditor?.setOnClickListener {
            val ctx = requireContext()
            val typed = etQuickName?.text?.toString()?.trim().orEmpty()
            val intent = Intent(ctx, EditorActivity::class.java)
            if (typed.isNotEmpty()) intent.putExtra("preset_text", typed)
            val opts = ActivityOptions.makeCustomAnimation(ctx, android.R.anim.fade_in, android.R.anim.fade_out)
            startActivity(intent, opts.toBundle())
        }

        cardBrowseNames?.setOnClickListener { (activity as? MainActivity)?.openCatalogTab("names") }
        cardBrowseBios?.setOnClickListener { (activity as? MainActivity)?.openCatalogTab("bios") }
        cardSavedVault?.setOnClickListener { (activity as? MainActivity)?.openCatalogTab("saved") }

        btnCustomBuilder?.setOnClickListener {
            openCustomBuilder()
        }

        btnShuffleQuick?.setOnClickListener { btn ->
            btn.animate().cancel()
            btn.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60L).withEndAction {
                btn.animate().scaleX(1f).scaleY(1f).setDuration(100L)
                    .setInterpolator(OvershootInterpolator(1.4f)).start()
            }.start()
            shuffleSeed++
            updateQuickPreview()
        }

        btnClearQuick?.setOnClickListener {
            etQuickName?.setText("")
        }

        etQuickName?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                btnClearQuick?.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                updateQuickPreview()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        refreshUI()
        updateQuickPreview()

        if (!entrancePlayed) {
            entrancePlayed = true
            playEntranceAnimation()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = requireContext()
            val tfJob = async { FontUtils.loadSymbolTypefaceAsync(ctx) }
            val catJob = async { OfflineRepository.getCatalog(ctx) }
            val alphaJob = async { OfflineRepository.getAlphabet(ctx) }

            val tf = tfJob.await()
            cachedSymbolTypeface = tf
            quickAdapter.setTypeface(tf)
            val sections = catJob.await()
            cachedAlphabet = alphaJob.await()
            val namesSec = sections.find { it.id == "names" }
            val biosSec = sections.find { it.id == "bios" }
            cachedIntros = sections.find { it.id == "intro" }?.items ?: emptyList()
            cachedOutros = sections.find { it.id == "outro" }?.items ?: emptyList()
            cachedCrowns = sections.find { it.id == "sets" }?.items ?: emptyList()
            cachedStars = sections.find { it.id == "stars" }?.items ?: emptyList()

            tvNamesCount?.text = String.format("%,d", namesSec?.items?.size ?: 0)
            tvBiosCount?.text = String.format("%,d", biosSec?.items?.size ?: 0)
            updateQuickPreview()
        }
    }

    private fun bindViews(v: View) {
        rootView = v.findViewById(R.id.homeRoot)
        btnProfile = v.findViewById(R.id.btnProfile)
        btnProfileIcon = v.findViewById(R.id.btnProfileIcon)
        tvCenterTitle = v.findViewById(R.id.tvCenterTitle)
        tvGreeting = v.findViewById(R.id.tvGreeting)
        btnThemeToggle = v.findViewById(R.id.btnThemeToggle)
        tvThemeBadge = v.findViewById(R.id.tvThemeBadge)

        btnEditor = v.findViewById(R.id.btnEditor)
        btnEditOverlay = v.findViewById(R.id.btnEditOverlay)
        tvStudioTitle = v.findViewById(R.id.tvStudioTitle)
        tvStudioSub = v.findViewById(R.id.tvStudioSub)
        iconStudioArrow = v.findViewById(R.id.iconStudioArrow)

        bentoStatsRow = v.findViewById(R.id.bentoStatsRow)
        cardBrowseNames = v.findViewById(R.id.cardBrowseNames)
        tvNamesCount = v.findViewById(R.id.tvNamesCount)
        tvNamesLabel = v.findViewById(R.id.tvNamesLabel)
        cardBrowseBios = v.findViewById(R.id.cardBrowseBios)
        tvBiosCount = v.findViewById(R.id.tvBiosCount)
        tvBiosLabel = v.findViewById(R.id.tvBiosLabel)
        cardSavedVault = v.findViewById(R.id.cardSavedVault)
        tvSavedCount = v.findViewById(R.id.tvSavedCount)
        tvSavedLabel = v.findViewById(R.id.tvSavedLabel)

        quickStylerBar = v.findViewById(R.id.quickStylerBar)
        iconQuickSparkle = v.findViewById(R.id.iconQuickSparkle)
        tvQuickSectionTitle = v.findViewById(R.id.tvQuickSectionTitle)
        btnCustomBuilder = v.findViewById(R.id.btnCustomBuilder)
        btnShuffleQuick = v.findViewById(R.id.btnShuffleQuick)
        etQuickName = v.findViewById(R.id.etQuickName)
        btnClearQuick = v.findViewById(R.id.btnClearQuick)
        rvQuickStyles = v.findViewById(R.id.rvQuickStyles)
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    private fun updateQuickPreview() {
        if (!::quickAdapter.isInitialized) return
        val ctx = context ?: return
        val raw = etQuickName?.text?.toString()?.trim().orEmpty()
        val sample = raw.ifEmpty { LocalStore.getUserName(ctx).ifBlank { "Sahil" } }
        val list = NameStyler.generateStyles(
            rawInput = sample,
            intros = cachedIntros,
            outros = cachedOutros,
            crowns = cachedCrowns,
            stars = cachedStars,
            alphabet = cachedAlphabet,
            seed = shuffleSeed
        )
        quickAdapter.submitResults(list)
    }

    private fun playEntranceAnimation() {
        val decel = DecelerateInterpolator(1.6f)
        val spring = OvershootInterpolator(1.06f)

        btnEditor?.apply {
            alpha = 0f
            scaleX = 0.94f
            scaleY = 0.94f
            animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320L).setInterpolator(spring).start()
        }

        bentoStatsRow?.apply {
            alpha = 0f
            translationY = 20f
            animate().alpha(1f).translationY(0f).setDuration(340L).setStartDelay(50L).setInterpolator(decel).start()
        }

        quickStylerBar?.apply {
            alpha = 0f
            translationY = 20f
            animate().alpha(1f).translationY(0f).setDuration(340L).setStartDelay(95L).setInterpolator(decel).start()
        }

        rvQuickStyles?.apply {
            alpha = 0f
            animate().alpha(1f).setDuration(360L).setStartDelay(130L).setInterpolator(decel).start()
        }
    }

    fun startAppSpotlightTour(onFinished: () -> Unit = {}) {
        val act = activity ?: return
        val customBtn = btnCustomBuilder ?: return
        val nameInput = etQuickName ?: return
        val refreshBtn = btnShuffleQuick ?: return
        val studioCard = btnEditor ?: return

        val steps = listOf(
            com.sahil.namemaker.ui.SpotlightStep(
                targetView = customBtn,
                title = "Custom Name Studio 👑",
                description = "Tap the glowing Custom 👑 button! Create your signature VIP name with custom letters, crowns, underlines, and multi-layer intros.",
                tapHint = "👆 Tap Custom 👑 inside the glow to try it!",
                circularCutout = true,
                extraPadDp = 14f,
                onSpotlightTap = { _, pause, resume ->
                    pause()
                    openCustomBuilder {
                        resume()
                    }
                }
            ),
            com.sahil.namemaker.ui.SpotlightStep(
                targetView = nameInput,
                title = "Tap & Type Any Name ✍️",
                description = "Tap this box anytime to enter any name. All 17+ VIP Telegram styles below update live as you type!",
                tapHint = "👆 Tap the name box or press Next →",
                circularCutout = false,
                extraPadDp = 8f,
                onSpotlightTap = { advance, _, _ ->
                    nameInput.requestFocus()
                    advance()
                }
            ),
            com.sahil.namemaker.ui.SpotlightStep(
                targetView = refreshBtn,
                title = "Generate New Styles ↻",
                description = "Tap \"New Styles ↻\" anytime to get fresh crowns, intros, and font mixes. Tap any style card below to copy immediately!",
                tapHint = "👆 Tap New Styles ↻ to shuffle previews!",
                circularCutout = true,
                extraPadDp = 12f,
                onSpotlightTap = { advance, _, _ ->
                    refreshBtn.performClick()
                    advance()
                }
            ),
            com.sahil.namemaker.ui.SpotlightStep(
                targetView = studioCard,
                title = "Full A–Z Symbol Studio ✏️",
                description = "Open Name Maker Studio for 2,300+ A–Z letters, clean CROWN tabs, and your Saved Vault. Enjoy creating!",
                tapHint = "🚀 Tap Finish to start exploring!",
                circularCutout = false,
                extraPadDp = 8f
            )
        )

        com.sahil.namemaker.ui.SpotlightIntroOverlay(act, steps, onFinished).attachAndStart()
    }

    fun openCustomBuilder(onDismissed: (() -> Unit)? = null) {
        val ctx = context ?: return
        val raw = etQuickName?.text?.toString()?.trim().orEmpty()
        val sample = raw.ifEmpty { LocalStore.getUserName(ctx).ifBlank { "Sahil" } }
        com.sahil.namemaker.ui.CustomBuilderDialog(
            context = ctx,
            initialText = sample,
            symbolTypeface = cachedSymbolTypeface,
            intros = cachedIntros,
            outros = cachedOutros,
            crowns = cachedCrowns,
            stars = cachedStars,
            alphabet = cachedAlphabet,
            onSavedVaultChanged = { refreshUI() },
            onDismissed = onDismissed
        ).show()
    }

    fun refreshUI() {
        val ctx = context ?: return
        val theme = ThemeManager.getCurrent(ctx)
        val onBg = ThemeManager.contrastOn(theme.bg)
        val onCard = ThemeManager.contrastOn(theme.cardBg)
        val stroke = if (theme.isDark) 0xFF2B2340.toInt() else 0x1A4A148C

        rootView?.setBackgroundColor(theme.bg)
        btnProfile?.setCardBackgroundColor(theme.cardBg)
        btnProfileIcon?.setColorFilter(onCard)

        val pillFill = if (theme.isDark) theme.cardBg else theme.dark
        btnThemeToggle?.background = ThemeManager.roundedCard(pillFill, stroke, 40f)
        tvThemeBadge?.text = if (theme.isDark) "AMOLED" else "Royal"
        tvThemeBadge?.setTextColor(if (theme.isDark) theme.accent else 0xFFFFFFFF.toInt())

        val name = LocalStore.getUserName(ctx)
        tvCenterTitle?.text = "Hello, $name"
        tvCenterTitle?.setTextColor(onBg)
        tvGreeting?.text = "@sahil_stylish  •  DM: @md_sahil_sk"
        tvGreeting?.setTextColor(if (theme.isDark) theme.accent else theme.dark)

        // Modern gradient fill for Hero Studio Card
        val gradColors = if (theme.isDark) {
            intArrayOf(0xFF3B0764.toInt(), 0xFF1F1038.toInt())
        } else {
            intArrayOf(0xFF4A148C.toInt(), 0xFF7B1FA2.toInt())
        }
        btnEditor?.setCardBackgroundColor(gradColors[0])
        val heroChild = btnEditor?.getChildAt(0)
        heroChild?.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, gradColors).apply {
            cornerRadius = 48f
        }
        btnEditOverlay?.setColorFilter(0xFFFFFFFF.toInt())
        tvStudioTitle?.setTextColor(0xFFFFFFFF.toInt())
        tvStudioSub?.setTextColor(0xFFE9D5FF.toInt())
        iconStudioArrow?.setColorFilter(0xFFFFFFFF.toInt())

        // Bento stat cards
        listOf(cardBrowseNames, cardBrowseBios, cardSavedVault).forEach { card ->
            card?.background = ThemeManager.roundedCard(theme.cardBg, stroke, 28f)
        }
        val countColor = if (theme.isDark) theme.accent else theme.dark
        val subColor = (onCard and 0x00FFFFFF) or 0x99000000.toInt()
        tvNamesCount?.setTextColor(countColor)
        tvBiosCount?.setTextColor(countColor)
        tvSavedCount?.setTextColor(0xFFF59E0B.toInt())
        tvNamesLabel?.setTextColor(subColor)
        tvBiosLabel?.setTextColor(subColor)
        tvSavedLabel?.setTextColor(subColor)

        val savedTotal = (LocalStore.getFavorites(ctx) + LocalStore.getSavedTexts(ctx)).distinct().size
        tvSavedCount?.text = "★ $savedTotal"

        // Quick Styler bar
        quickStylerBar?.background = ThemeManager.roundedCard(theme.cardBg, stroke, 28f)
        iconQuickSparkle?.setColorFilter(theme.accent)
        tvQuickSectionTitle?.setTextColor(onCard)
        val customFill = if (theme.isDark) theme.accent else theme.dark
        btnCustomBuilder?.background = ThemeManager.roundedCard(customFill, customFill, 28f)
        btnCustomBuilder?.setTextColor(ThemeManager.contrastOn(customFill))
        btnShuffleQuick?.background = ThemeManager.roundedCard(if (theme.isDark) 0xFF2B1C45.toInt() else 0xFFF3E5F5.toInt(), stroke, 28f)
        btnShuffleQuick?.setTextColor(countColor)

        val inputFill = if (theme.isDark) 0xFF110E1A.toInt() else 0xFFF6F1FA.toInt()
        etQuickName?.background = ThemeManager.roundedCard(inputFill, stroke, 32f)
        etQuickName?.setTextColor(onCard)
        etQuickName?.setHintTextColor(subColor)
        btnClearQuick?.setColorFilter(subColor)

        if (::quickAdapter.isInitialized) {
            quickAdapter.setTheme(theme)
            if (etQuickName?.text.isNullOrBlank()) {
                updateQuickPreview()
            }
        }
    }
}
