package com.duakhan.foodstore

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout

class NavigationView : AppCompatActivity() {

    private lateinit var toolbar : Toolbar
    private lateinit var navView : com.google.android.material.navigation.NavigationView

    private lateinit var drawerLayout : DrawerLayout

    private lateinit var toggle : ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_navigation_view)

        toolbar = findViewById<Toolbar>(R.id.toolBar)
        setSupportActionBar(toolbar)

        navView = findViewById(R.id.navView)

        drawerLayout = findViewById(R.id.drawerLayout)
        toggle = ActionBarDrawerToggle(this,drawerLayout,toolbar,
            R.string.open_drawer,R.string.close_drawer)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navView.setNavigationItemSelectedListener {
            item ->
            when(item.itemId){
                R.id.LoginOfMenu-> {
                    Toast.makeText(this,"Home Clicked...",Toast.LENGTH_SHORT).show()
                }
                R.id.signUpOfMenu->{
                    Toast.makeText(this,"My profile clicked...",Toast.LENGTH_SHORT).show()
                }
                R.id.settings ->{
                    Toast.makeText(this,"Settings Clicked",Toast.LENGTH_SHORT).show()
                }
                R.id.message->{
                    Toast.makeText(this,"Messages clicked",Toast.LENGTH_SHORT).show()
                }
            }
            drawerLayout.closeDrawers()
            true
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}