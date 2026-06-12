package com.example.quizapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.quizapp.databinding.ItemScoreBinding

class LeaderboardAdapter(private val scores: List<ScoreRecord>) :
    RecyclerView.Adapter<LeaderboardAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemScoreBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScoreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = scores[position]
        holder.binding.tvRank.text = (position + 1).toString()
        holder.binding.tvName.text = record.name
        holder.binding.tvScore.text = record.score.toString()
    }

    override fun getItemCount(): Int = scores.size
}
