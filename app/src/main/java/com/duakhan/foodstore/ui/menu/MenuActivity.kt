package com.duakhan.foodstore.ui.menu

import com.duakhan.foodstore.LoginActivity
import com.duakhan.foodstore.MainActivity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.duakhan.foodstore.R
import com.duakhan.foodstore.data.CartManager
import com.duakhan.foodstore.data.MenuRepository
import com.duakhan.foodstore.ui.cart.CartActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.navigation.NavigationView

class MenuActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var toolbar: Toolbar
    private lateinit var navView: NavigationView
    private lateinit var toggle: ActionBarDrawerToggle

    private lateinit var rvMenu: RecyclerView
    private lateinit var chipGroupCategories: ChipGroup
    private lateinit var tvCartBadge: TextView
    private lateinit var cardBottomCartBar: MaterialCardView
    private lateinit var tvBottomCartCount: TextView
    private lateinit var tvBottomCartSubtotal: TextView
    private lateinit var menuAdapter: MenuAdapter

    private var selectedCategory: String = MenuRepository.CATEGORY_ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContentView(R.layout.activity_menu)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupNavigationDrawer()
        setupRecyclerView()
        setupCategoryChips()
        setupCartNavigation()
        refreshMenuAndCartBar()
    }

    override fun onResume() {
        super.onResume()
        refreshMenuAndCartBar()
    }

    private fun bindViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        toolbar = findViewById(R.id.toolBar)
        navView = findViewById(R.id.navView)

        rvMenu = findViewById(R.id.rvMenu)
        chipGroupCategories = findViewById(R.id.chipGroupCategories)
        tvCartBadge = findViewById(R.id.tvCartBadge)
        cardBottomCartBar = findViewById(R.id.cardBottomCartBar)
        tvBottomCartCount = findViewById(R.id.tvBottomCartCount)
        tvBottomCartSubtotal = findViewById(R.id.tvBottomCartSubtotal)
    }

    private fun setupNavigationDrawer() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.open_drawer,
            R.string.close_drawer
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.LoginOfMenu -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                }
                R.id.signUpOfMenu -> {
                    startActivity(Intent(this, MainActivity::class.java))
                }
                R.id.cartOfMenu -> {
                    startActivity(Intent(this, CartActivity::class.java))
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun setupRecyclerView() {
        menuAdapter = MenuAdapter(
            onAddClick = { item ->
                CartManager.addItem(item)
                updateCartIndicators()
            },
            onIncrementClick = { item ->
                CartManager.incrementItem(item.id)
                updateCartIndicators()
            },
            onDecrementClick = { item ->
                CartManager.decrementItem(item.id)
                updateCartIndicators()
            }
        )
        rvMenu.layoutManager = LinearLayoutManager(this)
        rvMenu.adapter = menuAdapter
    }

    private fun setupCategoryChips() {
        chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            selectedCategory = when (checkedId) {
                R.id.chipBurgers -> MenuRepository.CATEGORY_BURGERS
                R.id.chipFries -> MenuRepository.CATEGORY_FRIES
                R.id.chipDrinks -> MenuRepository.CATEGORY_DRINKS
                else -> MenuRepository.CATEGORY_ALL
            }
            menuAdapter.submitList(MenuRepository.getItemsByCategory(selectedCategory))
        }
    }

    private fun setupCartNavigation() {
        val openCart = View.OnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
        findViewById<FrameLayout>(R.id.btnHeaderCart).setOnClickListener(openCart)
        findViewById<MaterialButton>(R.id.btnViewCart).setOnClickListener(openCart)
    }

    private fun refreshMenuAndCartBar() {
        val items = MenuRepository.getItemsByCategory(selectedCategory)
        menuAdapter.submitList(items)
        if (items.isNotEmpty()) {
            menuAdapter.notifyItemRangeChanged(0, items.size)
        }
        updateCartIndicators()
    }

    private fun updateCartIndicators() {
        val totalCount = CartManager.getTotalItemCount()
        if (totalCount > 0) {
            tvCartBadge.visibility = View.VISIBLE
            tvCartBadge.text = totalCount.toString()

            cardBottomCartBar.visibility = View.VISIBLE
            tvBottomCartCount.text = if (totalCount == 1) {
                getString(R.string.store_cart_items_count_one, totalCount)
            } else {
                getString(R.string.store_cart_items_count_other, totalCount)
            }
            tvBottomCartSubtotal.text = getString(R.string.store_price_pkr, CartManager.getSubtotal())
        } else {
            tvCartBadge.visibility = View.GONE
            cardBottomCartBar.visibility = View.GONE
        }
    }
}