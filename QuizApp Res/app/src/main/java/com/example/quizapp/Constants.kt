package com.example.quizapp

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class Country(val name: String, val code: String, val capital: String, val funFact: String)
data class ScoreRecord(val name: String, val score: Int, val date: Long = System.currentTimeMillis())

object Constants {

    const val USER_NAME: String = "user_name"
    const val TOTAL_QUESTIONS: String = "total_questions"
    const val CORRECT_ANSWERS: String = "correct_answers"
    const val CATEGORY: String = "category"
    const val IS_HARD_MODE: String = "is_hard_mode"
    
    const val PREFS_NAME = "QuizAppPrefs"
    const val HIGH_SCORES = "high_scores"

    val countries = listOf(
        Country("Argentina", "AR", "Buenos Aires", "Argentina is home to both the highest and lowest points in the Southern Hemisphere."),
        Country("Australia", "AU", "Canberra", "Australia is the only country that is also a whole continent."),
        Country("Armenia", "AM", "Yerevan", "Armenia was the first country in the world to adopt Christianity as its state religion."),
        Country("Austria", "AT", "Vienna", "Austria is famous for its music, being the birthplace of Mozart and Strauss."),
        Country("Belgium", "BE", "Brussels", "Belgium produces over 220,000 tons of chocolate per year."),
        Country("Brazil", "BR", "Brasília", "Brazil is the only country in South America that speaks Portuguese."),
        Country("Canada", "CA", "Ottawa", "Canada has more lakes than the rest of the world's lakes combined."),
        Country("China", "CN", "Beijing", "The Great Wall of China is the longest man-made structure in the world."),
        Country("Denmark", "DK", "Copenhagen", "Denmark is often ranked as one of the happiest countries in the world."),
        Country("Egypt", "EG", "Cairo", "Egypt is home to the only remaining Ancient Wonder of the World, the Great Pyramid of Giza."),
        Country("France", "FR", "Paris", "France is the most visited country in the world."),
        Country("Germany", "DE", "Berlin", "Germany has the largest economy in Europe."),
        Country("Greece", "GR", "Athens", "Greece is considered the cradle of Western civilization."),
        Country("India", "IN", "New Delhi", "India is the birthplace of chess and yoga."),
        Country("Italy", "IT", "Rome", "Italy has more UNESCO World Heritage Sites than any other country."),
        Country("Japan", "JP", "Tokyo", "Japan consists of over 6,800 islands."),
        Country("Mexico", "MX", "Mexico City", "Mexico introduced chocolate, corn, and chilies to the rest of the world."),
        Country("Netherlands", "NL", "Amsterdam", "The Netherlands was the first country to legalize same-sex marriage."),
        Country("Norway", "NO", "Oslo", "Norway is the birthplace of modern skiing."),
        Country("Portugal", "PT", "Lisbon", "Portugal is the oldest nation-state in Europe."),
        Country("Russia", "RU", "Moscow", "Russia is the largest country in the world by land area."),
        Country("South Africa", "ZA", "Pretoria", "South Africa has three different capital cities."),
        Country("South Korea", "KR", "Seoul", "South Korea has the world's fastest average internet speed."),
        Country("Spain", "ES", "Madrid", "Spain produces nearly half of the world's olive oil."),
        Country("Sweden", "SE", "Stockholm", "Sweden is the first country in the world to ban hitting children."),
        Country("Switzerland", "CH", "Bern", "Switzerland has four national languages: German, French, Italian, and Romansh."),
        Country("Turkey", "TR", "Ankara", "Turkey is located on two continents: Europe and Asia."),
        Country("United Kingdom", "GB", "London", "The British Museum in London houses over 8 million works."),
        Country("United States", "US", "Washington, D.C.", "The US has the largest economy and the most diverse landscape."),
        Country("Ukraine", "UA", "Kyiv", "Ukraine is the largest country entirely within Europe."),
        Country("Morocco", "MA", "Rabat", "Morocco is just 8 miles away from Europe across the Strait of Gibraltar."),
        Country("Finland", "FI", "Helsinki", "Finland has more saunas than cars."),
        Country("Ireland", "IE", "Dublin", "Ireland is the only country in the world with a musical instrument as its national symbol."),
        Country("New Zealand", "NZ", "Wellington", "New Zealand was the first country to give women the right to vote."),
        Country("Poland", "PL", "Warsaw", "Poland has the world's largest brick castle, Malbork Castle."),
        Country("Chile", "CL", "Santiago", "Chile is the longest country in the world from north to south."),
        Country("Colombia", "CO", "Bogotá", "Colombia is the world's leading producer of emeralds."),
        Country("Peru", "PE", "Lima", "Peru is home to Machu Picchu, an Incan citadel high in the Andes Mountains."),
        Country("Nigeria", "NG", "Abuja", "Nigeria is the most populous country in Africa."),
        Country("Kenya", "KE", "Nairobi", "Kenya is world-famous for its scenic safaris and wildlife."),
        Country("Thailand", "TH", "Bangkok", "Thailand is the only Southeast Asian country never colonized by a European power."),
        Country("Vietnam", "VN", "Hanoi", "Vietnam is the world's second-largest exporter of coffee."),
        Country("Singapore", "SG", "Singapore", "Singapore is a city, an island, and a country all at once."),
        Country("Malaysia", "MY", "Kuala Lumpur", "Malaysia has one of the world's tallest twin towers, the Petronas Towers.")
    )

    fun getQuestions(category: String, count: Int = 10): ArrayList<Question> {
        val questionsList = ArrayList<Question>()
        val shuffledCountries = countries.shuffled()
        
        for (i in 0 until minOf(count, shuffledCountries.size)) {
            val correctCountry = shuffledCountries[i]
            val options = mutableListOf(correctCountry)
            
            val otherCountries = countries.filter { it.code != correctCountry.code }.shuffled()
            options.addAll(otherCountries.take(3))
            
            val shuffledOptions = options.shuffled()
            
            val questionText = if (category == "Capitals") {
                "What is the capital of ${correctCountry.name}?"
            } else {
                "Identify the country this flag belongs to."
            }

            val optStrings = if (category == "Capitals") {
                shuffledOptions.map { it.capital }
            } else {
                shuffledOptions.map { it.name }
            }

            questionsList.add(
                Question(
                    i + 1,
                    questionText,
                    correctCountry.code,
                    optStrings[0],
                    optStrings[1],
                    optStrings[2],
                    optStrings[3],
                    shuffledOptions.indexOf(correctCountry) + 1,
                    correctCountry.funFact
                )
            )
        }
        return questionsList
    }

    fun saveScore(context: Context, name: String, score: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val scores = getHighScores(context).toMutableList()
        scores.add(ScoreRecord(name, score))
        val sortedScores = scores.sortedByDescending { it.score }.take(10)
        
        val json = Gson().toJson(sortedScores)
        prefs.edit().putString(HIGH_SCORES, json).apply()
    }

    fun getHighScores(context: Context): List<ScoreRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(HIGH_SCORES, null) ?: return emptyList()
        val type = object : TypeToken<List<ScoreRecord>>() {}.type
        return Gson().fromJson(json, type)
    }
}
