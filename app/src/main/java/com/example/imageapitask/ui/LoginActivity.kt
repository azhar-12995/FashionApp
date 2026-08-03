package com.example.imageapitask.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.imageapitask.R
import com.example.imageapitask.databinding.ActivityLoginBinding
import com.example.imageapitask.databinding.ActivityMainBinding
import com.example.imageapitask.local.SharedPreferencesManager

class LoginActivity : AppCompatActivity() {

    private val binding: ActivityLoginBinding by lazy {
        ActivityLoginBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.tvRegister.setOnClickListener {
            val intent = Intent(this,RegisterActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.btnLogin.setOnClickListener {
            if(binding.etEmail.text.isEmpty()){
                binding.etEmail.error = "Enter Email"
                return@setOnClickListener

            }else if(binding.etPassword.text.isEmpty()){
                binding.etPassword.error = "Enter Password"
                return@setOnClickListener
            }

            val sharedPrefs = SharedPreferencesManager.getInstance(applicationContext)



// Retrieve credentials
            val email = sharedPrefs.getSavedEmail()
            val password = sharedPrefs.getSavedPassword()

            if(binding.etEmail.text.toString().equals(email) && binding.etPassword.text.toString().equals(password)){
                val intent = Intent(this,MainActivity::class.java)
                startActivity(intent)
                finish()
            }else{
                Toast.makeText(this,"Invalid Credentials",Toast.LENGTH_SHORT).show()
            }

        }
    }
}