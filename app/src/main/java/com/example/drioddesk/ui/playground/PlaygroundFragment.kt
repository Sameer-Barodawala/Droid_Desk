package com.example.drioddesk.ui.playground

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import androidx.fragment.app.Fragment
import com.example.drioddesk.R
import com.example.drioddesk.service.ButtonRemapperService
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial

class PlaygroundFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_playground, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnEnableService = view.findViewById<MaterialButton>(R.id.btn_enable_service)
        val switchBackGoogle = view.findViewById<SwitchMaterial>(R.id.switch_back_google)
        val switchRecentsScreenshot = view.findViewById<SwitchMaterial>(R.id.switch_recents_screenshot)
        val switchVolumeFlashlight = view.findViewById<SwitchMaterial>(R.id.switch_volume_flashlight)

        btnEnableService.setOnClickListener {
            // Open Accessibility Settings
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val isServiceEnabled = isAccessibilityServiceEnabled(requireContext(), ButtonRemapperService::class.java)
        val btnEnableService = view?.findViewById<MaterialButton>(R.id.btn_enable_service)
        
        if (isServiceEnabled) {
            btnEnableService?.text = "Service is ENABLED. You're ready!"
            btnEnableService?.isEnabled = false
            btnEnableService?.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
        } else {
            btnEnableService?.text = "1. TAP HERE to Enable Custom Button Service"
            btnEnableService?.isEnabled = true
        }
    }

    private fun isAccessibilityServiceEnabled(context: Context, service: Class<*>): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        if (enabledServices.isNullOrEmpty()) return false
        
        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            val componentName = colonSplitter.next()
            if (componentName.equals(ComponentName(context, service).flattenToString(), ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}
