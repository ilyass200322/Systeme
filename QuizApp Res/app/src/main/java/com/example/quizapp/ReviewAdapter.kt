package com.example.quizapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.quizapp.databinding.ItemReviewBinding

class ReviewAdapter(private val missedCountries: List<Country>) :
    RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val country = missedCountries[position]
        holder.binding.tvCountryName.text = country.name
        holder.binding.tvFunFact.text = country.funFact
        
        val flagUrl = "https://flagsapi.com/${country.code}/flat/64.png"
        Glide.with(holder.itemView.context)
            .load(flagUrl)
            .into(holder.binding.ivFlag)
    }

    override fun getItemCount(): Int = missedCountries.size
}
