package com.example.imageapitask.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import com.example.imageapitask.R
import com.example.imageapitask.local.SharedPreferencesManager

class SplashActivity : AppCompatActivity() {

    private val splashTimeOut: Long = 2000 // in milliseconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler().postDelayed({
            // This code will run after the specified time (splashTimeOut) has passed

            val sharedPrefs = SharedPreferencesManager.getInstance(applicationContext)

            if (sharedPrefs.areCredentialsSaved()) {
                val mainIntent = Intent(this, MainActivity::class.java)
                startActivity(mainIntent)
                finish()
            } else {
                val mainIntent = Intent(this, LoginActivity::class.java)
                startActivity(mainIntent)
                finish()
            }


        }, splashTimeOut)
    }
}
