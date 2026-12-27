package com.duakhan.foodstore.ui.cart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.duakhan.foodstore.R
import com.duakhan.foodstore.data.CartManager
import com.duakhan.foodstore.ui.order.OrderConfirmationActivity
import com.google.android.material.button.MaterialButton

/**
 * Displays active cart line items, price breakdown, empty state, and order placement trigger.
 */
class CartActivity : AppCompatActivity() {

    private lateinit var layoutEmptyCart: View
    private lateinit var layoutCartContent: View
    private lateinit var rvCart: RecyclerView
    private lateinit var tvCartSubtotal: TextView
    private lateinit var tvCartDeliveryFee: TextView
    private lateinit var tvCartTotal: TextView
    private lateinit var cartAdapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContentView(R.layout.activity_cart)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupRecyclerView()
        setupListeners()
        refreshCartUi()
    }

    private fun bindViews() {
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart)
        layoutCartContent = findViewById(R.id.layoutCartContent)
        rvCart = findViewById(R.id.rvCart)
        tvCartSubtotal = findViewById(R.id.tvCartSubtotal)
        tvCartDeliveryFee = findViewById(R.id.tvCartDeliveryFee)
        tvCartTotal = findViewById(R.id.tvCartTotal)
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onIncrementClick = { cartItem ->
                CartManager.incrementItem(cartItem.menuItem.id)
                refreshCartUi()
            },
            onDecrementClick = { cartItem ->
                CartManager.decrementItem(cartItem.menuItem.id)
                refreshCartUi()
            },
            onRemoveClick = { cartItem ->
                CartManager.removeItem(cartItem.menuItem.id)
                refreshCartUi()
            }
        )
        rvCart.layoutManager = LinearLayoutManager(this)
        rvCart.adapter = cartAdapter
    }

    private fun setupListeners() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnBrowseMenu).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnPlaceOrder).setOnClickListener {
            if (CartManager.getItems().isEmpty()) return@setOnClickListener
            val orderSummary = CartManager.placeOrder()
            val intent = Intent(this, OrderConfirmationActivity::class.java).apply {
                putExtra(OrderConfirmationActivity.EXTRA_ORDER_SUMMARY, orderSummary)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun refreshCartUi() {
        val items = CartManager.getItems()
        if (items.isEmpty()) {
            layoutEmptyCart.visibility = View.VISIBLE
            layoutCartContent.visibility = View.GONE
            return
        }

        layoutEmptyCart.visibility = View.GONE
        layoutCartContent.visibility = View.VISIBLE
        cartAdapter.submitList(items)

        tvCartSubtotal.text = getString(R.string.store_price_pkr, CartManager.getSubtotal())
        tvCartDeliveryFee.text = getString(R.string.store_price_pkr, CartManager.getDeliveryFee())
        tvCartTotal.text = getString(R.string.store_price_pkr, CartManager.getTotal())
    }
}
