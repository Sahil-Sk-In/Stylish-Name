package com.sahil.namemaker.ui

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.sahil.namemaker.utils.LocalStore
import com.sahil.namemaker.utils.ThemeManager
import kotlin.math.max

data class SpotlightStep(
    val targetView: View,
    val title: String,
    val description: String,
    val tapHint: String,
    val circularCutout: Boolean = false,
    val extraPadDp: Float = 10f,
    val onSpotlightTap: ((advance: () -> Unit, pauseOverlay: () -> Unit, resumeOverlay: () -> Unit) -> Unit)? = null
)

@SuppressLint("ViewConstructor")
class SpotlightIntroOverlay(
    private val activity: Activity,
    private val steps: List<SpotlightStep>,
    private val onFinished: () -> Unit
) : FrameLayout(activity) {

    private val density = activity.resources.displayMetrics.density
    private var currentStepIndex = 0
    private var isPaused = false
    private var isClosing = false

    private val currentRect = RectF()
    private val startRect = RectF()
    private val targetRect = RectF()
    private var currentRadius = 24f * density
    private var startRadius = 24f * density
    private var targetRadius = 24f * density

    private var pulseProgress = 0f
    private var morphAnimator: ValueAnimator? = null
    private val pulseAnimator: ValueAnimator

    private val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDE06030E.toInt()
    }
    private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        color = 0xFFC084FC.toInt()
    }
    private val outerPulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
        color = 0xFFE879F9.toInt()
    }

    private val tooltipCard: LinearLayout
    private val tvStepBadge: TextView
    private val tvTitle: TextView
    private val tvDesc: TextView
    private val tvTapHint: TextView
    private val progressDotsRow: LinearLayout
    private val btnPrev: TextView
    private val btnSkip: TextView
    private val btnNext: TextView

    private val rootWindowLoc = IntArray(2)
    private var downInCutout = false

    init {
        setWillNotDraw(false)
        isClickable = true
        isFocusable = true

        // Build sleek elevated glassmorphic tooltip card
        tooltipCard = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (18 * density).toInt()
            setPadding(pad, pad, pad, pad)
            background = ThemeManager.roundedCard(0xFF1A122B.toInt(), 0xFF9333EA.toInt(), 24f)
            elevation = 16 * density
        }

        // Top row: Step pill + Skip
        val topRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        tvStepBadge = TextView(activity).apply {
            textSize = 11f
            setTextColor(0xFFE9D5FF.toInt())
            background = ThemeManager.roundedCard(0xFF3B1D6A.toInt(), 0x44C084FC, 14f)
            setPadding((10 * density).toInt(), (4 * density).toInt(), (10 * density).toInt(), (4 * density).toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        progressDotsRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        btnSkip = TextView(activity).apply {
            text = "Skip"
            textSize = 12f
            setTextColor(0xFFA78BFA.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding((10 * density).toInt(), (4 * density).toInt(), (6 * density).toInt(), (4 * density).toInt())
            setOnClickListener { closeTour() }
        }
        topRow.addView(tvStepBadge)
        topRow.addView(progressDotsRow)
        topRow.addView(btnSkip)
        tooltipCard.addView(topRow)

        tvTitle = TextView(activity).apply {
            textSize = 17.5f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, (12 * density).toInt(), 0, (6 * density).toInt())
        }
        tooltipCard.addView(tvTitle)

        tvDesc = TextView(activity).apply {
            textSize = 13.5f
            setTextColor(0xFFD8D0EA.toInt())
            setLineSpacing(3 * density, 1f)
        }
        tooltipCard.addView(tvDesc)

        tvTapHint = TextView(activity).apply {
            textSize = 12f
            setTextColor(0xFFFDE047.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            background = ThemeManager.roundedCard(0x22FACC15, 0x55FACC15, 14f)
            setPadding((12 * density).toInt(), (6 * density).toInt(), (12 * density).toInt(), (6 * density).toInt())
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.topMargin = (10 * density).toInt()
            layoutParams = lp
        }
        tooltipCard.addView(tvTapHint)

        // Bottom actions row
        val actionRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.topMargin = (14 * density).toInt()
            layoutParams = lp
        }
        btnPrev = TextView(activity).apply {
            text = "← Back"
            textSize = 12.5f
            setTextColor(0xFFD8B4FE.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            background = ThemeManager.roundedCard(0xFF281B45.toInt(), 0x33A855F7, 16f)
            setPadding((14 * density).toInt(), (9 * density).toInt(), (14 * density).toInt(), (9 * density).toInt())
            setOnClickListener {
                if (currentStepIndex > 0) showStep(currentStepIndex - 1, animate = true)
            }
        }
        val spacer = View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        }
        btnNext = TextView(activity).apply {
            text = "Next →"
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            background = ThemeManager.roundedCard(0xFF9333EA.toInt(), 0xFFC084FC.toInt(), 18f)
            setPadding((18 * density).toInt(), (10 * density).toInt(), (18 * density).toInt(), (10 * density).toInt())
            setOnClickListener { advanceStep() }
        }
        actionRow.addView(btnPrev)
        actionRow.addView(spacer)
        actionRow.addView(btnNext)
        tooltipCard.addView(actionRow)

        val cardLp = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            val hMargin = (18 * density).toInt()
            setMargins(hMargin, 0, hMargin, 0)
        }
        addView(tooltipCard, cardLp)

        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1350L
            repeatCount = ValueAnimator.INFINITE
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                pulseProgress = it.animatedValue as Float
                if (!isPaused) invalidate()
            }
        }
    }

    fun attachAndStart() {
        if (steps.isEmpty()) return
        val contentRoot = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        contentRoot.addView(
            this,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        alpha = 0f
        post {
            getLocationInWindow(rootWindowLoc)
            showStep(0, animate = false)
            pulseAnimator.start()
            animate().alpha(1f).setDuration(260L).setInterpolator(DecelerateInterpolator()).start()
        }
    }

    private fun computeStepBounds(step: SpotlightStep, outRect: RectF): Float {
        val vLoc = IntArray(2)
        step.targetView.getLocationInWindow(vLoc)
        getLocationInWindow(rootWindowLoc)

        val pad = step.extraPadDp * density
        val left = (vLoc[0] - rootWindowLoc[0]) - pad
        val top = (vLoc[1] - rootWindowLoc[1]) - pad
        val right = left + step.targetView.width + pad * 2f
        val bottom = top + step.targetView.height + pad * 2f

        if (step.circularCutout) {
            val cx = (left + right) * 0.5f
            val cy = (top + bottom) * 0.5f
            val w = right - left
            val h = bottom - top
            val diam = max(w, h)
            outRect.set(cx - diam * 0.5f, cy - diam * 0.5f, cx + diam * 0.5f, cy + diam * 0.5f)
            return diam * 0.5f
        } else {
            outRect.set(left, top, right, bottom)
            return 22f * density
        }
    }

    private fun showStep(index: Int, animate: Boolean) {
        if (index !in steps.indices) {
            closeTour()
            return
        }
        currentStepIndex = index
        val step = steps[index]

        val nextRadius = computeStepBounds(step, targetRect)
        targetRadius = nextRadius

        if (!animate) {
            currentRect.set(targetRect)
            currentRadius = targetRadius
            invalidate()
        } else {
            startRect.set(currentRect)
            startRadius = currentRadius
            morphAnimator?.cancel()
            morphAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 320L
                interpolator = FastOutSlowInInterpolator()
                addUpdateListener { anim ->
                    val f = anim.animatedValue as Float
                    currentRect.set(
                        startRect.left + (targetRect.left - startRect.left) * f,
                        startRect.top + (targetRect.top - startRect.top) * f,
                        startRect.right + (targetRect.right - startRect.right) * f,
                        startRect.bottom + (targetRect.bottom - startRect.bottom) * f
                    )
                    currentRadius = startRadius + (targetRadius - startRadius) * f
                    invalidate()
                }
                start()
            }
        }

        // Bind card copy
        tvStepBadge.text = "STEP ${index + 1} OF ${steps.size}"
        tvTitle.text = step.title
        tvDesc.text = step.description
        tvTapHint.text = step.tapHint
        btnPrev.visibility = if (index > 0) View.VISIBLE else View.INVISIBLE
        btnNext.text = if (index == steps.lastIndex) "Finish 🚀" else "Next →"
        updateProgressDots()

        // Position tooltip cleanly above or below spotlight cutout
        tooltipCard.post {
            val containerH = if (height > 0) height else resources.displayMetrics.heightPixels
            val cardH = tooltipCard.height
            val marginGap = 20f * density
            val targetCenterY = (targetRect.top + targetRect.bottom) * 0.5f

            val lp = tooltipCard.layoutParams as LayoutParams
            val desiredTop = if (targetCenterY < containerH * 0.52f) {
                (targetRect.bottom + marginGap).coerceAtMost((containerH - cardH - 20 * density))
            } else {
                (targetRect.top - cardH - marginGap).coerceAtLeast(24 * density)
            }
            lp.topMargin = desiredTop.toInt()
            tooltipCard.layoutParams = lp

            tooltipCard.animate().cancel()
            tooltipCard.alpha = 0f
            tooltipCard.translationY = if (targetCenterY < containerH * 0.52f) 18f else -18f
            tooltipCard.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(240L)
                .setInterpolator(DecelerateInterpolator(1.5f))
                .start()
        }

        // Bounce tap hint subtly
        tvTapHint.animate().cancel()
        tvTapHint.scaleX = 0.94f
        tvTapHint.scaleY = 0.94f
        tvTapHint.animate().scaleX(1f).scaleY(1f).setDuration(260L).start()
    }

    private fun updateProgressDots() {
        progressDotsRow.removeAllViews()
        steps.indices.forEach { i ->
            val active = i == currentStepIndex
            val dot = View(activity).apply {
                background = ThemeManager.roundedCard(
                    if (active) 0xFFC084FC.toInt() else 0x55A78BFA,
                    0x00000000,
                    6f
                )
                layoutParams = LinearLayout.LayoutParams(
                    ((if (active) 18 else 6) * density).toInt(),
                    (6 * density).toInt()
                ).apply {
                    marginEnd = (5 * density).toInt()
                }
            }
            progressDotsRow.addView(dot)
        }
    }

    private fun advanceStep() {
        if (currentStepIndex + 1 < steps.size) {
            showStep(currentStepIndex + 1, animate = true)
        } else {
            closeTour()
        }
    }

    private fun pauseForInteraction() {
        isPaused = true
        visibility = View.GONE
    }

    private fun resumeFromInteraction() {
        if (isClosing) return
        isPaused = false
        visibility = View.VISIBLE
        post { advanceStep() }
    }

    private fun closeTour() {
        if (isClosing) return
        isClosing = true
        LocalStore.setSpotlightSeen(activity, true)
        morphAnimator?.cancel()
        pulseAnimator.cancel()
        animate().alpha(0f).setDuration(200L).withEndAction {
            (parent as? ViewGroup)?.removeView(this)
            onFinished()
        }.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (currentRect.isEmpty) return

        val layerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)
        canvas.drawRoundRect(currentRect, currentRadius, currentRadius, clearPaint)
        canvas.restoreToCount(layerId)

        // Crisp inner glow ring
        canvas.drawRoundRect(currentRect, currentRadius, currentRadius, ringPaint)

        // Animated expanding outer halo pulse
        val expand = pulseProgress * (20f * density)
        val pulseAlpha = ((1f - pulseProgress) * 190f).toInt().coerceIn(0, 255)
        outerPulsePaint.alpha = pulseAlpha
        val pulseRect = RectF(
            currentRect.left - expand,
            currentRect.top - expand,
            currentRect.right + expand,
            currentRect.bottom + expand
        )
        val pulseR = currentRadius + expand
        canvas.drawRoundRect(pulseRect, pulseR, pulseR, outerPulsePaint)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isPaused || isClosing) return false

        val hitMargin = 10f * density
        val insideCutout = event.x in (currentRect.left - hitMargin)..(currentRect.right + hitMargin) &&
            event.y in (currentRect.top - hitMargin)..(currentRect.bottom + hitMargin)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downInCutout = insideCutout
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (downInCutout && insideCutout) {
                    val step = steps.getOrNull(currentStepIndex)
                    val handler = step?.onSpotlightTap
                    if (handler != null) {
                        handler(::advanceStep, ::pauseForInteraction, ::resumeFromInteraction)
                    } else {
                        advanceStep()
                    }
                }
                downInCutout = false
                return true
            }
        }
        return true
    }
}
