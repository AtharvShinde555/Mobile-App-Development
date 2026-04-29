package com.example.miniproject.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.miniproject.data.local.QuizResult
import com.example.miniproject.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val results: List<QuizResult>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = results[position]
        holder.binding.categoryText.text = result.subject
        holder.binding.scoreText.text = "${result.score}/${result.totalQuestions}"
        
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.binding.dateText.text = sdf.format(Date(result.date))
        
        // Sensor: Display stored GPS location if available
        if (result.location != null) {
            holder.binding.dateText.text = "${holder.binding.dateText.text} \u2022 Loc: ${result.location}"
        }
    }

    override fun getItemCount() = results.size
}
