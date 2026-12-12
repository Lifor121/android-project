package com.sharynin.myfirstapp

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

typealias RegistrationFragment = RegisterFragment

class RegisterFragment : Fragment() {

    private lateinit var tabPhone: TextView
    private lateinit var tabEmail: TextView
    private lateinit var tilRegLogin: TextInputLayout
    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var editTextPasswordConfirm: EditText
    private lateinit var buttonRegister: Button
    private lateinit var textGoToLogin: TextView

    private var isEmailMode = true

    private val emailRegex = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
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
        tilRegLogin = view.findViewById(R.id.tilRegLogin)
        editTextLogin = view.findViewById(R.id.editTextRegLogin)
        editTextPassword = view.findViewById(R.id.editTextRegPassword)
        editTextPasswordConfirm = view.findViewById(R.id.editTextRegPasswordConfirm)
        buttonRegister = view.findViewById(R.id.buttonRegister)
        textGoToLogin = view.findViewById(R.id.textGoToLogin)
    }

    private fun setupListeners() {
        tabPhone.setOnClickListener { setMode(false) }
        tabEmail.setOnClickListener { setMode(true) }
        buttonRegister.setOnClickListener { onRegisterClicked() }
        textGoToLogin.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }
    }

    private fun onRegisterClicked() {
        if (!isEmailMode) {
            Toast.makeText(
                requireContext(),
                "Регистрация по номеру пока недоступна",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val email = editTextLogin.text.toString().trim()
        val password = editTextPassword.text.toString()
        val passwordConfirm = editTextPasswordConfirm.text.toString()

        val errorMessage = validateInput(email, password, passwordConfirm)
        if (errorMessage != null) {
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
            return
        }

        buttonRegister.isEnabled = false
        val auth = FirebaseAuth.getInstance()
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!isAdded) return@addOnCompleteListener
                buttonRegister.isEnabled = true
                if (task.isSuccessful) {
                    AuthRepository.markRegistered(requireContext())
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.registerFragment, true)
                        .build()
                    findNavController().navigate(R.id.oneFragment, null, navOptions)
                }
            }
            .addOnFailureListener { exception ->
                if (!isAdded) return@addOnFailureListener
                buttonRegister.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    exception.localizedMessage ?: "Ошибка регистрации",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun validateInput(email: String, password: String, passwordConfirm: String): String? {
        return when {
            !emailRegex.matches(email) ->
                "Некорректный email"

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
        val activeText = ContextCompat.getColor(requireContext(), R.color.kp_on_primary)
        val inactiveText = ContextCompat.getColor(requireContext(), R.color.kp_text_secondary)

        if (isEmailMode) {
            tabEmail.setBackgroundResource(R.drawable.bg_tab_active)
            tabEmail.setTextColor(activeText)
            tabPhone.background = null
            tabPhone.setTextColor(inactiveText)
            tilRegLogin.hint = getString(R.string.hint_email)
            editTextLogin.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        } else {
            tabPhone.setBackgroundResource(R.drawable.bg_tab_active)
            tabPhone.setTextColor(activeText)
            tabEmail.background = null
            tabEmail.setTextColor(inactiveText)
            tilRegLogin.hint = getString(R.string.hint_phone)
            editTextLogin.inputType = InputType.TYPE_CLASS_PHONE
        }
    }
}
