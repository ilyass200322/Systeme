package com.example.quizapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.quizapp.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userName = intent.getStringExtra(Constants.USER_NAME) ?: "Guest"
        binding.tvName.text = userName

        val totalQuestions = intent.getIntExtra(Constants.TOTAL_QUESTIONS, 0)
        val correctAnswers = intent.getIntExtra(Constants.CORRECT_ANSWERS, 0)

        binding.tvScore.text = getString(R.string.score_text, correctAnswers, totalQuestions)

        // Save high score
        Constants.saveScore(this, userName, correctAnswers)

        binding.btnFinish.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnLeaderboard.setOnClickListener {
            startActivity(Intent(this, LeaderboardActivity::class.java))
            finish()
        }

        binding.btnReview.setOnClickListener {
            val intentReview = Intent(this, ReviewActivity::class.java)
            intentReview.putExtra("MISSED_CODES", intent.getStringExtra("MISSED_CODES"))
            startActivity(intentReview)
        }

        binding.btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_TEXT, "I just scored $correctAnswers/$totalQuestions on Flag Quiz! Can you beat me?")
            startActivity(Intent.createChooser(shareIntent, "Share your score"))
        }
    }
}
