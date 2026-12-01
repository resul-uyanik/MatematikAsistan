package com.example.matematik

import com.example.matematik.domain.ExpressionParser
import com.example.matematik.domain.ParseResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val parser = ExpressionParser()

    @Test
    fun operatorPrecedenceAndSteps_areEvaluatedCorrectly() {
        val res = parser.evaluateWithSteps("2 + 3 * 4")
        assertTrue(res is ParseResult.Success)
        val success = res as ParseResult.Success
        assertEquals(14.0, success.result, 0.0001)
        assertTrue(success.steps.isNotEmpty())
    }

    @Test
    fun parentheses_areResolvedBeforeOuterOperations() {
        val res = parser.evaluateWithSteps("(18 + 6) / 4")
        assertTrue(res is ParseResult.Success)
        val success = res as ParseResult.Success
        assertEquals("6", success.formattedResult)
    }

    @Test
    fun divisionByZero_returnsErrorInsteadOfCrash() {
        val res = parser.evaluateWithSteps("10 / 0")
        assertTrue(res is ParseResult.Error)
    }

    @Test
    fun unbalancedParentheses_returnsError() {
        val res = parser.evaluateWithSteps("(12 + 5")
        assertTrue(res is ParseResult.Error)
    }

    @Test
    fun invalidCharactersAndEmptyInput_returnError() {
        assertTrue(parser.evaluateWithSteps("") is ParseResult.Error)
        assertTrue(parser.evaluateWithSteps("12 + ?") is ParseResult.Error)
    }
}