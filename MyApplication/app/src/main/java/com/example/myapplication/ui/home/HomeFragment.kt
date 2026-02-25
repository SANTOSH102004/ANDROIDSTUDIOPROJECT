package com.example.myapplication.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.local.entity.ExpenseEntity
import com.example.myapplication.databinding.FragmentHomeBinding
import com.example.myapplication.ui.add.ExpenseApplication
import com.example.myapplication.viewmodel.ExpenseViewModel
import com.example.myapplication.viewmodel.ExpenseViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ExpenseViewModel by viewModels {
        ExpenseViewModelFactory((requireActivity().application as ExpenseApplication).repository)
    }
    
    private lateinit var expenseAdapter: ExpenseAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupSwipeToDelete()
        setupFab()
        observeData()
    }
    
    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter(
            onItemClick = { expense ->
                // Navigate to edit expense using Bundle
                val bundle = bundleOf("expenseId" to expense.id)
                findNavController().navigate(R.id.addExpenseFragment, bundle)
            },
            onDeleteClick = { expense ->
                deleteExpense(expense)
            }
        )
        
        binding.rvExpenses.apply {
            adapter = expenseAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }
    
    private fun setupSwipeToDelete() {
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false
            
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val expense = expenseAdapter.currentList[position]
                deleteExpense(expense)
            }
        }
        
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.rvExpenses)
    }
    
    private fun deleteExpense(expense: ExpenseEntity) {
        viewModel.delete(expense)
        Snackbar.make(binding.root, "Expense deleted", Snackbar.LENGTH_LONG)
            .setAction("Undo") {
                viewModel.insert(expense)
            }
            .show()
    }
    
    private fun setupFab() {
        binding.fabAddExpense.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_add_expense)
        }
    }
    
    private fun observeData() {
        viewModel.allExpenses.observe(viewLifecycleOwner) { expenses ->
            expenseAdapter.submitList(expenses)
            binding.tvEmptyState.visibility = if (expenses.isEmpty()) View.VISIBLE else View.GONE
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.monthlyTotal.collectLatest { total ->
                binding.tvMonthlyTotal.text = "$${String.format("%.2f", total)}"
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.aiInsight.collectLatest { insight ->
                binding.tvAiInsight.text = insight
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
