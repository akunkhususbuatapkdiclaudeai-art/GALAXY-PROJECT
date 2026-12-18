package com.galaxy.project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityCalculatorBinding

class CalculatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalculatorBinding
    private var expression = ""
    private var openParen = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Kalkulator"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Kalkulator")

        val numberButtons = listOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9", binding.btnDot to "."
        )
        numberButtons.forEach { (btn, value) ->
            btn.setOnClickListener { append(value) }
        }

        binding.btnPlus.setOnClickListener { append("+") }
        binding.btnMinus.setOnClickListener { append("-") }
        binding.btnMultiply.setOnClickListener { append("×") }
        binding.btnDivide.setOnClickListener { append("÷") }
        binding.btnPercent.setOnClickListener { append("%") }

        binding.btnParen.setOnClickListener {
            if (openParen > 0 && (expression.lastOrNull()?.isDigit() == true || expression.endsWith(")"))) {
                append(")")
                openParen--
            } else {
                append("(")
                openParen++
            }
        }

        binding.btnClear.setOnClickListener {
            expression = ""
            openParen = 0
            updateDisplay()
        }

        binding.btnBackspace.setOnClickListener {
            if (expression.isNotEmpty()) {
                if (expression.endsWith("(")) openParen--
                if (expression.endsWith(")")) openParen++
                expression = expression.dropLast(1)
                updateDisplay()
            }
        }

        binding.btnEquals.setOnClickListener {
            val result = evaluate(expression)
            if (result != null) {
                binding.tvCalcResult.text = formatResult(result)
                HistoryManager.logActivity(this, "Menghitung: $expression = ${formatResult(result)}")
            } else {
                binding.tvCalcResult.text = "Error"
            }
        }
    }

    private fun append(value: String) {
        expression += value
        updateDisplay()
    }

    private fun updateDisplay() {
        binding.tvCalcExpression.text = expression
        val result = evaluate(expression)
        if (result != null && expression.isNotEmpty()) {
            binding.tvCalcResult.text = formatResult(result)
        }
    }

    private fun formatResult(value: Double): String {
        return if (value == value.toLong().toDouble()) value.toLong().to
