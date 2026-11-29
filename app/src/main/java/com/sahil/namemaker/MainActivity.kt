package com.sahil.namemaker

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import com.sahil.namemaker.data.OfflineRepository
import com.sahil.namemaker.databinding.ActivityMainBinding
import com.sahil.namemaker.fragment.CatalogFragment
import com.sahil.namemaker.fragment.HomeFragment
import com.sahil.namemaker.utils.FontUtils
import com.sahil.namemaker.utils.LocalStore
import com.sahil.namemaker.utils.ThemeManager
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG_HOME = "tab_home"
        private const val TAG_CATALOG = "tab_catalog"
    }

    private lateinit var binding: ActivityMainBinding
    private var currentTag = TAG_HOME
    private val tabHistory = mutableListOf<String>()
    private var exitDialog: androidx.appcompat.app.AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_NameMaker)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.tabHost, HomeFragment(), TAG_HOME)
                .add(R.id.tabHost, CatalogFragment(), TAG_CATALOG)
                .commitNow()
        }

        setupBottomNav()
        setupDrawer()
        setupBackNavigation()
        switchTab(TAG_HOME)
        applyCurrentTheme()

        if (savedInstanceState == null) {
            playOpeningTransition()
            when {
                !LocalStore.hasSetUserName(this) -> {
                    window.decorView.postDelayed({
                        if (!isFinishing && !isDestroyed) {
                            showWelcomeNameDialog()
                        }
                    }, 380L)
                }
                !LocalStore.hasSeenSpotlight(this) -> {
                    window.decorView.postDelayed({
                        if (!isFinishing && !isDestroyed) {
                            startHomeSpotlightTour { scheduleUpdateCheck(600L) }
                        }
                    }, 680L)
                }
                else -> scheduleUpdateCheck(1800L)
            }
        }

        // Pre-warm fonts and assets in background after first frame so Studio & Catalog open instantly
        window.decorView.post {
            lifecycleScope.launch {
                val appCtx = applicationContext
                val fontJob = async { FontUtils.loadSymbolTypefaceAsync(appCtx) }
                val catalogJob = async { OfflineRepository.getCatalog(appCtx) }
                val alphabetJob = async { OfflineRepository.getAlphabet(appCtx) }
                fontJob.await()
                catalogJob.await()
                alphabetJob.await()
            }
        }
    }

    private fun playOpeningTransition() {
        val interp = DecelerateInterpolator(1.6f)
        binding.mainContentRoot.alpha = 0f
        binding.mainContentRoot.animate()
            .alpha(1f)
            .setDuration(280L)
            .setInterpolator(interp)
            .start()

        binding.bottomNav.alpha = 0f
        binding.bottomNav.translationY = 40f
        binding.bottomNav.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(360L)
            .setStartDelay(80L)
            .setInterpolator(interp)
            .start()
    }

    private fun setupBottomNav() {
        binding.tabHome.setOnClickListener { switchTab(TAG_HOME) }
        binding.tabCatalog.setOnClickListener { switchTab(TAG_CATALOG) }
    }

    private fun setupDrawer() {
        updateNavHeader()
        binding.navigationView.getHeaderView(0)?.findViewById<TextView>(R.id.tvNavBio)?.setOnClickListener {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            openExternalUrl("https://t.me/sahil_stylish")
        }
        binding.navigationView.setNavigationItemSelectedListener { item ->
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            when (item.itemId) {
                R.id.nav_change_name -> showChangeNameDialog()
                R.id.nav_theme -> showThemePickerDialog()
                R.id.nav_tour -> startHomeSpotlightTour()
                R.id.nav_channel -> openExternalUrl("https://t.me/sahil_stylish")
                R.id.nav_dm -> openExternalUrl("https://t.me/md_sahil_sk")
                R.id.nav_update -> com.sahil.namemaker.utils.UpdateChecker.checkForUpdates(this, manualCheck = true)
            }
            true
        }
    }

    fun openExternalUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "No app found to open link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateNavHeader() {
        val header = binding.navigationView.getHeaderView(0) ?: return
        header.findViewById<TextView>(R.id.tvNavName)?.text = LocalStore.getUserName(this)
    }

    fun openCatalogTab(mode: String) {
        switchTab(TAG_CATALOG)
        (supportFragmentManager.findFragmentByTag(TAG_CATALOG) as? CatalogFragment)?.selectFilter(mode)
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    return
                }
                if (tabHistory.isNotEmpty()) {
                    val previousTab = tabHistory.removeAt(tabHistory.lastIndex)
                    switchTab(previousTab, addToHistory = false)
                    return
                }
                showExitConfirmDialog()
            }
        })
    }

    private fun showExitConfirmDialog() {
        if (exitDialog?.isShowing == true) {
            exitDialog?.dismiss()
            finish()
            return
        }
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Exit App?")
            .setMessage("Are you sure you want to exit Name Maker?")
            .setPositiveButton("Yes") { _, _ ->
                finish()
            }
            .setNegativeButton("No", null)
            .create()

        dialog.setOnKeyListener { d, keyCode, event ->
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK) {
                if (event.action == android.view.KeyEvent.ACTION_UP) {
                    d.dismiss()
                    finish()
                }
                true
            } else {
                false
            }
        }
        exitDialog = dialog
        dialog.show()
    }

    fun switchTab(tag: String, addToHistory: Boolean = true) {
        val changed = currentTag != tag
        if (changed && addToHistory) {
            if (tabHistory.lastOrNull() != currentTag) {
                tabHistory.add(currentTag)
            }
            if (tabHistory.size > 10) {
                tabHistory.removeAt(0)
            }
        }
        currentTag = tag
        val tx = supportFragmentManager.beginTransaction()
        tx.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
        listOf(TAG_HOME, TAG_CATALOG).forEach { t ->
            val frag = supportFragmentManager.findFragmentByTag(t)
            if (frag != null) {
                if (t == tag) tx.show(frag) else tx.hide(frag)
            }
        }
        tx.commitAllowingStateLoss()
        updateBottomNavStyles()
        if (changed) {
            val target = if (tag == TAG_HOME) binding.tabHome else binding.tabCatalog
            target.animate().cancel()
            target.scaleX = 0.94f
            target.scaleY = 0.94f
            target.animate().scaleX(1f).scaleY(1f).setDuration(120L).setInterpolator(android.view.animation.OvershootInterpolator(1.4f)).start()
        }
    }

    private fun updateBottomNavStyles() {
        val theme = ThemeManager.getCurrent(this)
        val activeColor = if (theme.isDark) theme.accent else 0xFFFFFFFF.toInt()
        val inactiveColor = if (theme.isDark) 0xFF94A3B8.toInt() else 0xFFD8B4FE.toInt()
        val activePill = if (theme.isDark) 0x28BB86FC else 0x28FFFFFF

        val tabs = listOf(
            Triple(TAG_HOME, binding.tabHome, binding.iconHome to binding.labelHome),
            Triple(TAG_CATALOG, binding.tabCatalog, binding.iconCatalog to binding.labelCatalog)
        )

        tabs.forEach { (tag, container, views) ->
            val selected = tag == currentTag
            val c = if (selected) activeColor else inactiveColor
            container.background = if (selected) ThemeManager.roundedCard(activePill, 0x00000000, 34f) else null
            views.first.setColorFilter(c)
            views.second.setTextColor(c)
        }
    }

    private fun scheduleUpdateCheck(delayMs: Long) {
        window.decorView.postDelayed({
            if (!isFinishing && !isDestroyed) {
                com.sahil.namemaker.utils.UpdateChecker.checkForUpdates(this, manualCheck = false)
            }
        }, delayMs)
    }

    fun startHomeSpotlightTour(onFinished: () -> Unit = {}) {
        switchTab(TAG_HOME)
        window.decorView.postDelayed({
            if (!isFinishing && !isDestroyed) {
                (supportFragmentManager.findFragmentByTag(TAG_HOME) as? HomeFragment)
                    ?.startAppSpotlightTour(onFinished)
            }
        }, 160L)
    }

    private fun showWelcomeNameDialog() {
        val density = resources.displayMetrics.density
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding((20 * density).toInt(), (12 * density).toInt(), (20 * density).toInt(), (4 * density).toInt())
        }
        val input = EditText(this).apply {
            hint = "Enter your name (e.g. Sahil)"
            isSingleLine = true
            setPadding((16 * density).toInt(), (14 * density).toInt(), (16 * density).toInt(), (14 * density).toInt())
            val theme = ThemeManager.getCurrent(this@MainActivity)
            background = ThemeManager.roundedCard(theme.cardBg, 0x337C4DFF, 16f)
            setTextColor(ThemeManager.contrastOn(theme.cardBg))
            setHintTextColor((ThemeManager.contrastOn(theme.cardBg) and 0x00FFFFFF) or 0x77000000.toInt())
        }
        container.addView(input)

        val finishOnboarding = {
            updateNavHeader()
            (supportFragmentManager.findFragmentByTag(TAG_HOME) as? HomeFragment)?.refreshUI()
            if (!LocalStore.hasSeenSpotlight(this)) {
                window.decorView.postDelayed({
                    if (!isFinishing && !isDestroyed) {
                        startHomeSpotlightTour { scheduleUpdateCheck(600L) }
                    }
                }, 260L)
            } else {
                scheduleUpdateCheck(1200L)
            }
        }

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Welcome to Name Maker ✨")
            .setMessage("What should we call you? Your name will personalize live VIP style previews.")
            .setView(container)
            .setCancelable(false)
            .setPositiveButton("Get Started 🚀") { _, _ ->
                val entered = input.text.toString().trim()
                LocalStore.setUserName(this, entered.ifEmpty { "Sahil" })
                finishOnboarding()
            }
            .setNegativeButton("Skip") { _, _ ->
                LocalStore.setUserName(this, "Sahil")
                finishOnboarding()
            }
            .show()
    }

    fun showChangeNameDialog() {
        val input = EditText(this).apply {
            setText(LocalStore.getUserName(this@MainActivity))
            hint = "Display Name"
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle("Change Display Name")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                LocalStore.setUserName(this, input.text.toString())
                updateNavHeader()
                (supportFragmentManager.findFragmentByTag(TAG_HOME) as? HomeFragment)?.refreshUI()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun showThemePickerDialog() {
        AlertDialog.Builder(this)
            .setTitle("Select App Theme")
            .setSingleChoiceItems(ThemeManager.getThemeNames(), ThemeManager.getCurrentIndex(this)) { dialog, which ->
                ThemeManager.setIndex(this, which)
                applyCurrentTheme()
                dialog.dismiss()
            }
            .show()
    }

    fun applyCurrentTheme() {
        val theme = ThemeManager.getCurrent(this)
        binding.drawerLayout.setBackgroundColor(theme.bg)
        binding.mainContentRoot.setBackgroundColor(theme.bg)
        binding.bottomNav.background = ThemeManager.roundedCard(theme.dark, 0x33FFFFFF, 44f)
        binding.navigationView.setBackgroundColor(theme.dark)
        val navContrast = if (theme.isDark) theme.accent else 0xFFF3E5F5.toInt()
        val tintList = android.content.res.ColorStateList.valueOf(navContrast)
        binding.navigationView.itemIconTintList = tintList
        binding.navigationView.itemTextColor = tintList
        binding.navigationView.getHeaderView(0)?.let { hdr ->
            hdr.findViewById<android.view.View>(R.id.navHeaderRoot)?.setBackgroundColor(theme.dark)
            hdr.findViewById<TextView>(R.id.tvNavBio)?.setTextColor(navContrast)
        }

        window.statusBarColor = theme.dark
        window.navigationBarColor = theme.bg

        updateBottomNavStyles()

        (supportFragmentManager.findFragmentByTag(TAG_HOME) as? HomeFragment)?.refreshUI()
        (supportFragmentManager.findFragmentByTag(TAG_CATALOG) as? CatalogFragment)?.applyTheme()
    }
}
