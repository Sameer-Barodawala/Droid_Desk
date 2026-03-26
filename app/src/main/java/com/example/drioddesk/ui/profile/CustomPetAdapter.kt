package com.example.drioddesk.ui.profile

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.drioddesk.R

class CustomPetAdapter(
    private var imagePaths: List<String>,
    private val onPetSelected: (String) -> Unit
) : RecyclerView.Adapter<CustomPetAdapter.PetViewHolder>() {

    class PetViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPet: ImageView = view.findViewById(R.id.iv_achievement_icon) // Reusing the same icon id for simplicity or item custom layout
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false) // Reusing the visual layout
        return PetViewHolder(view)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        val path = imagePaths[position]
        
        val bitmap = BitmapFactory.decodeFile(path)
        holder.ivPet.setImageBitmap(bitmap)
        
        holder.itemView.setOnClickListener {
            onPetSelected(path)
        }
    }

    override fun getItemCount() = imagePaths.size

    fun updateData(newPaths: List<String>) {
        imagePaths = newPaths
        notifyDataSetChanged()
    }
}
