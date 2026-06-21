package com.example.calculator

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.calculator.databinding.ActivityMainBinding
import com.google.android.material.button.MaterialButton

/**
 * Main activity untuk Calculator App.
 *
 * Activity cuma handle binding View ↔ ViewModel. Logic di Calculator +
 * CalculatorViewModel. Pakai View Binding (type-safe, generated).
 *
 * Buttons pakai tag di XML untuk routing click handler — gak perlu
 * satu-satu findViewById atau setOnClickListener untuk 19 tombol.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Observe state dari ViewModel → update display
        viewModel.state.observe(this) { state ->
            binding.tvDisplay.text = state.display
            binding.tvExpression.text = state.expression
            binding.tvExpression.visibility = if (state.expression.isEmpty()) View.GONE else View.VISIBLE
        }

        // Pasang click listener ke SEMUA tombol calculator via tag-based routing
        setupCalculatorButtons()
    }

    private fun setupCalculatorButtons() {
        val buttonMap = mapOf(
            // Numbers
            "0" to binding.btn0,
            "1" to binding.btn1,
            "2" to binding.btn2,
            "3" to binding.btn3,
            "4" to binding.btn4,
            "5" to binding.btn5,
            "6" to binding.btn6,
            "7" to binding.btn7,
            "8" to binding.btn8,
            "9" to binding.btn9,
            // Decimal
            "." to binding.btnDecimal,
            // Operators
            "+" to binding.btnAdd,
            "-" to binding.btnSubtract,
            "*" to binding.btnMultiply,
            "/" to binding.btnDivide,
            // Actions
            "=" to binding.btnEquals,
            "AC" to binding.btnClear,
            "DEL" to binding.btnDelete,
            "+/-" to binding.btnSign,
            "%" to binding.btnPercent,
        )

        buttonMap.forEach { (tag, button) ->
            button.setOnClickListener { onButtonClick(tag) }
        }
    }

    private fun onButtonClick(tag: String) {
        // Haptic feedback (HALF_LIGHT — gak ganggu)
        binding.root.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

        when (tag) {
            in "0".."9" -> viewModel.onDigit(tag)
            "." -> viewModel.onDecimal()
            "+" -> viewModel.onOperator(Calculator.Operator.ADD)
            "-" -> viewModel.onOperator(Calculator.Operator.SUBTRACT)
            "*" -> viewModel.onOperator(Calculator.Operator.MULTIPLY)
            "/" -> viewModel.onOperator(Calculator.Operator.DIVIDE)
            "=" -> viewModel.onEquals()
            "AC" -> viewModel.onClear()
            "DEL" -> viewModel.onDelete()
            "+/-" -> viewModel.onToggleSign()
            "%" -> viewModel.onPercent()
        }
    }
}
