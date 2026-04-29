package com.example.miniproject.ui.splash

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.miniproject.R
import com.google.firebase.auth.FirebaseAuth

class SplashFragment : Fragment(R.layout.fragment_splash) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser != null) {
                    // Navigate directly to Home if user is already logged in
                    findNavController().navigate(R.id.action_splashFragment_to_homeFragment)
                } else {
                    // Otherwise, go to Login
                    findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
                }
            }
        }, 2000)
    }
}
