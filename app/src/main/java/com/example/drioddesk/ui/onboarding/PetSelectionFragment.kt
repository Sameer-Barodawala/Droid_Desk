package com.example.drioddesk.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.MainActivity
import com.example.drioddesk.R
import com.example.drioddesk.ui.onboarding.views.DrawingCanvasView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PetSelectionFragment : Fragment() {

    private lateinit var viewModel: PetSelectionViewModel

    // ✅ Added Firebase instances
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Views
    private lateinit var modelsRecyclerView: RecyclerView
    private lateinit var previewImage: ImageView
    private lateinit var previewEmoji: android.widget.TextView
    private lateinit var nextButton: Button
    private lateinit var backButton: Button

    private var selectedPetType: String = "model" // Only "model"
    private var selectedModelId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pet_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[PetSelectionViewModel::class.java]

        initializeViews(view)
        setupButtons()
        setupModelsRecyclerView()
    }

    private fun initializeViews(view: View) {
        modelsRecyclerView = view.findViewById(R.id.models_recycler_view)
        previewImage = view.findViewById(R.id.preview_image)
        previewEmoji = view.findViewById(R.id.preview_emoji)
        nextButton = view.findViewById(R.id.btn_next)
        backButton = view.findViewById(R.id.btn_back)
    }

        // Canvas removed

    private fun setupButtons() {
        backButton.setOnClickListener {
            findNavController().popBackStack()
        }

        // ✅ Changed to complete onboarding instead of navigating to summary
        nextButton.setOnClickListener {
            proceedToSummary()
        }
    }

    private fun setupModelsRecyclerView() {
        val models = listOf(
            PetModel(1, "Robot Dog", "🐶"),
            PetModel(2, "Cute Cat", "🐱"),
            PetModel(3, "Flying Bird", "🐦"),
            PetModel(4, "Dragon", "🐉"),
            PetModel(5, "Unicorn", "🦄"),
            PetModel(6, "Bear", "🐻")
        )

        val adapter = PetModelAdapter(models) { model ->
            onModelSelected(model)
        }

        modelsRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        modelsRecyclerView.adapter = adapter
    }



    private fun onModelSelected(model: PetModel) {
        selectedPetType = "model"
        selectedModelId = model.id
        previewImage.visibility = View.GONE
        previewEmoji.text = model.emoji
        previewEmoji.visibility = View.VISIBLE

        viewModel.selectPetModel(model.id, model.name, model.emoji)
        nextButton.isEnabled = true
    }



    private fun proceedToSummary() {
        // Validate selection

        if (selectedPetType == "model" && selectedModelId == -1) {
            Toast.makeText(
                requireContext(),
                "Please select a 3D model",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Navigate to summary screen
        findNavController().navigate(R.id.action_petSelection_to_summary)
    }

    // Data class for pet models
    data class PetModel(
        val id: Int,
        val name: String,
        val emoji: String
    )

    // Adapter for pet models
    inner class PetModelAdapter(
        private val models: List<PetModel>,
        private val onModelClick: (PetModel) -> Unit
    ) : RecyclerView.Adapter<PetModelAdapter.ViewHolder>() {

        private var selectedPosition = -1

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val emoji: android.widget.TextView = view.findViewById(R.id.model_emoji)
            val name: android.widget.TextView = view.findViewById(R.id.model_name)
            val card: com.google.android.material.card.MaterialCardView = view.findViewById(R.id.model_card)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_pet_model, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val model = models[position]
            holder.emoji.text = model.emoji
            holder.name.text = model.name

            holder.card.isChecked = position == selectedPosition

            holder.card.setOnClickListener {
                // ✅ FIX: Use holder.adapterPosition instead of position
                val currentPosition = holder.adapterPosition
                if (currentPosition == RecyclerView.NO_POSITION) return@setOnClickListener

                val previousPosition = selectedPosition
                selectedPosition = currentPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onModelClick(models[currentPosition])  // ✅ Use currentPosition
            }
        }

        override fun getItemCount() = models.size
    }
}