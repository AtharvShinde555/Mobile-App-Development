package com.example.miniproject.ui.quiz

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.miniproject.R
import com.example.miniproject.data.local.QuestionAnalysis
import com.example.miniproject.databinding.ItemAnalysisBinding

class AnalysisAdapter(private val analysisList: List<QuestionAnalysis>) :
    RecyclerView.Adapter<AnalysisAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAnalysisBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAnalysisBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val analysis = analysisList[position]
        holder.binding.questionText.text = "${position + 1}. ${analysis.question}"
        holder.binding.selectedAnswerText.text = analysis.selectedAnswer
        holder.binding.correctAnswerText.text = analysis.correctAnswer
        holder.binding.explanationText.text = analysis.explanation

        val color = if (analysis.isCorrect) R.color.correctColor else R.color.wrongColor
        holder.binding.selectedAnswerText.setTextColor(ContextCompat.getColor(holder.itemView.context, color))
    }

    override fun getItemCount() = analysisList.size
}
