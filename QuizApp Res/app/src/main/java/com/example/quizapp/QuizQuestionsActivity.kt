package com.example.quizapp

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.*
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.palette.graphics.Palette
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.quizapp.databinding.ActivityQuizQuestionsBinding

class QuizQuestionsActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityQuizQuestionsBinding
    
    private var mCurrentPosition: Int = 1
    private var mQuestionsList: ArrayList<Question>? = null
    private var mSelectedOptionPosition: Int = 0
    private var mUserName: String? = null
    private var mCategory: String? = null
    private var mIsHardMode: Boolean = false
    private var mCorrectAnswers: Int = 0
    private var mIsAnswerChecked: Boolean = false
    private var mTimer: CountDownTimer? = null
    
    private var mStreak: Int = 0
    private var mMultiplier: Int = 1
    private var mScore: Int = 0
    
    private var mIs5050Used: Boolean = false
    private var mIsSkipUsed: Boolean = false
    
    private val mMissedCountryCodes = ArrayList<String>() // Store codes of missed questions
    
    private lateinit var mSoundManager: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizQuestionsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        mSoundManager = SoundManager(this)

        mUserName = intent.getStringExtra(Constants.USER_NAME)
        mCategory = intent.getStringExtra(Constants.CATEGORY) ?: "Flags"
        mIsHardMode = intent.getBooleanExtra(Constants.IS_HARD_MODE, false)
        
        mQuestionsList = Constants.getQuestions(mCategory!!)
        binding.progressBar.max = mQuestionsList!!.size

        if (mIsHardMode) {
            binding.tilAnswer.visibility = View.VISIBLE
            binding.tvOptionOne.visibility = View.GONE
            binding.tvOptionTwo.visibility = View.GONE
            binding.tvOptionThree.visibility = View.GONE
            binding.tvOptionFour.visibility = View.GONE
            binding.btn5050.visibility = View.GONE
        }

        if (mCategory == "Capitals") {
            binding.cardQuestion.findViewById<View>(R.id.iv_image).parent.let {
                (it as View).visibility = View.GONE
            }
        }

        setQuestion()

        binding.tvOptionOne.setOnClickListener(this)
        binding.tvOptionTwo.setOnClickListener(this)
        binding.tvOptionThree.setOnClickListener(this)
        binding.tvOptionFour.setOnClickListener(this)
        binding.btnSubmit.setOnClickListener(this)
        binding.btn5050.setOnClickListener(this)
        binding.btnSkip.setOnClickListener(this)
    }

    private fun setQuestion() {
        val question: Question = mQuestionsList!![mCurrentPosition - 1]

        defaultOptionsView()
        mSelectedOptionPosition = 0
        mIsAnswerChecked = false
        binding.etAnswer.setText("")
        binding.etAnswer.isEnabled = true

        if (mCurrentPosition == mQuestionsList!!.size) {
            binding.btnSubmit.text = getString(R.string.finish_button)
        } else {
            binding.btnSubmit.text = getString(R.string.submit_button)
        }

        binding.progressBar.progress = mCurrentPosition
        binding.tvProgress.text = "$mCurrentPosition/${binding.progressBar.max}"
        binding.tvMultiplier.text = "${mMultiplier}x Multiplier"

        binding.tvQuestion.text = question.question
        
        if (mCategory == "Flags") {
            val flagUrl = "https://flagsapi.com/${question.countryCode}/flat/64.png"
            Glide.with(this)
                .asBitmap()
                .load(flagUrl)
                .placeholder(R.drawable.logo)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                        binding.ivImage.setImageBitmap(resource)
                        updateDynamicColors(resource)
                    }
                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        }

        binding.tvOptionOne.text = question.optionOne
        binding.tvOptionTwo.text = question.optionTwo
        binding.tvOptionThree.text = question.optionThree
        binding.tvOptionFour.text = question.optionFour
        
        startTimer()
    }

    private fun updateDynamicColors(bitmap: Bitmap) {
        Palette.from(bitmap).generate { palette ->
            val dominantColor = palette?.getDominantColor(ContextCompat.getColor(this, R.color.purple_500)) ?: return@generate
            binding.headerBg.setBackgroundColor(dominantColor)
            window.statusBarColor = dominantColor
        }
    }

    private fun startTimer() {
        mTimer?.cancel()
        binding.tvTimer.setTextColor(Color.WHITE)
        mTimer = object : CountDownTimer(15000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = (millisUntilFinished / 1000).toInt()
                binding.tvTimer.text = secondsRemaining.toString()
                
                if (secondsRemaining <= 3) {
                    binding.tvTimer.setTextColor(Color.RED)
                    // Visual pulse for urgency
                    binding.tvTimer.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction {
                        binding.tvTimer.animate().scaleX(1f).scaleY(1f).setDuration(100)
                    }
                }
            }
            override fun onFinish() {
                binding.tvTimer.text = "0"
                handleAutoSubmit()
            }
        }.start()
    }

    private fun handleAutoSubmit() {
        if (!mIsAnswerChecked) {
            mStreak = 0
            mMultiplier = 1
            mMissedCountryCodes.add(mQuestionsList!![mCurrentPosition - 1].countryCode)
            
            if (mIsHardMode) {
                binding.etAnswer.isEnabled = false
                Toast.makeText(this, "Time's up! The answer was ${getCorrectAnswerText()}", Toast.LENGTH_LONG).show()
            } else {
                val question = mQuestionsList?.get(mCurrentPosition - 1)
                answerView(question!!.correctAnswer, R.drawable.correct_option_border_bg)
            }
            
            updateSubmitButton()
            mIsAnswerChecked = true
            mSelectedOptionPosition = 0
            mSoundManager.playIncorrect()
            vibrate(200)
        }
    }

    private fun getCorrectAnswerText(): String {
        val q = mQuestionsList!![mCurrentPosition - 1]
        return when (q.correctAnswer) {
            1 -> q.optionOne
            2 -> q.optionTwo
            3 -> q.optionThree
            else -> q.optionFour
        }
    }

    private fun updateSubmitButton() {
        if (mCurrentPosition == mQuestionsList!!.size) {
            binding.btnSubmit.text = getString(R.string.finish_button)
        } else {
            binding.btnSubmit.text = getString(R.string.next_button)
        }
    }

    private fun defaultOptionsView() {
        val options = listOf(binding.tvOptionOne, binding.tvOptionTwo, binding.tvOptionThree, binding.tvOptionFour)
        for (option in options) {
            option.setTextColor(Color.parseColor("#7A8089"))
            option.typeface = Typeface.DEFAULT
            option.background = ContextCompat.getDrawable(this, R.drawable.default_option_border_bg)
            option.visibility = View.VISIBLE
            option.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(0).start()
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.tv_option_one -> if (!mIsAnswerChecked) selectedOptionView(binding.tvOptionOne, 1)
            R.id.tv_option_two -> if (!mIsAnswerChecked) selectedOptionView(binding.tvOptionTwo, 2)
            R.id.tv_option_three -> if (!mIsAnswerChecked) selectedOptionView(binding.tvOptionThree, 3)
            R.id.tv_option_four -> if (!mIsAnswerChecked) selectedOptionView(binding.tvOptionFour, 4)
            R.id.btn5050 -> use5050()
            R.id.btn_skip -> useSkip()
            R.id.btn_submit -> {
                if (mIsAnswerChecked) {
                    mCurrentPosition++
                    if (mCurrentPosition <= mQuestionsList!!.size) {
                        setQuestion()
                    } else {
                        finishQuiz()
                    }
                } else {
                    checkAnswer()
                }
            }
        }
    }

    private fun use5050() {
        if (mIs5050Used) return
        mIs5050Used = true
        binding.btn5050.alpha = 0.5f
        
        val question = mQuestionsList!![mCurrentPosition - 1]
        val options = mutableListOf(1, 2, 3, 4)
        options.remove(question.correctAnswer)
        options.shuffle()
        
        // Hide 2 wrong options
        val toHide = options.take(2)
        toHide.forEach { pos ->
            when (pos) {
                1 -> binding.tvOptionOne.visibility = View.INVISIBLE
                2 -> binding.tvOptionTwo.visibility = View.INVISIBLE
                3 -> binding.tvOptionThree.visibility = View.INVISIBLE
                4 -> binding.tvOptionFour.visibility = View.INVISIBLE
            }
        }
    }

    private fun useSkip() {
        if (mIsSkipUsed) return
        mIsSkipUsed = true
        binding.btnSkip.alpha = 0.5f
        mTimer?.cancel()
        mCurrentPosition++
        if (mCurrentPosition <= mQuestionsList!!.size) {
            setQuestion()
        } else {
            finishQuiz()
        }
    }

    private fun checkAnswer() {
        val question = mQuestionsList?.get(mCurrentPosition - 1)
        var isCorrect = false

        if (mIsHardMode) {
            val userAns = binding.etAnswer.text.toString().trim()
            if (userAns.isEmpty()) {
                Toast.makeText(this, "Please type an answer", Toast.LENGTH_SHORT).show()
                return
            }
            isCorrect = userAns.equals(getCorrectAnswerText(), ignoreCase = true)
            binding.etAnswer.isEnabled = false
        } else {
            if (mSelectedOptionPosition == 0) {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show()
                return
            }
            isCorrect = (mSelectedOptionPosition == question!!.correctAnswer)
        }

        mTimer?.cancel()
        if (isCorrect) {
            mSoundManager.playCorrect()
            mCorrectAnswers++
            mStreak++
            mMultiplier = if (mStreak >= 3) 2 else 1
            mScore += (10 * mMultiplier)
            if (!mIsHardMode) answerView(mSelectedOptionPosition, R.drawable.correct_option_border_bg)
            pulseView(if (mIsHardMode) binding.cardQuestion else getOptionView(mSelectedOptionPosition))
            if (mStreak >= 3) showConfetti()
        } else {
            mSoundManager.playIncorrect()
            mStreak = 0
            mMultiplier = 1
            mMissedCountryCodes.add(question!!.countryCode)
            if (!mIsHardMode) {
                answerView(mSelectedOptionPosition, R.drawable.wrong_option_border_bg)
                answerView(question.correctAnswer, R.drawable.correct_option_border_bg)
                shakeView(getOptionView(mSelectedOptionPosition))
            } else {
                shakeView(binding.cardQuestion)
                Toast.makeText(this, "Incorrect! The answer was ${getCorrectAnswerText()}", Toast.LENGTH_LONG).show()
            }
            vibrate(300)
        }

        updateSubmitButton()
        mIsAnswerChecked = true
        mSelectedOptionPosition = 0
    }

    private fun getOptionView(pos: Int): View? {
        return when (pos) {
            1 -> binding.tvOptionOne
            2 -> binding.tvOptionTwo
            3 -> binding.tvOptionThree
            4 -> binding.tvOptionFour
            else -> null
        }
    }

    private fun finishQuiz() {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra(Constants.USER_NAME, mUserName)
        intent.putExtra(Constants.CORRECT_ANSWERS, mCorrectAnswers)
        intent.putExtra(Constants.TOTAL_QUESTIONS, mQuestionsList!!.size)
        // Pass missed questions for Review Mode
        val gson = com.google.gson.Gson()
        intent.putExtra("MISSED_CODES", gson.toJson(mMissedCountryCodes))
        startActivity(intent)
        finish()
    }

    private fun vibrate(duration: Long) {
        val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            v.vibrate(duration)
        }
    }

    private fun shakeView(view: View?) {
        val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
        view?.startAnimation(shake)
    }

    private fun pulseView(view: View?) {
        view?.animate()?.scaleX(1.1f)?.scaleY(1.1f)?.setDuration(150)?.withEndAction {
            view.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(150)
        }?.start()
    }

    private fun answerView(answer: Int, drawableView: Int) {
        val view = getOptionView(answer) as? TextView
        view?.let {
            it.background = ContextCompat.getDrawable(this, drawableView)
            it.setTextColor(Color.WHITE)
        }
    }

    private fun selectedOptionView(tv: TextView, selectedOptionNum: Int) {
        defaultOptionsView()
        mSelectedOptionPosition = selectedOptionNum
        tv.setTextColor(Color.parseColor("#363A43"))
        tv.setTypeface(tv.typeface, Typeface.BOLD)
        tv.background = ContextCompat.getDrawable(this, R.drawable.selected_option_border_bg)
    }

    override fun onBackPressed() {
        AlertDialog.Builder(this)
            .setTitle("Quit Quiz")
            .setMessage("Are you sure you want to quit?")
            .setPositiveButton("Yes") { _, _ -> super.onBackPressed() }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showConfetti() {
        // Simple confetti implementation: pulse the whole screen or specific elements
        binding.root.animate().alpha(0.8f).setDuration(100).withEndAction {
            binding.root.animate().alpha(1f).setDuration(100)
        }
        Toast.makeText(this, "STREAK! ${mStreak} in a row!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        mTimer?.cancel()
        mSoundManager.release()
    }
}
