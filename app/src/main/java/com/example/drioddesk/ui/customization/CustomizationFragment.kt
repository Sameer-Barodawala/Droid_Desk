package com.example.drioddesk.ui.customization

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.drioddesk.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class CustomizationFragment : Fragment() {

    private lateinit var viewModel: CustomizationViewModel

    // Views
    private lateinit var petPreview: ImageView
    private lateinit var petEmoji: TextView
    private lateinit var petNameDisplay: TextView
    private lateinit var petNameInput: TextInputEditText
    private lateinit var colorGreen: ImageView
    private lateinit var colorBlue: ImageView
    private lateinit var colorPurple: ImageView
    private lateinit var colorOrange: ImageView
    private lateinit var colorRed: ImageView
    private lateinit var floatingToggle: SwitchMaterial
    private lateinit var notificationsToggle: SwitchMaterial
    private lateinit var autoScanToggle: SwitchMaterial
    private lateinit var btnSaveSettings: MaterialButton

    private var selectedColor: String = "green"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_customization, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[CustomizationViewModel::class.java]

        // Find views
        initializeViews(view)

        // Setup observers
        setupObservers()

        // Setup click listeners
        setupClickListeners()

        // Load custom pet or emoji
        val preferencesManager = com.example.drioddesk.data.local.preferences.PreferencesManager(requireContext())
        val customPetPath = preferencesManager.getString("pet_drawing_path", null)
        val legacyCustomPetPath = preferencesManager.getString("selected_custom_pet", null)
        
        val validCustomPath = if (!customPetPath.isNullOrEmpty() && java.io.File(customPetPath).exists()) customPetPath
                              else if (!legacyCustomPetPath.isNullOrEmpty() && java.io.File(legacyCustomPetPath).exists()) legacyCustomPetPath
                              else null

        if (validCustomPath != null) {
            val bitmap = android.graphics.BitmapFactory.decodeFile(validCustomPath)
            petPreview.setImageBitmap(bitmap)
            petPreview.visibility = View.VISIBLE
            petEmoji.visibility = View.GONE
        } else {
            petEmoji.text = preferencesManager.getString("pet_model_emoji", "🐶")
            petEmoji.visibility = View.VISIBLE
            petPreview.visibility = View.GONE
        }

        // Load current settings
        viewModel.loadSettings()
    }

    private fun initializeViews(view: View) {
        petPreview = view.findViewById(R.id.pet_preview)
        petEmoji = view.findViewById(R.id.pet_emoji)
        petNameDisplay = view.findViewById(R.id.pet_name_display)
        petNameInput = view.findViewById(R.id.pet_name_input)
        colorGreen = view.findViewById(R.id.color_green)
        colorBlue = view.findViewById(R.id.color_blue)
        colorPurple = view.findViewById(R.id.color_purple)
        colorOrange = view.findViewById(R.id.color_orange)
        colorRed = view.findViewById(R.id.color_red)
        floatingToggle = view.findViewById(R.id.floating_toggle)
        notificationsToggle = view.findViewById(R.id.notifications_toggle)
        autoScanToggle = view.findViewById(R.id.auto_scan_toggle)
        btnSaveSettings = view.findViewById(R.id.btn_save_settings)
    }

    private fun setupObservers() {
        // Observe user data
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                petNameDisplay.text = it.displayName
                petNameInput.hint = "Enter pet name"
            }
        }

        // Observe settings
        viewModel.floatingAssistantEnabled.observe(viewLifecycleOwner) { enabled ->
            floatingToggle.isChecked = enabled
        }

        viewModel.autoScanEnabled.observe(viewLifecycleOwner) { enabled ->
            autoScanToggle.isChecked = enabled
        }

        viewModel.notificationsEnabled.observe(viewLifecycleOwner) { enabled ->
            notificationsToggle.isChecked = enabled
        }

        // Observe save result
        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            result?.let {
                Toast.makeText(
                    requireContext(),
                    if (it) "Settings saved!" else "Failed to save settings",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setupClickListeners() {
        // Color selection
        colorGreen.setOnClickListener { selectColor(colorGreen, "green") }
        colorBlue.setOnClickListener { selectColor(colorBlue, "blue") }
        colorPurple.setOnClickListener { selectColor(colorPurple, "purple") }
        colorOrange.setOnClickListener { selectColor(colorOrange, "orange") }
        colorRed.setOnClickListener { selectColor(colorRed, "red") }

        // Floating assistant toggle
        floatingToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleFloatingAssistant(isChecked)
        }

        // Auto scan toggle
        autoScanToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleAutoScan(isChecked)
        }

        // Notifications toggle
        notificationsToggle.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleNotifications(isChecked)
        }

        // Save button
        btnSaveSettings.setOnClickListener {
            val newName = petNameInput.text.toString().trim()
            if (newName.isNotEmpty()) {
                viewModel.updatePetName(newName)
                viewModel.updatePetColor(selectedColor)
                petNameInput.text?.clear()
            } else {
                // Just save color and settings
                viewModel.updatePetColor(selectedColor)
                Toast.makeText(requireContext(), "Settings saved!", Toast.LENGTH_SHORT).show()
            }
        }

        // Set default color selection
        selectColor(colorGreen, "green")
    }

    private fun selectColor(selectedView: ImageView, color: String) {
        // Deselect all colors
        colorGreen.isSelected = false
        colorBlue.isSelected = false
        colorPurple.isSelected = false
        colorOrange.isSelected = false
        colorRed.isSelected = false

        // Select the clicked color
        selectedView.isSelected = true
        selectedColor = color

        // Update pet preview based on color
        updatePetPreview(color)
    }

    private fun updatePetPreview(color: String) {
        // Update pet image tint based on selected color
        val colorInt = when (color) {
            "green" -> android.graphics.Color.parseColor("#4CAF50")
            "blue" -> android.graphics.Color.parseColor("#2196F3")
            "purple" -> android.graphics.Color.parseColor("#9C27B0")
            "orange" -> android.graphics.Color.parseColor("#FF9800")
            "red" -> android.graphics.Color.parseColor("#F44336")
            else -> android.graphics.Color.parseColor("#4CAF50")
        }
        petPreview.setColorFilter(colorInt)
        // Tint the emoji background if emoji is visible, or just skip it since emojis shouldn't be color filtered
        if (petEmoji.visibility == View.VISIBLE) {
            // Emojis don't accept color filters directly, but we can set a background tint or text shadow
            petEmoji.setShadowLayer(10f, 0f, 0f, colorInt)
        }
    }
}