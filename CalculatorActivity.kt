package com.galaxy.project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityCalculatorBinding
import java.util.Locale

class CalculatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalculatorBinding
    private val expressionBuilder = StringBuilder()
    private var openParenCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Kalkulator"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Kalkulator")

        setupButtons()
        renderExpression()
    }

    private fun setupButtons() {
        val numberButtons = mapOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9", binding.btnDot to "."
        )
        for ((button, value) in numberButtons) {
            button.setOnClickListener { appendToExpression(value) }
        }

        binding.btnPlus.setOnClickListener { appendToExpression("+") }
        binding.btnMinus.setOnClickListener { appendToExpression("−") }
        binding.btnMultiply.setOnClickListener { appendToExpression("×") }
        binding.btnDivide.setOnClickListener { appendToExpression("÷") }
        binding.btnPercent.setOnClickListener { appendToExpression("%") }

        binding.btnParen.setOnClickListener {
            if (openParenCount == 0 || (expressionBuilder.isNotEmpty() && isOperator(expressionBuilder.last()))) {
                appendToExpression("(")
                openParenCount++
            } else if (openParenCount > 0) {
                appendToExpression(")")
                openParenCount--
            } else {
                appendToExpression("(")
                openParenCount++
            }
        }

        binding.btnClear.setOnClickListener {
            expressionBuilder.clear()
            openParenCount = 0
            binding.tvCalcResult.text = "0"
            renderExpression()
        }

        binding.btnBackspace.setOnClickListener {
            if (expressionBuilder.isNotEmpty()) {
                val removed = expressionBuilder.last()
                if (removed == '(') openParenCount = (openParenCount - 1).coerceAtLeast(0)
                if (removed == ')') openParenCount++
                expressionBuilder.deleteCharAt(expressionBuilder.length - 1)
                renderExpression()
            }
        }

        binding.btnEquals.setOnClickListener {
            calculateResult()
        }
    }

    private fun isOperator(c: Char): Boolean {
        return c == '+' || c == '−' || c == '×' || c == '÷' || c == '%'
    }

    private fun appendToExpression(value: String) {
        if (value != "(" && value != ")" && isOperator(value[0]) && expressionBuilder.isNotEmpty()
            && isOperator(expressionBuilder.last())
        ) {
            // Ganti operator terakhir, jangan menumpuk operator
            expressionBuilder.deleteCharAt(expressionBuilder.length - 1)
        }
        expressionBuilder.append(value)
        renderExpression()
    }

    private fun renderExpression() {
        binding.tvCalcExpression.text = expressionBuilder.toString()
    }

    private fun calculateResult() {
        val rawExpression = expressionBuilder.toString()
        if (rawExpression.isBlank()) return
        try {
            val normalized = rawExpression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
            val parser = SimpleExpressionParser(normalized)
            val result = parser.parse()

            val displayResult = if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                String.format(Locale.US, "%.6f", result).trimEnd('0').trimEnd('.')
            }
            binding.tvCalcResult.text = displayResult
            expressionBuilder.clear()
            expressionBuilder.append(displayResult)
            openParenCount = 0
            renderExpression()
        } catch (e: Exception) {
            binding.tvCalcResult.text = "Error"
        }
    }

    /**
     * Parser ekspresi matematika sederhana yang mendukung + - * / ( ) dan %.
     * Dibuat manual tanpa dependency eksternal agar kalkulator benar-benar menghitung.
     */
    private class SimpleExpressionParser(private val source: String) {
        private var pos = 0

        fun parse(): Double {
            val result = parseExpression()
            skipWhitespace()
            if (pos < source.length) throw IllegalArgumentException("Ekspresi tidak valid")
            return result
        }

        private fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipWhitespace()
                if (peek() == '+') {
                    pos++
                    value += parseTerm()
                } else if (peek() == '-') {
                    pos++
                    value -= parseTerm()
                } else break
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                skipWhitespace()
                if (peek() == '*') {
                    pos++
                    value *= parseFactor()
                } else if (peek() == '/') {
                    pos++
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Pembagian dengan nol")
                    value /= divisor
                } else if (peek() == '%') {
                    pos++
                    value /= 100.0
                } else break
            }
            return value
        }

        private fun parseFactor(): Double {
            skipWhitespace()
            if (peek() == '-') {
                pos++
                return -parseFactor()
            }
            if (peek() == '+') {
                pos++
                return parseFactor()
            }
            if (peek() == '(') {
                pos++
                val value = parseExpression()
                skipWhitespace()
                if (peek() == ')') pos++
                return applyTrailingPercent(value)
            }
            val start = pos
            while (pos < source.length && (source[pos].isDigit() || source[pos] == '.')) {
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Ekspresi tidak valid")
            val number = source.substring(start, pos).toDouble()
            return applyTrailingPercent(number)
        }

        private fun applyTrailingPercent(value: Double): Double {
            skipWhitespace()
            return if (peek() == '%') {
                pos++
                value / 100.0
            } else {
                value
            }
        }

        private fun peek(): Char? = if (pos < source.length) source[pos] else null

        private fun skipWhitespace() {
            while (pos < source.length && source[pos] == ' ') pos++
        }
    }
}
