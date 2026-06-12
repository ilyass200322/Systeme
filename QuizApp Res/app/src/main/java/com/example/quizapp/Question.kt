package com.example.quizapp

data class Question(
    val id: Int,
    val question: String,
    val countryCode: String,
    val optionOne: String,
    val optionTwo: String,
    val optionThree: String,
    val optionFour: String,
    val correctAnswer: Int,
    val funFact: String = "No fun fact available for this country."
)
