package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Pure-logic calculator. Tidak pegang state UI — itu kerjaan
 * CalculatorViewModel. Kelas ini stateless, jadi bisa di-unit-test
 * tanpa Robolectric atau Android framework.
 *
 * Design: two-operand sequential. User input "5 + 3 =" → 5+3 = 8.
 * Setelah "=", kalau user input operator lagi, hasil sebelumnya jadi
 * operand kiri (mis. "5 + 3 = 8 × 2 =" → 8×2 = 16).
 *
 * Error handling:
 * - Divide by zero → return null (caller display "Error")
 * - Operator tanpa operand → return null
 * - Hasil overflow/NaN → return null
 */
object Calculator {

    enum class Operator(val symbol: String) {
        ADD("+"),
        SUBTRACT("−"),
        MULTIPLY("×"),
        DIVIDE("÷"),
    }

    private val DIVISION_PRECISION = MathContext(15, RoundingMode.HALF_UP)

    /**
     * Hitung satu langkah: left [op] right.
     * Return null kalau invalid (mis. divide by zero).
     *
     * Precision strategy:
     * - Add/Subtract/Multiply: FULL precision (unlimited digits) — penting
     *   supaya kalkulator gak round angka yang user ketik
     * - Divide: MathContext(15) — divide non-terminating decimal gak ada habisnya,
     *   jadi butuh rounding
     */
    fun evaluate(left: BigDecimal, op: Operator, right: BigDecimal): BigDecimal? {
        return try {
            when (op) {
                Operator.ADD -> left.add(right)
                Operator.SUBTRACT -> left.subtract(right)
                Operator.MULTIPLY -> left.multiply(right)
                Operator.DIVIDE -> {
                    if (right.signum() == 0) null
                    else left.divide(right, DIVISION_PRECISION)
                }
            }
        } catch (e: ArithmeticException) {
            null // overflow
        }
    }

    /**
     * Format BigDecimal untuk display:
     * - Strip trailing zeros setelah decimal point
     * - Max 10 digit sebelum auto-scientific notation (handled at display layer)
     */
    fun format(value: BigDecimal): String {
        val stripped = value.stripTrailingZeros()
        // Kalau scientific notation muncul (angka sangat besar/kecil), tetap tampilkan
        return if (stripped.scale() <= 0 && stripped.toPlainString().contains('.')) {
            // Bilangan bulat yang jadi desimal karena trailing zeros → plain int
            stripped.toBigInteger().toString()
        } else {
            stripped.toPlainString()
        }
    }
}
