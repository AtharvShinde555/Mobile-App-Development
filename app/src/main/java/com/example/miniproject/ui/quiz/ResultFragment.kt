package com.example.miniproject.ui.quiz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.miniproject.R
import com.example.miniproject.databinding.FragmentResultBinding

class ResultFragment : Fragment(R.layout.fragment_result) {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!
    private lateinit var gestureDetector: GestureDetector

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentResultBinding.bind(view)

        val score = arguments?.getInt("score") ?: 0
        val total = arguments?.getInt("total") ?: 0
        val percentage = if (total > 0) (score.toDouble() / total * 100).toInt() else 0

        binding.scoreText.text = "$score/$total"
        
        updateFeedback(percentage)

        // 4. Gesture: Fling (Swipe Up) to Share Result
        gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 != null && e1.y - e2.y > 100) { // Swipe Up
                    shareResult(score, total)
                    return true
                }
                return false
            }
        })

        binding.root.setOnTouchListener { v, event ->
            v.performClick()
            gestureDetector.onTouchEvent(event)
            true
        }

        binding.homeButton.setOnClickListener {
            findNavController().navigate(R.id.action_resultFragment_to_homeFragment)
        }

        binding.shareResultButton.setOnClickListener {
            shareResult(score, total)
        }
        
        // Using an Outlined Button for Analysis (Implicit Intent to show Analysis if we had a web link, 
        // but here we navigate to AnalysisFragment)
        binding.analysisButton.setOnClickListener {
            val bundle = Bundle().apply {
                putString("analysisJson", arguments?.getString("analysisJson"))
            }
            findNavController().navigate(R.id.action_resultFragment_to_analysisFragment, bundle)
        }
    }

    private fun updateFeedback(percentage: Int) {
        val (title, feedback, icon) = when {
            percentage >= 90 -> Triple("Outstanding!", "You're a Computer Engineering Genius!", android.R.drawable.btn_star_big_on)
            percentage >= 70 -> Triple("Great Job!", "Solid understanding of the core concepts.", android.R.drawable.btn_star_big_on)
            percentage >= 50 -> Triple("Good Effort", "Keep studying to master these subjects.", android.R.drawable.btn_star_big_off)
            else -> Triple("Keep Learning", "Engineering is tough, don't give up!", android.R.drawable.ic_dialog_info)
        }

        binding.resultTitle.text = title
        binding.feedbackText.text = feedback
        binding.resultIcon.setImageResource(icon)
    }

    private fun shareResult(score: Int, total: Int) {
        // Intent usage: Implicit Intent to share text
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My Engineering Quiz Score")
            putExtra(Intent.EXTRA_TEXT, "I just scored $score/$total on the Computer Engineering Quiz App! Can you beat my score?")
        }
        startActivity(Intent.createChooser(shareIntent, "Share your success via"))
        Toast.makeText(context, "Opening Share Menu...", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
