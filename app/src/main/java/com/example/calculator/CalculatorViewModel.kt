package com.example.calculator

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.math.BigDecimal

/**
 * State holder buat calculator. Survive configuration changes
 * (rotation) via ViewModel — gak ulang input user kalau hp diputar.
 *
 * State machine:
 *   - inputBuffer  : string angka yang sedang diketik user (mis. "12.3")
 *   - accumulator  : operand kiri yang sudah tersimpan + operator
 *                    yang akan dipakai pas user tekan "="
 *   - display      : string buat ditampilin di TextView utama
 *   - error        : flag error state (mis. divide by zero)
 *
 * Trigger: MainActivity panggil method onNumber/onOperator/onEquals/dst
 * → ViewModel update internal state → LiveData<UiState> emit
 * → Activity observe dan render.
 */
class CalculatorViewModel : ViewModel() {

    private val _state = MutableLiveData(UiState())
    val state: LiveData<UiState> = _state

    // Internal accumulator state
    private var accumulator: BigDecimal? = null
    private var pendingOp: Calculator.Operator? = null
    private var replaceOnNextDigit: Boolean = false

    data class UiState(
        val display: String = "0",
        val expression: String = "",
        val isError: Boolean = false,
    )

    // ======== Input handlers ========

    fun onDigit(digit: String) {
        val current = _state.value ?: UiState()
        if (current.isError) resetAll()

        val currentDisplay = _state.value!!.display
        val nextDisplay = when {
            replaceOnNextDigit -> digit
            currentDisplay == "0" -> digit
            currentDisplay == "-0" -> "-$digit"
            else -> currentDisplay + digit
        }
        replaceOnNextDigit = false
        _state.value = current.copy(display = nextDisplay, expression = buildExpression(nextDisplay))
    }

    fun onDecimal() {
        val current = _state.value ?: UiState()
        if (current.isError) resetAll()

        val currentDisplay = _state.value!!.display
        val nextDisplay = when {
            replaceOnNextDigit -> "0."
            currentDisplay.contains(".") -> currentDisplay
            else -> "$currentDisplay."
        }
        replaceOnNextDigit = false
        _state.value = current.copy(display = nextDisplay, expression = buildExpression(nextDisplay))
    }

    fun onOperator(op: Calculator.Operator) {
        val current = _state.value ?: UiState()
        if (current.isError) return

        val currentValue = parseDisplay() ?: return

        // Kalau ada pending op + user input angka baru, hitung dulu
        // (mis. 5 + 3 + → setelah "+" kedua, 5+3=8 disimpan, "+" jadi pending)
        if (pendingOp != null && !replaceOnNextDigit && accumulator != null) {
            val left = accumulator!!
            val right = currentValue
            val result = Calculator.evaluate(left, pendingOp!!, right)
            if (result == null) {
                setError("Error")
                return
            }
            accumulator = result
            val newDisplay = Calculator.format(result)
            _state.value = current.copy(
                display = newDisplay,
                expression = buildExpression(newDisplay, op),
            )
        } else {
            accumulator = currentValue
            val display = Calculator.format(currentValue)
            _state.value = current.copy(
                display = display,
                expression = buildExpression(display, op),
            )
        }
        pendingOp = op
        replaceOnNextDigit = true
    }

    fun onEquals() {
        val current = _state.value ?: UiState()
        if (current.isError) return

        val pendingOpLocal = pendingOp
        val accumulatorLocal = accumulator

        if (pendingOpLocal != null && accumulatorLocal != null) {
            val right = parseDisplay() ?: return
            val result = Calculator.evaluate(accumulatorLocal, pendingOpLocal, right)
            if (result == null) {
                setError("Error")
                return
            }
            val display = Calculator.format(result)
            _state.value = current.copy(
                display = display,
                expression = "$display",
            )
            // Setelah =, hasil jadi accumulator tanpa pending op,
            // jadi input angka berikutnya mulai fresh
            accumulator = result
            pendingOp = null
            replaceOnNextDigit = true
        }
    }

    fun onClear() = resetAll()

    fun onDelete() {
        val current = _state.value ?: return
        if (current.isError) {
            resetAll()
            return
        }
        if (replaceOnNextDigit) return

        val currentDisplay = current.display
        val nextDisplay = when {
            currentDisplay.length <= 1 || (currentDisplay.length == 2 && currentDisplay.startsWith("-")) -> "0"
            else -> currentDisplay.dropLast(1)
        }
        _state.value = current.copy(display = nextDisplay, expression = buildExpression(nextDisplay))
    }

    fun onToggleSign() {
        val current = _state.value ?: return
        if (current.isError) return
        if (current.display == "0") return

        val currentDisplay = current.display
        val nextDisplay = if (currentDisplay.startsWith("-")) {
            currentDisplay.drop(1)
        } else {
            "-$currentDisplay"
        }
        _state.value = current.copy(display = nextDisplay, expression = buildExpression(nextDisplay))
    }

    fun onPercent() {
        val current = _state.value ?: return
        if (current.isError) return

        val currentValue = parseDisplay() ?: return
        val result = currentValue.divide(BigDecimal(100), Calculator.let {
            java.math.MathContext(15, java.math.RoundingMode.HALF_UP)
        })
        val display = Calculator.format(result)
        _state.value = current.copy(display = display, expression = buildExpression(display))
    }

    // ======== Helpers ========

    private fun resetAll() {
        accumulator = null
        pendingOp = null
        replaceOnNextDigit = false
        _state.value = UiState()
    }

    private fun setError(msg: String) {
        accumulator = null
        pendingOp = null
        replaceOnNextDigit = false
        _state.value = UiState(display = msg, expression = "", isError = true)
    }

    private fun parseDisplay(): BigDecimal? = try {
        BigDecimal(_state.value?.display ?: "0")
    } catch (e: NumberFormatException) {
        null
    }

    private fun buildExpression(display: String, op: Calculator.Operator? = null): String {
        val left = accumulator?.let(Calculator::format) ?: return ""
        return if (op != null) "$left ${op.symbol} $display" else display
    }
}
