package com.example.miniproject.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.miniproject.R
import com.example.miniproject.data.local.UserSession
import com.example.miniproject.databinding.FragmentLoginBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var userSession: UserSession

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)
        auth = FirebaseAuth.getInstance()
        userSession = UserSession(requireContext())

        // Check if already logged in via Firebase
        if (auth.currentUser != null) {
            navigateToHome()
        }

        binding.loginButton.setOnClickListener {
            handleLogin()
        }

        binding.signupText.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
        }

        binding.guestLogin.setOnClickListener {
            lifecycleScope.launch {
                userSession.saveUsername("Guest Engineer")
                userSession.setLoggedIn(true)
                navigateToHome()
            }
        }
    }

    private fun handleLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.loginButton.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()) { task ->
                binding.progressBar.visibility = View.GONE
                binding.loginButton.isEnabled = true
                
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    lifecycleScope.launch {
                        userSession.saveUsername(user?.displayName ?: "Engineer")
                        userSession.setLoggedIn(true)
                        navigateToHome()
                    }
                } else {
                    Toast.makeText(context, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun navigateToHome() {
        findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
