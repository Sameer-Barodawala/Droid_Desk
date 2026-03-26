package com.example.drioddesk.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.drioddesk.R
import com.example.drioddesk.data.local.preferences.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginFragment : Fragment() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etEmail = view.findViewById<EditText>(R.id.et_email)
        val etPassword = view.findViewById<EditText>(R.id.et_password)
        val btnLogin = view.findViewById<MaterialButton>(R.id.btn_login)
        val tvSignup = view.findViewById<TextView>(R.id.tv_signup)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)

        // Check if user is already logged in
        if (auth.currentUser != null) {
            checkUserRoleAndNavigate()
            return
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE
            btnLogin.isEnabled = false

            auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        checkUserRoleAndNavigate()
                    } else {
                        progressBar.visibility = View.GONE
                        btnLogin.isEnabled = true
                        Toast.makeText(context, "Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        tvSignup.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_welcome)
        }
    }

    private fun checkUserRoleAndNavigate() {
        val uid = auth.currentUser?.uid ?: return
        val prefs = PreferencesManager(requireContext())
        prefs.setUserId(uid)

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: "user"
                if (role == "developer") {
                    if (isAdded) {
                        (requireActivity() as OnboardingActivity).navigateToMain()
                    }
                } else {
                    if (isAdded) {
                        (requireActivity() as OnboardingActivity).navigateToMain()
                    }
                }
            }
            .addOnFailureListener {
                // Default fallback
                if (isAdded) {
                    (requireActivity() as OnboardingActivity).navigateToMain()
                }
            }
    }
}
