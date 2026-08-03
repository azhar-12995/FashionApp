package com.example.imageapitask.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.imageapitask.R
import com.example.imageapitask.databinding.ActivityLoginBinding
import com.example.imageapitask.databinding.ActivityRegisterBinding
import com.example.imageapitask.local.SharedPreferencesManager

class RegisterActivity : AppCompatActivity() {
    private val binding: ActivityRegisterBinding by lazy {
        ActivityRegisterBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.tvLogin.setOnClickListener {
            val intent = Intent(this,LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.btnRegister.setOnClickListener {
            if(binding.etName.text.isEmpty()){
                binding.etName.error = "Enter Name"
                return@setOnClickListener
            }else if(binding.etEmail.text.isEmpty()){
                binding.etEmail.error = "Enter Email"
                return@setOnClickListener
            }else if(binding.etPassword.text.isEmpty()){
                binding.etPassword.error = "Enter Password"
                return@setOnClickListener

            }else if(binding.etRepassword.text.isEmpty()){
                binding.etRepassword.error = "Re-Enter Password"
                return@setOnClickListener
            }
            if(!binding.etPassword.text.toString().equals(binding.etRepassword.text.toString())){
                Toast.makeText(this,"Enter same password",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val sharedPrefs = SharedPreferencesManager.getInstance(applicationContext)

// Save credentials
            sharedPrefs.saveCredentials(binding.etEmail.text.toString(), binding.etPassword.text.toString())
            val intent = Intent(this,LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}