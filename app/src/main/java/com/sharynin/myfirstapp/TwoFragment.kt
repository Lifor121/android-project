package com.sharynin.myfirstapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

typealias ProfileFragment = TwoFragment
typealias FragmentTwo = TwoFragment

class TwoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_two, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUserEmail = view.findViewById<TextView>(R.id.tvProfileEmail)
        val tvAvatarLetter = view.findViewById<TextView>(R.id.tvAvatarLetter)
        val buttonLogout = view.findViewById<Button>(R.id.buttonLogout)

        val email = FirebaseAuth.getInstance().currentUser?.email
        tvUserEmail.text = email ?: "Пользователь не найден"
        tvAvatarLetter.text = email?.firstOrNull()?.uppercase() ?: "?"

        buttonLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            AuthRepository.onLogout(requireContext())

            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(navController.graph.id, true)
                .build()
            navController.navigate(R.id.loginFragment, null, navOptions)
        }
    }
}
