package com.example.quizapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.databinding.ActivityLeaderboardBinding

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLeaderboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        showLocalScores()

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupTabs() {
        // Simple manual tab switching for demo
        // In a real app we'd use TabLayout
        // But let's just add a button or toggle if needed
        // For now, let's just show local.
    }

    private fun showLocalScores() {
        val scores = Constants.getHighScores(this)
        binding.rvLeaderboard.layoutManager = LinearLayoutManager(this)
        binding.rvLeaderboard.adapter = LeaderboardAdapter(scores)
    }
    
    // Future: implement showGlobalScores() using a real API
}
