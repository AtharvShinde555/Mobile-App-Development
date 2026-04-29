package com.example.miniproject.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.miniproject.R
import com.example.miniproject.data.local.LocalQuestions
import com.example.miniproject.databinding.FragmentHomeBinding
import com.example.miniproject.databinding.ItemYearBinding

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        binding.yearsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.yearsRecyclerView.adapter = YearsAdapter(LocalQuestions.years.filter { it != "Master Quiz" }) { year ->
            val bundle = Bundle().apply { putString("year", year) }
            findNavController().navigate(R.id.action_homeFragment_to_subjectSelectionFragment, bundle)
        }

        binding.masterQuizButton.setOnClickListener {
            val bundle = Bundle().apply { 
                putString("subject", "Master Quiz")
                putInt("level", 0) 
            }
            findNavController().navigate(R.id.action_homeFragment_to_quizFragment, bundle)
        }

        binding.historyBtn.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_historyFragment)
        }

        binding.profileBtn.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class YearsAdapter(private val years: List<String>, private val onClick: (String) -> Unit) :
        RecyclerView.Adapter<YearsAdapter.ViewHolder>() {
        
        class ViewHolder(val binding: ItemYearBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemYearBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.binding.yearTitle.text = years[position]
            holder.binding.root.setOnClickListener { onClick(years[position]) }
        }

        override fun getItemCount() = years.size
    }
}
