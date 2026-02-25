package com.example.myapplication.ui.analytics

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import com.example.myapplication.data.local.dao.CategoryTotal
import com.example.myapplication.databinding.FragmentAnalyticsBinding
import com.example.myapplication.ui.add.ExpenseApplication
import com.example.myapplication.utils.AIInsightHelper
import com.example.myapplication.utils.Category
import com.example.myapplication.viewmodel.ExpenseViewModel
import com.example.myapplication.viewmodel.ExpenseViewModelFactory
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AnalyticsFragment : Fragment() {
    
    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ExpenseViewModel by viewModels {
        ExpenseViewModelFactory((requireActivity().application as ExpenseApplication).repository)
    }
    
    private val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupChart()
        observeData()
    }
    
    private fun setupChart() {
        binding.barChart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setDrawValueAboveBar(true)
            setPinchZoom(false)
            setScaleEnabled(false)
            
            legend.isEnabled = true
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.DKGRAY
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                axisMinimum = 0f
                textColor = Color.DKGRAY
            }
            
            axisRight.isEnabled = false
            
            animateY(1000)
        }
    }
    
    private fun observeData() {
        binding.tvCurrentMonth.text = monthFormat.format(Date())
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.monthlyTotal.collectLatest { total ->
                binding.tvMonthlyTotal.text = "$${String.format("%.2f", total)}"
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.categoryTotals.collectLatest { totals ->
                updateChart(totals)
                updateCategorySummary(totals)
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.aiInsight.collectLatest { insight ->
                binding.tvAiInsight.text = insight
                binding.tvAiInsightLabel.text = "AI Insight"
            }
        }
    }
    
    private fun updateChart(totals: List<CategoryTotal>) {
        if (totals.isEmpty()) {
            binding.barChart.clear()
            binding.barChart.setNoDataText("No expenses to display")
            return
        }
        
        val entries = totals.mapIndexed { index, categoryTotal ->
            BarEntry(index.toFloat(), categoryTotal.total.toFloat())
        }
        
        val labels = totals.map { it.category }
        
        val dataSet = BarDataSet(entries, "Expenses by Category").apply {
            color = getCategoryColor(totals.firstOrNull()?.category ?: "")
            valueTextColor = Color.DKGRAY
            valueTextSize = 10f
        }
        
        val barData = BarData(dataSet).apply {
            barWidth = 0.6f
        }
        
        binding.barChart.apply {
            data = barData
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            invalidate()
        }
    }
    
    private fun updateCategorySummary(totals: List<CategoryTotal>) {
        val totalAmount = totals.sumOf { it.total }
        
        val summaryText = StringBuilder()
        
        Category.getAllCategories().forEach { category ->
            val categoryTotal = totals.find { it.category == category.displayName }
            val amount = categoryTotal?.total ?: 0.0
            val percentage = if (totalAmount > 0) (amount / totalAmount) * 100 else 0.0
            
            summaryText.append("${category.displayName}: $${String.format("%.2f", amount)} (${String.format("%.1f", percentage)}%)\n")
        }
        
        binding.tvCategorySummary.text = summaryText.toString()
    }
    
    private fun getCategoryColor(category: String): Int {
        return when (category) {
            Category.FOOD.displayName -> Color.parseColor("#FF5722")
            Category.TRANSPORT.displayName -> Color.parseColor("#2196F3")
            Category.SHOPPING.displayName -> Color.parseColor("#9C27B0")
            Category.BILLS.displayName -> Color.parseColor("#FF9800")
            Category.ENTERTAINMENT.displayName -> Color.parseColor("#4CAF50")
            else -> Color.parseColor("#607D8B")
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
