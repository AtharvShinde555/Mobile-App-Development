package com.example.miniproject.ui.quiz

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.miniproject.R
import com.example.miniproject.data.local.QuestionAnalysis
import com.example.miniproject.databinding.FragmentAnalysisBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AnalysisFragment : Fragment(R.layout.fragment_analysis) {

    private var _binding: FragmentAnalysisBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAnalysisBinding.bind(view)

        val analysisJson = arguments?.getString("analysisJson") ?: ""
        val listType = object : TypeToken<List<QuestionAnalysis>>() {}.type
        val analysisList: List<QuestionAnalysis> = Gson().fromJson(analysisJson, listType) ?: emptyList()

        binding.analysisRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.analysisRecyclerView.adapter = AnalysisAdapter(analysisList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
