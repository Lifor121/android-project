package com.sharynin.myfirstapp

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_splash, container, false)
        val navController = NavHostFragment.findNavController(this)
        val sharedPreferences = requireActivity().getSharedPreferences("data", Context.MODE_PRIVATE)

        val isRegistered = (sharedPreferences.getString("type", "null") != "null") ||
                AuthRepository.isUserRegistered(requireContext())
        val isAutoLogin = sharedPreferences.getBoolean("autoLogin", false) ||
                AuthRepository.isAutoLoginEnabled(requireContext())

        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.splashFragment, true)
            .build()

        if (isRegistered) {
            if (isAutoLogin) {
                navController.navigate(R.id.oneFragment, null, navOptions)
            } else {
                navController.navigate(R.id.loginFragment, null, navOptions)
            }
        } else {
            navController.navigate(R.id.registerFragment, null, navOptions)
        }

        return root
    }
}
