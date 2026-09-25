package com.sharynin.myfirstapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.Color
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class RegistrationActivity : AppCompatActivity() {
    private lateinit var tabPhone: TextView
    private lateinit var tabEmail: TextView
    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var editTextPasswordConfirm: EditText
    private lateinit var buttonRegister: Button

    // Цвета вкладок
    val colorActive = Color.parseColor("#6200EE")
    val colorInactive = Color.parseColor("#9E9E9E")

    // Текущий режим
    var isEmailMode = true

    val emailRegex = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
    val phoneRegex = Regex("""^\+[1-9]\d{7,14}$""")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registration)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupListeners()
        setMode(true)
    }

    private fun initViews() {
        // Связывание переменные с элементами
        tabPhone = findViewById<TextView>(R.id.textViewTabPhone)
        tabEmail = findViewById<TextView>(R.id.textViewTabEmail)
        editTextLogin = findViewById<EditText>(R.id.editTextRegLogin)
        editTextPassword = findViewById<EditText>(R.id.editTextRegPassword)
        editTextPasswordConfirm = findViewById<EditText>(R.id.editTextRegPasswordConfirm)
        buttonRegister = findViewById<Button>(R.id.buttonRegister)
    }

    private fun setupListeners() {
        // Переключение режима по нажатию на вкладки
        tabPhone.setOnClickListener { setMode(false) }
        tabEmail.setOnClickListener { setMode(true) }

        // Проверка полей по нажатию «Зарегистрироваться»
        buttonRegister.setOnClickListener { onRegisterClicked() }
    }

    private fun onRegisterClicked() {
        val login = editTextLogin.text.toString().trim()
        val password = editTextPassword.text.toString()
        val passwordConfirm = editTextPasswordConfirm.text.toString()

        val errorMessage = validateInput(login, password, passwordConfirm)

        if (errorMessage != null) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        } else {
            AuthRepository.saveUser(this, login, password)
            AuthRepository.setAutoLogin(this, false) // галочки на регистрации нет — автологин выключен

            startActivity(Intent(this, ContentActivity::class.java))
            finish()
        }
    }

    private fun validateInput(login: String, password: String, passwordConfirm: String): String? {
        return when {
            isEmailMode && !emailRegex.matches(login) ->
                "Некорректный email"

            !isEmailMode && !phoneRegex.matches(login) ->
                "Некорректный номер телефона"

            password.length < 8 ->
                "Пароль должен содержать как минимум 8 символов"

            password != passwordConfirm ->
                "Пароли не совпадают"

            else -> null
        }
    }

    private fun setMode(emailMode: Boolean) {
        // Перерисовываем вкладки и поле ввода под режим
        if (isEmailMode != emailMode) {
            isEmailMode = emailMode
            editTextLogin.setText("")
        }
        if (isEmailMode) {
            tabEmail.setTextColor(colorActive)
            tabPhone.setTextColor(colorInactive)
            editTextLogin.hint = "Введите email"
            editTextLogin.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        } else {
            tabPhone.setTextColor(colorActive)
            tabEmail.setTextColor(colorInactive)
            editTextLogin.hint = "Введите номер телефона"
            editTextLogin.inputType = InputType.TYPE_CLASS_PHONE
        }
    }
}