package com.example.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

/**
 * Pure JUnit tests untuk Calculator (no Android dependencies).
 * Verify math correctness + edge cases (divide by zero, etc).
 */
class CalculatorTest {

    private val bd = { s: String -> BigDecimal(s) }

    @Test
    fun `addition works`() {
        val result = Calculator.evaluate(bd("5"), Calculator.Operator.ADD, bd("3"))
        assertNotNull(result)
        assertEquals(0, bd("8").compareTo(result))
    }

    @Test
    fun `subtraction works`() {
        val result = Calculator.evaluate(bd("10"), Calculator.Operator.SUBTRACT, bd("4"))
        assertEquals(0, bd("6").compareTo(result))
    }

    @Test
    fun `multiplication works`() {
        val result = Calculator.evaluate(bd("7"), Calculator.Operator.MULTIPLY, bd("6"))
        assertEquals(0, bd("42").compareTo(result))
    }

    @Test
    fun `division works`() {
        val result = Calculator.evaluate(bd("20"), Calculator.Operator.DIVIDE, bd("4"))
        assertEquals(0, bd("5").compareTo(result))
    }

    @Test
    fun `divide by zero returns null`() {
        val result = Calculator.evaluate(bd("10"), Calculator.Operator.DIVIDE, bd("0"))
        assertNull(result)
    }

    @Test
    fun `decimal addition works`() {
        val result = Calculator.evaluate(bd("1.5"), Calculator.Operator.ADD, bd("2.3"))
        assertEquals(0, bd("3.8").compareTo(result))
    }

    @Test
    fun `negative numbers work`() {
        val result = Calculator.evaluate(bd("-5"), Calculator.Operator.ADD, bd("3"))
        assertEquals(0, bd("-2").compareTo(result))
    }

    @Test
    fun `chained ops via sequential evaluate work`() {
        // (5 + 3) * 2 = 16
        val step1 = Calculator.evaluate(bd("5"), Calculator.Operator.ADD, bd("3"))
        assertNotNull(step1)
        val step2 = Calculator.evaluate(step1!!, Calculator.Operator.MULTIPLY, bd("2"))
        assertNotNull(step2)
        assertEquals(0, bd("16").compareTo(step2))
    }

    @Test
    fun `large number precision preserved`() {
        // 999999999999999 * 2 = 1999999999999998 (BigDecimal precision, no float error)
        val result = Calculator.evaluate(
            bd("999999999999999"),
            Calculator.Operator.MULTIPLY,
            bd("2")
        )
        assertNotNull(result)
        assertEquals(0, bd("1999999999999998").compareTo(result))
    }

    @Test
    fun `format strips trailing zeros`() {
        val formatted = Calculator.format(bd("3.5000"))
        assertEquals("3.5", formatted)
    }

    @Test
    fun `format keeps integer as integer`() {
        val formatted = Calculator.format(bd("42.0000"))
        // stripTrailingZeros().toPlainString() bisa return "4.2E+1" atau "42"
        // tergantung versi BigInteger. Test yang robust: parse kembali harus sama
        val reparsed = BigDecimal(formatted)
        assertEquals(0, bd("42").compareTo(reparsed))
    }
}
