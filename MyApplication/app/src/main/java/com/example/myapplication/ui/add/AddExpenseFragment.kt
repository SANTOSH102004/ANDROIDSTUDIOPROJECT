package com.example.myapplication.ui.add

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplication.R
import com.example.myapplication.data.local.entity.ExpenseEntity
import com.example.myapplication.databinding.FragmentAddExpenseBinding
import com.example.myapplication.utils.Category
import com.example.myapplication.viewmodel.ExpenseViewModel
import com.example.myapplication.viewmodel.ExpenseViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class AddExpenseFragment : Fragment() {
    
    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ExpenseViewModel by viewModels {
        ExpenseViewModelFactory((requireActivity().application as ExpenseApplication).repository)
    }
    
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private var selectedDate: Long = System.currentTimeMillis()
    private var isEditMode = false
    private var expenseId: Long = 0
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupCategoryDropdown()
        setupDatePicker()
        setupSaveButton()
        
        // Check if editing existing expense - get from arguments bundle
        expenseId = arguments?.getLong("expenseId", -1L) ?: -1L
        if (expenseId != -1L) {
            isEditMode = true
            loadExpense(expenseId)
        }
    }
    
    private fun setupCategoryDropdown() {
        val categories = Category.getAllCategories().map { it.displayName }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(adapter)
        binding.actvCategory.setText(Category.FOOD.displayName, false)
    }
    
    private fun setupDatePicker() {
        updateDateDisplay()
        
        binding.tilDate.setEndIconOnClickListener {
            showDatePicker()
        }
        
        binding.etDate.setOnClickListener {
            showDatePicker()
        }
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDate
        
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDate = calendar.timeInMillis
                updateDateDisplay()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
    
    private fun updateDateDisplay() {
        binding.etDate.setText(dateFormat.format(Date(selectedDate)))
    }
    
    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            saveExpense()
        }
        
        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }
    
    private fun loadExpense(id: Long) {
        viewModel.getExpenseById(id)
        viewModel.selectedExpense.observe(viewLifecycleOwner) { expense ->
            expense?.let {
                binding.etAmount.setText(it.amount.toString())
                binding.actvCategory.setText(it.category, false)
                binding.etNote.setText(it.note)
                selectedDate = it.date
                updateDateDisplay()
                binding.tvTitle.text = "Edit Expense"
                binding.btnSave.text = "Update"
            }
        }
    }
    
    private fun saveExpense() {
        val amountText = binding.etAmount.text.toString()
        val category = binding.actvCategory.text.toString()
        val note = binding.etNote.text.toString()
        
        if (amountText.isEmpty()) {
            binding.tilAmount.error = "Please enter amount"
            return
        }
        
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            binding.tilAmount.error = "Please enter valid amount"
            return
        }
        
        if (category.isEmpty()) {
            binding.tilCategory.error = "Please select category"
            return
        }
        
        binding.tilAmount.error = null
        binding.tilCategory.error = null
        
        val expense = ExpenseEntity(
            id = if (isEditMode) expenseId else 0,
            amount = amount,
            category = category,
            note = note,
            date = selectedDate
        )
        
        if (isEditMode) {
            viewModel.update(expense)
        } else {
            viewModel.insert(expense)
        }
        
        findNavController().navigateUp()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.clearSelectedExpense()
        _binding = null
    }
}
