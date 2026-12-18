package com.galaxy.project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityCalculatorBinding

class CalculatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalculatorBinding
    private var expression = ""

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

        binding.btnPlusMinus.setOnClickListener {
            if (expression.startsWith("-")) {
                expression = expression.removePrefix("-")
            } else if (expression.isNotEmpty()) {
                expression = "-$expression"
            }
            updateDisplay()
        }

        binding.btnClear.setOnClickListener {
            expression = ""
            updateDisplay()
        }

        binding.btnBackspace.setOnClickListener {
            if (expression.isNotEmpty()) {
                expression = expression.dropLast(1)
                updateDisplay()
            }
        }

        binding.btnEquals.setOnClickListener {
            val result = evaluate(expression)
            if (result != null) {
                binding.tvResult.text = "= ${formatResult(result)}"
                HistoryManager.logActivity(this, "Menghitung: $expression = ${formatResult(result)}")
            } else {
                binding.tvResult.text = "Error"
            }
        }
    }

    private fun append(value: String) {
        expression += value
        updateDisplay()
    }

    private fun updateDisplay() {
        binding.tvDisplay.text = if (expression.isEmpty()) "0" else expression
        val result = evaluate(expression)
        if (result != null && expression.isNotEmpty()) {
            binding.tvResult.text = "= ${formatResult(result)}"
        } else {
            binding.tvResult.text = ""
        }
    }

    private fun formatResult(value: Double): String {
        return if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
    }

    private fun evaluate(expr: String): Double? {
        if (expr.isBlank()) return null
        return try {
            val clean = expr.replace("×", "*").replace("÷", "/")
            val parser = Parser(clean)
            val result = parser.parse()
            if (parser.hasRemaining()) null else result
        } catch (e: Exception) {
            null
        }
    }

    private class Parser(private val s: String) {
        var pos = 0
        fun hasRemaining(): Boolean {
            while (pos < s.length && s[pos] == ' ') pos++
            return pos < s.length
        }
        fun parse(): Double = parseAdd()
        private fun parseAdd(): Double {
            var v = parseMul()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; v += parseMul() }
                    '-' -> { pos++; v -= parseMul() }
                    else -> return v
                }
            }
            return v
        }
        private fun parseMul(): Double {
            var v = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; v *= parseFactor() }
                    '/' -> { pos++; v /= parseFactor() }
                    '%' -> { pos++; v %= 100.0 }
                    else -> return v
                }
            }
            return v
        }
        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '(') {
                pos++
                val v = parseAdd()
                if (pos < s.length && s[pos] == ')') pos++
                return v
            }
            if (pos < s.length && s[pos] == '-') {
                pos++
                return -parseFactor()
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Invalid")
            return s.substring(start, pos).toDouble()
        }
    }
}
