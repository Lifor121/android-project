package com.sharynin.myfirstapp

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

typealias RegistrationFragment = RegisterFragment

class RegisterFragment : Fragment() {

    private lateinit var tabPhone: TextView
    private lateinit var tabEmail: TextView
    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var editTextPasswordConfirm: EditText
    private lateinit var buttonRegister: Button

    // Цвета вкладок
    private val colorActive = Color.parseColor("#6200EE")
    private val colorInactive = Color.parseColor("#9E9E9E")

    // Текущий режим
    private var isEmailMode = true

    private val emailRegex = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
    private val phoneRegex = Regex("""^\+[1-9]\d{7,14}$""")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupListeners()
        setMode(true)
    }

    private fun initViews(view: View) {
        tabPhone = view.findViewById(R.id.textViewTabPhone)
        tabEmail = view.findViewById(R.id.textViewTabEmail)
        editTextLogin = view.findViewById(R.id.editTextRegLogin)
        editTextPassword = view.findViewById(R.id.editTextRegPassword)
        editTextPasswordConfirm = view.findViewById(R.id.editTextRegPasswordConfirm)
        buttonRegister = view.findViewById(R.id.buttonRegister)
    }

    private fun setupListeners() {
        tabPhone.setOnClickListener { setMode(false) }
        tabEmail.setOnClickListener { setMode(true) }
        buttonRegister.setOnClickListener { onRegisterClicked() }
    }

    private fun onRegisterClicked() {
        val login = editTextLogin.text.toString().trim()
        val password = editTextPassword.text.toString()
        val passwordConfirm = editTextPasswordConfirm.text.toString()

        val errorMessage = validateInput(login, password, passwordConfirm)

        if (errorMessage != null) {
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
        } else {
            AuthRepository.saveUser(requireContext(), login, password)
            AuthRepository.setAutoLogin(requireContext(), false)

            val dataPrefs = requireActivity().getSharedPreferences("data", Context.MODE_PRIVATE)
            dataPrefs.edit()
                .putString("type", if (isEmailMode) "email" else "phone")
                .putString("login", login)
                .putString("password", password)
                .putBoolean("autoLogin", false)
                .apply()

            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.registerFragment, true)
                .build()

            findNavController().navigate(R.id.oneFragment, null, navOptions)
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
