package com.example.miniproject.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.miniproject.R
import com.example.miniproject.databinding.FragmentHistoryBinding
import com.example.miniproject.ui.viewmodel.QuizViewModel

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuizViewModel by viewModels()
    private lateinit var adapter: HistoryAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHistoryBinding.bind(view)

        binding.historyRecyclerView.layoutManager = LinearLayoutManager(context)
        
        viewModel.history.observe(viewLifecycleOwner) { results ->
            adapter = HistoryAdapter(results)
            binding.historyRecyclerView.adapter = adapter
            setupSwipeToDelete()
        }

        viewModel.loadHistory()

        // 1. Gesture: Long Press on FAB to Clear All (Extra protection)
        binding.clearHistoryFab.setOnLongClickListener {
            viewModel.clearHistory()
            Toast.makeText(context, "History Cleared", Toast.LENGTH_SHORT).show()
            true
        }

        // Standard click still works
        binding.clearHistoryFab.setOnClickListener {
            Toast.makeText(context, "Long press to clear all history", Toast.LENGTH_SHORT).show()
        }
    }

    // 2. Gesture: Swipe to Delete (ItemTouchHelper)
    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(r: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val result = viewModel.history.value?.get(position)
                if (result != null) {
                    viewModel.deleteResult(result)
                    Toast.makeText(context, "Result Deleted", Toast.LENGTH_SHORT).show()
                }
            }
        }
        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.historyRecyclerView)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
