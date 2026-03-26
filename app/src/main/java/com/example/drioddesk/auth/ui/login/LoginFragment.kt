package com.example.drioddesk.auth.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.drioddesk.R
import com.example.drioddesk.auth.models.AuthState
import com.example.drioddesk.databinding.FragmentLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Login screen fragment
 */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeAuthState()
    }

    private fun setupUI() {
        // Login button
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            viewModel.signIn(email, password)
        }

        // Sign up link
        binding.tvSignup.setOnClickListener {
            val intent = android.content.Intent(requireActivity(), com.example.drioddesk.ui.onboarding.OnboardingActivity::class.java)
            intent.putExtra("start_signup", true)
            startActivity(intent)
            requireActivity().finish()
        }

        // Forgot password is not in layout currently
        // binding.forgotPasswordTextView.setOnClickListener {
        //     showForgotPasswordDialog()
        // }
    }

    private fun observeAuthState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.authState.collect { state ->
                when (state) {
                    is AuthState.Idle -> {
                        setLoading(false)
                    }
                    is AuthState.Loading -> {
                        setLoading(true)
                    }
                    is AuthState.Success -> {
                        setLoading(false)
                        Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        
                        // Check role and route accordingly
                        if (state.role == "developer") {
                            // Navigate to developer dashboard
                            findNavController().navigate(com.example.drioddesk.R.id.developerDashboardFragment)
                        } else {
                            // Navigate to main app
                            findNavController().navigate(com.example.drioddesk.R.id.action_loginFragment_to_homeFragment)
                        }
                    }
                    is AuthState.Error -> {
                        setLoading(false)
                        showError(state.message)
                    }
                    is AuthState.LoggedOut -> {
                        // Do nothing, already on login screen
                    }
                }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.apply {
            btnLogin.isEnabled = !isLoading
            etEmail.isEnabled = !isLoading
            etPassword.isEnabled = !isLoading
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun showError(message: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Login Failed")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                viewModel.resetState()
            }
            .show()
    }

    private fun showForgotPasswordDialog() {
        val editText = android.widget.EditText(requireContext()).apply {
            hint = "Enter your email"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Reset Password")
            .setMessage("Enter your email to receive password reset link")
            .setView(editText)
            .setPositiveButton("Send") { dialog, _ ->
                val email = editText.text.toString().trim()
                if (email.isNotBlank()) {
                    viewModel.resetPassword(email)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}