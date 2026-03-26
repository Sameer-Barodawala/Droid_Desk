package com.example.drioddesk.ui.onboarding

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.io.File
import java.io.FileOutputStream

class PetSelectionViewModel(application: Application) : AndroidViewModel(application) {

    private val _selectedPetType = MutableLiveData<String>() // "drawing" or "model"
    val selectedPetType: LiveData<String> = _selectedPetType

    private val _selectedModelId = MutableLiveData<Int>()
    val selectedModelId: LiveData<Int> = _selectedModelId

    private val _selectedModelName = MutableLiveData<String>()
    val selectedModelName: LiveData<String> = _selectedModelName

    private val _selectedModelEmoji = MutableLiveData<String>()
    val selectedModelEmoji: LiveData<String> = _selectedModelEmoji

    private val _customDrawingPath = MutableLiveData<String?>()
    val customDrawingPath: LiveData<String?> = _customDrawingPath

    fun selectPetModel(modelId: Int, modelName: String, emoji: String) {
        _selectedPetType.value = "model"
        _selectedModelId.value = modelId
        _selectedModelName.value = modelName
        _selectedModelEmoji.value = emoji
        _customDrawingPath.value = null
    }

    fun saveCustomDrawing(bitmap: Bitmap) {
        try {
            val app = getApplication<Application>()
            val uploadDir = File(app.filesDir, "uploads")
            if (!uploadDir.exists()) uploadDir.mkdirs()
            val timestamp = System.currentTimeMillis()
            val file = File(uploadDir, "custom_pet_$timestamp.png")

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            _selectedPetType.value = "drawing"
            _customDrawingPath.value = file.absolutePath
            _selectedModelId.value = -1
            _selectedModelName.value = "Custom Drawing"

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getPetSelectionData(): Map<String, Any?> {
        return mapOf(
            "type" to _selectedPetType.value,
            "modelId" to _selectedModelId.value,
            "modelName" to _selectedModelName.value,
            "modelEmoji" to _selectedModelEmoji.value,
            "drawingPath" to _customDrawingPath.value
        )
    }
}