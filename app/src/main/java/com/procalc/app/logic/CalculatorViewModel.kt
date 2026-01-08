package com.procalc.app.logic

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import net.objecthunter.exp4j.ExpressionBuilder
import java.text.DecimalFormat

data class CalculatorState(
    val expression: String = "",
    val result: String = "",
    val history: List<Pair<String, String>> = emptyList()
)

class CalculatorViewModel : ViewModel() {
    private val _state = mutableStateOf(CalculatorState())
    val state: State<CalculatorState> = _state

    private val decimalFormat = DecimalFormat("#.#######")

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> append(action.number.toString())
            is CalculatorAction.Symbol -> append(action.symbol)
            is CalculatorAction.Clear -> _state.value = _state.value.copy(expression = "", result = "")
            is CalculatorAction.Delete -> deleteLast()
            is CalculatorAction.Calculate -> calculateResult()
            is CalculatorAction.ClearHistory -> _state.value = _state.value.copy(history = emptyList())
        }
    }

    private fun append(str: String) {
        _state.value = _state.value.copy(
            expression = _state.value.expression + str
        )
    }

    private fun deleteLast() {
        if (_state.value.expression.isNotEmpty()) {
            _state.value = _state.value.copy(
                expression = _state.value.expression.dropLast(1)
            )
        }
    }

    private fun calculateResult() {
        val exprStr = _state.value.expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("√", "sqrt")
        
        if (exprStr.isEmpty()) return

        try {
            val expression = ExpressionBuilder(exprStr).build()
            val result = expression.evaluate()
            val formattedResult = decimalFormat.format(result)
            
            val newHistory = listOf(exprStr to formattedResult) + _state.value.history
            _state.value = _state.value.copy(
                result = formattedResult,
                history = newHistory.take(20)
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(result = "Error")
        }
    }
}

sealed class CalculatorAction {
    data class Number(val number: Int) : CalculatorAction()
    data class Symbol(val symbol: String) : CalculatorAction()
    object Clear : CalculatorAction()
    object Delete : CalculatorAction()
    object Calculate : CalculatorAction()
    object ClearHistory : CalculatorAction()
}