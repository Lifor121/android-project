package com.sharynin.myfirstapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext()
        AuthRepository.clearLegacyCredentials(context)

        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        val isRegistered = AuthRepository.isUserRegistered(context)
        val isAutoLogin = AuthRepository.isAutoLoginEnabled(context)

        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.splashFragment, true)
            .build()

        val navController = findNavController()

        when {
            isAutoLogin && currentUser != null -> {
                AuthRepository.setAuthorized(context, true)
                navController.navigate(R.id.oneFragment, null, navOptions)
            }
            isRegistered -> {
                auth.signOut()
                AuthRepository.setAuthorized(context, false)
                navController.navigate(R.id.loginFragment, null, navOptions)
            }
            else -> {
                if (currentUser != null) {
                    auth.signOut()
                }
                navController.navigate(R.id.registerFragment, null, navOptions)
            }
        }
    }
}
