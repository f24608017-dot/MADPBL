package com.duakhan.foodstore

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen().apply{
            setOnExitAnimationListener { splash->
                val rotationAnimator = ValueAnimator.ofFloat(0f,90f)
                rotationAnimator.duration=300
                rotationAnimator.addUpdateListener {
                    splash.iconView.rotation = it.animatedValue as Float
                }
                rotationAnimator.doOnEnd {
                    startActivity(Intent(this@SplashScreen,
                        MainActivity::class.java))
                    splash.remove()
                    if (android.os.Build.VERSION.SDK_INT >=
                        android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        overrideActivityTransition(OVERRIDE_TRANSITION_OPEN,
                            0, 0)
                    } else {
                        @Suppress("DEPRECATION")
                        overridePendingTransition(0, 0)
                    }
                    finish()
                }
                rotationAnimator.start()
            }
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main))
        { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}