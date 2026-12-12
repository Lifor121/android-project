package com.sharynin.myfirstapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment() {

    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var checkBoxAutoLogin: CheckBox
    private lateinit var buttonLogin: Button
    private lateinit var textGoToRegister: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        buttonLogin.setOnClickListener { onLoginClicked() }
        textGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }

    private fun initViews(view: View) {
        editTextLogin = view.findViewById(R.id.editTextLogin)
        editTextPassword = view.findViewById(R.id.editTextPassword)
        checkBoxAutoLogin = view.findViewById(R.id.checkBoxAutoLogin)
        buttonLogin = view.findViewById(R.id.buttonLogin)
        textGoToRegister = view.findViewById(R.id.textGoToRegister)
    }

    private fun onLoginClicked() {
        val email = editTextLogin.text.toString().trim()
        val password = editTextPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Введите email и пароль", Toast.LENGTH_SHORT).show()
            return
        }

        buttonLogin.isEnabled = false
        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!isAdded) return@addOnCompleteListener
                buttonLogin.isEnabled = true
                if (task.isSuccessful) {
                    AuthRepository.markAuthorized(
                        requireContext(),
                        autoLogin = checkBoxAutoLogin.isChecked
                    )
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build()
                    findNavController().navigate(R.id.oneFragment, null, navOptions)
                }
            }
            .addOnFailureListener { exception ->
                if (!isAdded) return@addOnFailureListener
                buttonLogin.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    exception.localizedMessage ?: "Ошибка входа",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
