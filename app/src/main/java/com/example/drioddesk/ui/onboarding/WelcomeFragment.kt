package com.example.drioddesk.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.drioddesk.R
import com.google.android.material.card.MaterialCardView

class WelcomeFragment : Fragment() {

    private lateinit var viewModel: WelcomeViewModel

    // Views
    private lateinit var usernameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var smsPermissionCard: MaterialCardView
    private lateinit var contactsPermissionCard: MaterialCardView
    private lateinit var storagePermissionCard: MaterialCardView
    private lateinit var notificationPermissionCard: MaterialCardView
    private lateinit var smsCheckbox: CheckBox
    private lateinit var contactsCheckbox: CheckBox
    private lateinit var storageCheckbox: CheckBox
    private lateinit var notificationCheckbox: CheckBox
    private lateinit var nextButton: Button

    // Permission launchers
    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        smsCheckbox.isChecked = isGranted
        viewModel.updatePermission("sms", isGranted)
    }

    private val contactsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        contactsCheckbox.isChecked = isGranted
        viewModel.updatePermission("contacts", isGranted)
    }

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        storageCheckbox.isChecked = isGranted
        viewModel.updatePermission("storage", isGranted)
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationCheckbox.isChecked = isGranted
        viewModel.updatePermission("notification", isGranted)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_welcome, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[WelcomeViewModel::class.java]

        initializeViews(view)
        setupPermissionCards()
        setupObservers()
        checkExistingPermissions()

        nextButton.setOnClickListener {
            validateAndProceed()
        }
    }

    private fun initializeViews(view: View) {
        usernameInput = view.findViewById(R.id.username_input)
        emailInput = view.findViewById(R.id.email_input)
        phoneInput = view.findViewById(R.id.phone_input)
        passwordInput = view.findViewById(R.id.password_input)
        smsPermissionCard = view.findViewById(R.id.sms_permission_card)
        contactsPermissionCard = view.findViewById(R.id.contacts_permission_card)
        storagePermissionCard = view.findViewById(R.id.storage_permission_card)
        notificationPermissionCard = view.findViewById(R.id.notification_permission_card)
        smsCheckbox = view.findViewById(R.id.sms_checkbox)
        contactsCheckbox = view.findViewById(R.id.contacts_checkbox)
        storageCheckbox = view.findViewById(R.id.storage_checkbox)
        notificationCheckbox = view.findViewById(R.id.notification_checkbox)
        nextButton = view.findViewById(R.id.btn_next)
    }

    private fun setupPermissionCards() {
        smsPermissionCard.setOnClickListener {
            requestSmsPermission()
        }

        contactsPermissionCard.setOnClickListener {
            requestContactsPermission()
        }

        storagePermissionCard.setOnClickListener {
            requestStoragePermission()
        }

        notificationPermissionCard.setOnClickListener {
            requestNotificationPermission()
        }
    }

    private fun setupObservers() {
        viewModel.userDetails.observe(viewLifecycleOwner) { details ->
            // Pre-fill if coming back from next screen
            details?.let {
                usernameInput.setText(it["username"])
                emailInput.setText(it["email"])
                phoneInput.setText(it["phone"])
            }
        }
    }

    private fun checkExistingPermissions() {
        smsCheckbox.isChecked = checkPermission(Manifest.permission.READ_SMS)
        contactsCheckbox.isChecked = checkPermission(Manifest.permission.READ_CONTACTS)
        val storagePerm = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        storageCheckbox.isChecked = checkPermission(storagePerm)

        notificationCheckbox.isChecked = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            checkPermission(Manifest.permission.POST_NOTIFICATIONS)
        } else true

        viewModel.updatePermission("sms", smsCheckbox.isChecked)
        viewModel.updatePermission("contacts", contactsCheckbox.isChecked)
        viewModel.updatePermission("storage", storageCheckbox.isChecked)
        viewModel.updatePermission("notification", notificationCheckbox.isChecked)
    }

    private fun checkPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestSmsPermission() {
        smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
    }

    private fun requestContactsPermission() {
        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    private fun requestStoragePermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            storagePermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notificationCheckbox.isChecked = true
            viewModel.updatePermission("notification", true)
        }
    }

    private fun validateAndProceed() {
        val username = usernameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val pass = passwordInput.text.toString().trim()

        when {
            username.isEmpty() -> {
                usernameInput.error = "Username is required"
                usernameInput.requestFocus()
            }
            username.length < 3 -> {
                usernameInput.error = "Username must be at least 3 characters"
                usernameInput.requestFocus()
            }
            email.isEmpty() -> {
                emailInput.error = "Email is required"
                emailInput.requestFocus()
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                emailInput.error = "Invalid email format"
                emailInput.requestFocus()
            }
            phone.isEmpty() -> {
                phoneInput.error = "Phone number is required"
                phoneInput.requestFocus()
            }
            phone.length < 10 -> {
                phoneInput.error = "Invalid phone number"
                phoneInput.requestFocus()
            }
            pass.isEmpty() || pass.length < 6 -> {
                passwordInput.error = "Password must be at least 6 characters"
                passwordInput.requestFocus()
            }
            else -> {
                // Save user details and navigate
                viewModel.saveUserDetails(username, email, phone, pass)
                findNavController().navigate(R.id.action_welcome_to_petSelection)
            }
        }
    }
}