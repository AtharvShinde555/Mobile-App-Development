package com.example.miniproject.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.miniproject.R
import com.example.miniproject.data.local.AppDatabase
import com.example.miniproject.databinding.FragmentLevelSelectionBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LevelSelectionFragment : Fragment(R.layout.fragment_level_selection) {

    private var _binding: FragmentLevelSelectionBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLevelSelectionBinding.bind(view)

        val subject = arguments?.getString("subject") ?: ""
        binding.subjectTitle.text = subject

        loadProgress(subject)

        binding.level1Btn.setOnClickListener { startQuiz(subject, 1) }
        binding.level2Btn.setOnClickListener { startQuiz(subject, 2) }
        binding.level3Btn.setOnClickListener { startQuiz(subject, 3) }
    }

    private fun loadProgress(subject: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val progress = db.quizDao().getProgress(subject)
            val unlockedLevel = progress?.unlockedLevel ?: 1

            withContext(Dispatchers.Main) {
                binding.level2Btn.isEnabled = unlockedLevel >= 2
                binding.level3Btn.isEnabled = unlockedLevel >= 3
                
                if (unlockedLevel < 2) binding.level2Btn.alpha = 0.5f
                if (unlockedLevel < 3) binding.level3Btn.alpha = 0.5f
            }
        }
    }

    private fun startQuiz(subject: String, level: Int) {
        val bundle = Bundle().apply {
            putString("subject", subject)
            putInt("level", level)
        }
        findNavController().navigate(R.id.action_levelSelectionFragment_to_quizFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
