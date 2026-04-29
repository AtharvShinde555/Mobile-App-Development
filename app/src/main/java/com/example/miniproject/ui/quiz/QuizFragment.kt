package com.example.miniproject.ui.quiz

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.miniproject.R
import com.example.miniproject.data.local.AppDatabase
import com.example.miniproject.data.local.QuestionAnalysis
import com.example.miniproject.data.local.QuizResult
import com.example.miniproject.data.local.SubjectProgress
import com.example.miniproject.data.model.Question
import com.example.miniproject.databinding.FragmentQuizBinding
import com.example.miniproject.service.QuizNotificationService
import com.example.miniproject.ui.viewmodel.QuizViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuizFragment : Fragment(R.layout.fragment_quiz) {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    private lateinit var gestureDetector: GestureDetector
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var lastLocation: String? = null

    private val viewModel: QuizViewModel by viewModels()
    private var questionsList: List<Question> = emptyList()
    private var currentQuestionIndex = 0
    private var score = 0
    private var timer: CountDownTimer? = null
    private var selectedOptionIndex: Int = -1
    private var isAnswered = false
    
    private val analyses = mutableListOf<QuestionAnalysis>()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            getLocation()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentQuizBinding.bind(view)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        val subject = arguments?.getString("subject") ?: ""
        val level = arguments?.getInt("level") ?: 1
        
        // Use ViewModel to fetch real questions from APIs
        viewModel.fetchQuestions(subject, level)

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.quizProgressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.optionsGroup.visibility = if (isLoading) View.GONE else View.VISIBLE
            binding.nextButton.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.questions.observe(viewLifecycleOwner) { fetchedQuestions ->
            if (fetchedQuestions.isNotEmpty()) {
                questionsList = fetchedQuestions
                displayQuestion()
            } else {
                Toast.makeText(context, "Failed to load questions", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        requestLocationPermission()

        gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 != null && e1.x - e2.x > 100) { 
                    if (!isAnswered) {
                        Toast.makeText(context, "Skipped!", Toast.LENGTH_SHORT).show()
                        moveToNextQuestion()
                        return true
                    }
                }
                return false
            }
        })

        binding.root.setOnTouchListener { v, event ->
            v.performClick()
            gestureDetector.onTouchEvent(event)
            true
        }

        binding.nextButton.setOnClickListener {
            if (!isAnswered) {
                checkAnswer()
            } else {
                moveToNextQuestion()
            }
        }

        setupRadioButtons()
    }

    private fun requestLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                getLocation()
            }
            else -> {
                requestPermissionLauncher.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                lastLocation = "${"%.4f".format(location.latitude)}, ${"%.4f".format(location.longitude)}"
            }
        }
    }

    private fun setupRadioButtons() {
        binding.optionsGroup.setOnCheckedChangeListener { _, checkedId ->
            if (!isAnswered) {
                selectedOptionIndex = when (checkedId) {
                    R.id.option1 -> 0
                    R.id.option2 -> 1
                    R.id.option3 -> 2
                    R.id.option4 -> 3
                    else -> -1
                }
                binding.nextButton.isEnabled = selectedOptionIndex != -1
            }
        }
    }

    private fun displayQuestion() {
        if (questionsList.isEmpty()) return
        
        isAnswered = false
        selectedOptionIndex = -1
        binding.nextButton.text = "Check Answer"
        binding.nextButton.isEnabled = false
        binding.optionsGroup.clearCheck()
        resetOptionStyles()

        val question = questionsList[currentQuestionIndex]
        binding.questionNumberText.text = "Question ${currentQuestionIndex + 1}/${questionsList.size}"
        binding.questionText.text = question.question
        binding.quizProgressBar.progress = ((currentQuestionIndex + 1) * 100) / questionsList.size

        binding.option1.text = question.options.getOrElse(0) { "" }
        binding.option2.text = question.options.getOrElse(1) { "" }
        binding.option3.text = question.options.getOrElse(2) { "" }
        binding.option4.text = question.options.getOrElse(3) { "" }

        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.timerText.text = "Time: ${millisUntilFinished / 1000}s"
            }
            override fun onFinish() { if (!isAnswered) checkAnswer() }
        }.start()
    }

    private fun checkAnswer() {
        isAnswered = true
        timer?.cancel()
        val question = questionsList[currentQuestionIndex]
        val correctIndex = question.correctAnswerIndex
        
        val isCorrect = selectedOptionIndex == correctIndex
        if (isCorrect) score++

        analyses.add(QuestionAnalysis(
            question.question,
            if (selectedOptionIndex != -1) question.options[selectedOptionIndex] else "No Answer",
            question.options[correctIndex],
            isCorrect,
            question.explanation
        ))

        highlightOptions(correctIndex, selectedOptionIndex)
        binding.nextButton.text = if (currentQuestionIndex == questionsList.size - 1) "Finish" else "Next"
        binding.nextButton.isEnabled = true
    }

    private fun highlightOptions(correct: Int, selected: Int) {
        val correctColor = ContextCompat.getColor(requireContext(), R.color.correctColor)
        val wrongColor = ContextCompat.getColor(requireContext(), R.color.wrongColor)

        for (i in 0 until binding.optionsGroup.childCount) {
            val rb = binding.optionsGroup.getChildAt(i) as RadioButton
            rb.isEnabled = false
            if (i == correct) {
                rb.buttonTintList = ColorStateList.valueOf(correctColor)
                rb.setBackgroundResource(R.drawable.option_correct_bg)
            } else if (i == selected) {
                rb.buttonTintList = ColorStateList.valueOf(wrongColor)
                rb.setBackgroundResource(R.drawable.option_wrong_bg)
            }
        }
    }

    private fun resetOptionStyles() {
        for (i in 0 until binding.optionsGroup.childCount) {
            val rb = binding.optionsGroup.getChildAt(i) as RadioButton
            rb.isEnabled = true
            rb.buttonTintList = null
            rb.setBackgroundResource(R.drawable.option_background)
        }
    }

    private fun moveToNextQuestion() {
        if (currentQuestionIndex < questionsList.size - 1) {
            currentQuestionIndex++
            displayQuestion()
        } else {
            saveAndFinish()
        }
    }

    private fun saveAndFinish() {
        val subject = arguments?.getString("subject") ?: "Mixed"
        val level = arguments?.getInt("level") ?: 1
        
        val result = QuizResult(
            subject = subject,
            level = level,
            score = score,
            totalQuestions = questionsList.size,
            questionAnalysesJson = Gson().toJson(analyses),
            location = lastLocation
        )

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            db.quizDao().insertResult(result)
            
            val serviceIntent = Intent(requireContext(), QuizNotificationService::class.java).apply {
                putExtra("score", score)
                putExtra("total", questionsList.size)
                putExtra("subject", subject)
            }
            requireContext().startService(serviceIntent)
            
            val percentage = (score.toDouble() / questionsList.size) * 100
            if (percentage >= 80 && level < 3 && subject != "Master Quiz") {
                val currentProgress = db.quizDao().getProgress(subject)
                if ((currentProgress?.unlockedLevel ?: 1) <= level) {
                    db.quizDao().updateProgress(SubjectProgress(subject, level + 1))
                }
            }

            withContext(Dispatchers.Main) {
                val bundle = Bundle().apply {
                    putInt("score", score)
                    putInt("total", questionsList.size)
                    putString("analysisJson", result.questionAnalysesJson)
                }
                findNavController().navigate(R.id.action_quizFragment_to_resultFragment, bundle)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
        _binding = null
    }
}
