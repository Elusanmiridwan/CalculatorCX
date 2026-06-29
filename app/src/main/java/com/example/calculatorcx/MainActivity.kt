package com.example.calculatorcx

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var tvEquation: TextView
    private lateinit var tvResult: TextView
    private var lastNumeric: Boolean = false
    private var stateError: Boolean = false
    private var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEquation = findViewById(R.id.tvEquation)
        tvResult = findViewById(R.id.tvResult)

        setNumericOnClickListeners()
        setOperatorOnClickListeners()
        setScientificOnClickListeners()

        findViewById<Button>(R.id.btnC).setOnClickListener {
            tvEquation.text = ""
            tvResult.text = "0"
            lastNumeric = false
            stateError = false
            lastDot = false
        }

        findViewById<Button>(R.id.btnDEL).setOnClickListener {
            val text = tvEquation.text.toString()
            if (text.isNotEmpty()) {
                tvEquation.text = text.substring(0, text.length - 1)
                val newText = tvEquation.text.toString()
                if (newText.isNotEmpty()) {
                    val lastChar = newText.last()
                    lastNumeric = lastChar.isDigit() || lastChar == 'π' || lastChar == 'e' || lastChar == ')'
                    val parts = newText.split(Regex("[^0-9.]"))
                    lastDot = parts.last().contains(".")
                } else {
                    lastNumeric = false
                    lastDot = false
                }
            }
        }

        findViewById<Button>(R.id.btnEqual).setOnClickListener {
            onEqual()
        }
        
        findViewById<Button>(R.id.btnBrackets).setOnClickListener {
            if (stateError) {
                tvEquation.text = "("
                stateError = false
                lastNumeric = false
            } else {
                val text = tvEquation.text.toString()
                if (text.isEmpty() || text.endsWith("(") || text.endsWith("+") || text.endsWith("−") || text.endsWith("×") || text.endsWith("÷")) {
                    tvEquation.append("(")
                    lastNumeric = false
                } else {
                    tvEquation.append(")")
                    lastNumeric = true
                }
            }
        }
    }

    private fun setNumericOnClickListeners() {
        val numericButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        val listener = View.OnClickListener { v ->
            val button = v as Button
            if (stateError) {
                tvEquation.text = button.text
                stateError = false
            } else {
                tvEquation.append(button.text)
            }
            lastNumeric = true
        }
        for (id in numericButtons) {
            findViewById<Button>(id).setOnClickListener(listener)
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            if (lastNumeric && !stateError && !lastDot) {
                tvEquation.append(".")
                lastNumeric = false
                lastDot = true
            }
        }
    }

    private fun setOperatorOnClickListeners() {
        val operatorButtons = listOf(
            R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide
        )
        for (id in operatorButtons) {
            findViewById<Button>(id).setOnClickListener {
                val button = it as Button
                if (lastNumeric && !stateError) {
                    tvEquation.append(button.text)
                    lastNumeric = false
                    lastDot = false
                }
            }
        }
    }

    private fun setScientificOnClickListeners() {
        val scientificButtons = mapOf(
            R.id.btnSin to "sin(",
            R.id.btnCos to "cos(",
            R.id.btnTan to "tan(",
            R.id.btnLog to "log(",
            R.id.btnLn to "log10(", // exp4j log is natural log? Wait, check exp4j docs.
            R.id.btnSqrt to "sqrt(",
            R.id.btnPi to "pi",
            R.id.btnE to "e",
            R.id.btnPower to "^"
        )
        // Note: exp4j log() is log10? No, usually log is natural. 
        // Let's check or just use log and log10 if available.
        // In exp4j: log is natural log (ln), log10 is log base 10.
        // So btnLn should be log, and btnLog should be log10.

        val funcMap = mapOf(
            R.id.btnSin to "sin(",
            R.id.btnCos to "cos(",
            R.id.btnTan to "tan(",
            R.id.btnLog to "log10(",
            R.id.btnLn to "log(",
            R.id.btnSqrt to "sqrt(",
            R.id.btnPi to "π",
            R.id.btnE to "e",
            R.id.btnPower to "^"
        )

        for ((id, func) in funcMap) {
            findViewById<Button>(id).setOnClickListener {
                if (stateError) {
                    tvEquation.text = func
                    stateError = false
                } else {
                    tvEquation.append(func)
                }
                lastNumeric = func == "π" || func == "e"
            }
        }
    }

    private fun onEqual() {
        if (!stateError) {
            val txt = tvEquation.text.toString()
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("π", "pi")
            
            if (txt.isEmpty()) return

            try {
                val expression = ExpressionBuilder(txt).build()
                val result = expression.evaluate()
                tvResult.text = result.toString()
            } catch (ex: Exception) {
                tvResult.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }
}
