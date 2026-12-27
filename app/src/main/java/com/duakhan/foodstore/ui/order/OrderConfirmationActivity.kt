package com.duakhan.foodstore.ui.order

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.duakhan.foodstore.R
import com.duakhan.foodstore.model.OrderSummary
import com.duakhan.foodstore.ui.menu.MenuActivity
import com.google.android.material.button.MaterialButton

/**
 * Post-checkout screen showing order ID, ETA/distance, interactive 4-step tracker, and summary.
 */
class OrderConfirmationActivity : AppCompatActivity() {

    private lateinit var tvOrderId: TextView
    private lateinit var tvEstimatedTime: TextView
    private lateinit var tvDistanceAway: TextView
    private lateinit var btnSimulateStep: MaterialButton
    private lateinit var layoutOrderItemsContainer: LinearLayout
    private lateinit var tvOrderSubtotal: TextView
    private lateinit var tvOrderDeliveryFee: TextView
    private lateinit var tvOrderTotal: TextView

    private lateinit var stepCircles: List<TextView>
    private lateinit var stepLabels: List<TextView>
    private lateinit var stepLines: List<View>

    private var currentStep: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContentView(R.layout.activity_order_confirmation)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val orderSummary = readOrderSummaryExtra()
        if (orderSummary == null) {
            navigateBackToMenu()
            return
        }

        currentStep = orderSummary.statusStep.coerceIn(0, MAX_STEP)
        bindViews()
        populateOrderDetails(orderSummary)
        renderStatusTracker()
        setupListeners()
    }

    private fun readOrderSummaryExtra(): OrderSummary? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_ORDER_SUMMARY, OrderSummary::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_ORDER_SUMMARY) as? OrderSummary
        }
    }

    private fun bindViews() {
        tvOrderId = findViewById(R.id.tvOrderId)
        tvEstimatedTime = findViewById(R.id.tvEstimatedTime)
        tvDistanceAway = findViewById(R.id.tvDistanceAway)
        btnSimulateStep = findViewById(R.id.btnSimulateStep)
        layoutOrderItemsContainer = findViewById(R.id.layoutOrderItemsContainer)
        tvOrderSubtotal = findViewById(R.id.tvOrderSubtotal)
        tvOrderDeliveryFee = findViewById(R.id.tvOrderDeliveryFee)
        tvOrderTotal = findViewById(R.id.tvOrderTotal)

        stepCircles = listOf(
            findViewById(R.id.tvStepCircle1),
            findViewById(R.id.tvStepCircle2),
            findViewById(R.id.tvStepCircle3),
            findViewById(R.id.tvStepCircle4)
        )
        stepLabels = listOf(
            findViewById(R.id.tvStepLabel1),
            findViewById(R.id.tvStepLabel2),
            findViewById(R.id.tvStepLabel3),
            findViewById(R.id.tvStepLabel4)
        )
        stepLines = listOf(
            findViewById(R.id.lineStep1To2),
            findViewById(R.id.lineStep2To3),
            findViewById(R.id.lineStep3To4)
        )
    }

    private fun populateOrderDetails(order: OrderSummary) {
        tvOrderId.text = getString(R.string.store_order_id_format, order.orderId)
        tvEstimatedTime.text = getString(R.string.store_eta_away_format, order.estimatedMinutes)
        tvDistanceAway.text = getString(R.string.store_distance_away_format, order.distanceKm)

        layoutOrderItemsContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        order.items.forEach { cartItem ->
            val row = inflater.inflate(R.layout.item_order_line, layoutOrderItemsContainer, false)
            row.findViewById<TextView>(R.id.tvOrderLineName).text = getString(
                R.string.store_order_item_qty_name,
                cartItem.quantity,
                cartItem.menuItem.name
            )
            row.findViewById<TextView>(R.id.tvOrderLinePrice).text = getString(
                R.string.store_price_pkr,
                cartItem.totalPrice
            )
            layoutOrderItemsContainer.addView(row)
        }

        tvOrderSubtotal.text = getString(R.string.store_price_pkr, order.subtotal)
        tvOrderDeliveryFee.text = getString(R.string.store_price_pkr, order.deliveryFee)
        tvOrderTotal.text = getString(R.string.store_price_pkr, order.total)
    }

    private fun renderStatusTracker() {
        val amber = ContextCompat.getColor(this, R.color.store_accent_amber)
        val pendingBg = ContextCompat.getColor(this, R.color.store_status_pending)
        val onAmber = ContextCompat.getColor(this, R.color.store_text_on_amber)
        val mutedText = ContextCompat.getColor(this, R.color.store_text_muted)
        val primaryText = ContextCompat.getColor(this, R.color.store_text_primary)
        val secondaryText = ContextCompat.getColor(this, R.color.store_text_secondary)

        stepCircles.forEachIndexed { index, circle ->
            val isReached = index <= currentStep
            circle.backgroundTintList = ColorStateList.valueOf(if (isReached) amber else pendingBg)
            circle.setTextColor(if (isReached) onAmber else secondaryText)
            circle.text = if (index < currentStep || (index == MAX_STEP && currentStep == MAX_STEP)) {
                "✓"
            } else {
                (index + 1).toString()
            }
        }

        stepLines.forEachIndexed { index, line ->
            val isDone = index < currentStep
            line.setBackgroundColor(if (isDone) amber else pendingBg)
        }

        stepLabels.forEachIndexed { index, label ->
            when {
                index == currentStep -> {
                    label.setTextColor(amber)
                    label.setTypeface(null, Typeface.BOLD)
                }
                index < currentStep -> {
                    label.setTextColor(primaryText)
                    label.setTypeface(null, Typeface.NORMAL)
                }
                else -> {
                    label.setTextColor(mutedText)
                    label.setTypeface(null, Typeface.NORMAL)
                }
            }
        }

        val isDelivered = currentStep >= MAX_STEP
        btnSimulateStep.isEnabled = !isDelivered
        btnSimulateStep.text = getString(
            if (isDelivered) R.string.store_order_delivered_done else R.string.store_simulate_next_step
        )
    }

    private fun setupListeners() {
        btnSimulateStep.setOnClickListener {
            if (currentStep < MAX_STEP) {
                currentStep++
                renderStatusTracker()
            }
        }

        findViewById<MaterialButton>(R.id.btnBackToMenu).setOnClickListener {
            navigateBackToMenu()
        }
    }

    private fun navigateBackToMenu() {
        val intent = Intent(this, MenuActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }

    companion object {
        const val EXTRA_ORDER_SUMMARY = "extra_order_summary"
        private const val MAX_STEP = 3
    }
}
