package com.example.miniproject.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.miniproject.R
import com.example.miniproject.data.local.LocalQuestions
import com.example.miniproject.databinding.FragmentSubjectSelectionBinding
import com.example.miniproject.databinding.ItemSubjectBinding

class SubjectSelectionFragment : Fragment(R.layout.fragment_subject_selection) {

    private var _binding: FragmentSubjectSelectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var gestureDetector: GestureDetector

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSubjectSelectionBinding.bind(view)

        val year = arguments?.getString("year") ?: ""
        binding.titleText.text = "Subjects: $year"

        // 3. Gesture: Double Tap to quickly go back
        gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                findNavController().navigateUp()
                Toast.makeText(context, "Double Tapped: Going Back", Toast.LENGTH_SHORT).show()
                return true
            }
        })

        binding.root.setOnTouchListener { v, event ->
            v.performClick()
            gestureDetector.onTouchEvent(event)
            true
        }

        val subjects = LocalQuestions.subjectsMap[year] ?: emptyList()
        binding.subjectsRecyclerView.layoutManager = GridLayoutManager(context, 2)
        binding.subjectsRecyclerView.adapter = SubjectAdapter(subjects) { subject ->
            val bundle = Bundle().apply { putString("subject", subject) }
            findNavController().navigate(R.id.action_subjectSelectionFragment_to_levelSelectionFragment, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class SubjectAdapter(private val subjects: List<String>, private val onClick: (String) -> Unit) :
        RecyclerView.Adapter<SubjectAdapter.ViewHolder>() {
        class ViewHolder(val binding: ItemSubjectBinding) : RecyclerView.ViewHolder(binding.root)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = 
            ViewHolder(ItemSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.binding.subjectTitle.text = subjects[position]
            holder.binding.root.setOnClickListener { onClick(subjects[position]) }
        }
        override fun getItemCount() = subjects.size
    }
}
