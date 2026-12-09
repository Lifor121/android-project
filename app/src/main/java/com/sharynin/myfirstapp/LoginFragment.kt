package com.sharynin.myfirstapp

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

class LoginFragment : Fragment() {

    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var checkBoxAutoLogin: CheckBox
    private lateinit var buttonLogin: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        buttonLogin.setOnClickListener { onLoginClicked() }
    }

    private fun initViews(view: View) {
        editTextLogin = view.findViewById(R.id.editTextLogin)
        editTextPassword = view.findViewById(R.id.editTextPassword)
        checkBoxAutoLogin = view.findViewById(R.id.checkBoxAutoLogin)
        buttonLogin = view.findViewById(R.id.buttonLogin)
    }

    private fun onLoginClicked() {
        val enteredLogin = editTextLogin.text.toString().trim()
        val enteredPassword = editTextPassword.text.toString()

        val savedLogin = AuthRepository.getLogin(requireContext())
        val savedPassword = AuthRepository.getPassword(requireContext())

        val dataPrefs = requireActivity().getSharedPreferences("data", Context.MODE_PRIVATE)
        val dataLogin = dataPrefs.getString("login", "") ?: ""
        val dataPassword = dataPrefs.getString("password", "") ?: ""

        val isMatchesAuth = enteredLogin.isNotEmpty() && enteredLogin == savedLogin && enteredPassword == savedPassword
        val isMatchesData = enteredLogin.isNotEmpty() && enteredLogin == dataLogin && enteredPassword == dataPassword

        if (isMatchesAuth || isMatchesData) {
            val autoLoginChecked = checkBoxAutoLogin.isChecked
            AuthRepository.setAutoLogin(requireContext(), autoLoginChecked)
            dataPrefs.edit().putBoolean("autoLogin", autoLoginChecked).apply()

            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .build()

            findNavController().navigate(R.id.oneFragment, null, navOptions)
        } else {
            Toast.makeText(requireContext(), "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
        }
    }
}
