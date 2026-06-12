package com.example.quizapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.databinding.ActivityReviewBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ReviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val json = intent.getStringExtra("MISSED_CODES")
        val type = object : TypeToken<List<String>>() {}.type
        val missedCodes: List<String> = Gson().fromJson(json, type) ?: emptyList()

        val missedCountries = Constants.countries.filter { it.code in missedCodes }
        
        binding.rvReview.layoutManager = LinearLayoutManager(this)
        binding.rvReview.adapter = ReviewAdapter(missedCountries)

        binding.btnDone.setOnClickListener {
            finish()
        }
    }
}
