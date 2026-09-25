package com.sharynin.myfirstapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {
    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var checkBoxAutoLogin: CheckBox
    private lateinit var buttonLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        buttonLogin.setOnClickListener { onLoginClicked() }
    }

    private fun initViews() {
        editTextLogin = findViewById<EditText>(R.id.editTextLogin)
        editTextPassword = findViewById<EditText>(R.id.editTextPassword)
        checkBoxAutoLogin = findViewById<CheckBox>(R.id.checkBoxAutoLogin)
        buttonLogin = findViewById<Button>(R.id.buttonLogin)
    }

    private fun onLoginClicked() {
        val enteredLogin = editTextLogin.text.toString().trim()
        val enteredPassword = editTextPassword.text.toString()

        val savedLogin = AuthRepository.getLogin(this)
        val savedPassword = AuthRepository.getPassword(this)

        if (enteredLogin == savedLogin && enteredPassword == savedPassword) {
            // данные совпали — запоминаем состояние галочки автологина
            AuthRepository.setAutoLogin(this, checkBoxAutoLogin.isChecked)

            startActivity(Intent(this, ContentActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
        }
    }
}