package com.gafar.scientificcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var tvResult: TextView
    private var lastNumeric: Boolean = false
    private var stateError: Boolean = false
    private var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)
        tvResult = findViewById(R.id.tvResult)

        val numericButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        for (id in numericButtons) {
            findViewById<Button>(id).setOnClickListener { appendText((it as Button).text.toString(), true) }
        }

        val operatorButtons = listOf(
            R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide,
            R.id.btnOpenParen, R.id.btnCloseParen, R.id.btnPower
        )

        for (id in operatorButtons) {
            findViewById<Button>(id).setOnClickListener { appendText((it as Button).text.toString(), false) }
        }

        findViewById<Button>(R.id.btnSin).setOnClickListener { appendText("sin(", false) }
        findViewById<Button>(R.id.btnCos).setOnClickListener { appendText("cos(", false) }
        findViewById<Button>(R.id.btnTan).setOnClickListener { appendText("tan(", false) }
        findViewById<Button>(R.id.btnLog).setOnClickListener { appendText("log10(", false) }
        findViewById<Button>(R.id.btnLn).setOnClickListener { appendText("log(", false) }
        findViewById<Button>(R.id.btnSqrt).setOnClickListener { appendText("sqrt(", false) }
        findViewById<Button>(R.id.btnPi).setOnClickListener { appendText("π", false) }

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            if (lastNumeric && !stateError && !lastDot) {
                tvDisplay.append(".")
                lastNumeric = false
                lastDot = true
            }
        }

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            tvDisplay.text = ""
            tvResult.text = "0"
            lastNumeric = false
            stateError = false
            lastDot = false
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val text = tvDisplay.text.toString()
            if (text.isNotEmpty()) {
                tvDisplay.text = text.dropLast(1)
            }
            tvResult.text = ""
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener { evaluate() }
    }

    private fun appendText(string: String, canClear: Boolean) {
        if (tvResult.text.isNotEmpty() && tvResult.text != "0") {
            tvDisplay.text = ""
        }

        if (canClear) {
            tvResult.text = ""
            tvDisplay.append(string)
            lastNumeric = true
        } else {
            if (tvResult.text == "0" && (string.length > 1 || string == "π" || string == "(")) {
                tvResult.text = ""
            }

            tvDisplay.append(tvResult.text)
            tvDisplay.append(string)
            tvResult.text = ""
            lastNumeric = false
            lastDot = false
        }
    }

    private fun evaluate() {
        if (lastNumeric && !stateError) {
            val input = tvDisplay.text.toString()
            try {
                val expression = ExpressionBuilder(input
                    .replace("×", "*")
                    .replace("÷", "/")
                    .replace("π", "pi")
                ).build()

                val result = expression.evaluate()

                tvResult.text = if (result == result.toLong().toDouble()) {
                    result.toLong().toString()
                } else {
                    result.toString()
                }
                lastDot = true
            } catch (ex: Exception) {
                tvResult.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }
}