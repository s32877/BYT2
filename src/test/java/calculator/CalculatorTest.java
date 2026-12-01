package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private static final double DELTA = 1e-9;

    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    // basic add with two positive numbers
    @Test
    void addReturnsSumOfTwoPositiveNumbers() {
        assertEquals(5.0, calculator.add(2.0, 3.0), DELTA);
    }

    // negatives, mixed signs and zero
    @ParameterizedTest
    @CsvSource({
            "-2, -3, -5",
            "-2, 5, 3",
            "2, -5, -3",
            "7, 0, 7",
            "0, 7, 7",
            "0, 0, 0",
            "5, -5, 0"
    })
    void addHandlesNegativesAndZero(double a, double b, double expected) {
        assertEquals(expected, calculator.add(a, b), DELTA);
    }

    // 0.1 + 0.2 isn't exactly 0.3, so the delta matters here
    @Test
    void addHandlesDecimals() {
        assertEquals(0.3, calculator.add(0.1, 0.2), DELTA);
        assertEquals(4.0, calculator.add(1.5, 2.5), DELTA);
    }

    // big number, should not be cut to int
    @Test
    void addHandlesLargeValues() {
        assertEquals(10000000001.0, calculator.add(1e10, 1.0), DELTA);
    }

    // a - b, different results if the order is swapped
    @ParameterizedTest
    @CsvSource({
            "5, 3, 2",
            "3, 5, -2",
            "-3, -5, 2",
            "-3, 5, -8",
            "3, -5, 8",
            "0, 4, -4",
            "4, 0, 4",
            "4, 4, 0"
    })
    void subtractUsesCorrectArgumentOrderAndSigns(double a, double b, double expected) {
        assertEquals(expected, calculator.subtract(a, b), DELTA);
    }

    // decimals in subtract
    @Test
    void subtractHandlesDecimals() {
        assertEquals(2.0, calculator.subtract(2.5, 0.5), DELTA);
        assertEquals(0.1, calculator.subtract(0.3, 0.2), DELTA);
    }

    // all four sign combinations
    @ParameterizedTest
    @CsvSource({
            "3, 4, 12",
            "-3, 4, -12",
            "3, -4, -12",
            "-3, -4, 12"
    })
    void multiplyFollowsSignRules(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // multiplying by 0 and by 1
    @ParameterizedTest
    @CsvSource({
            "5, 0, 0",
            "0, 5, 0",
            "-5, 0, 0",
            "0, 0, 0",
            "1, 9, 9",
            "9, 1, 9"
    })
    void multiplyHandlesZeroAndOne(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // decimals in multiply
    @Test
    void multiplyHandlesDecimals() {
        assertEquals(10.0, calculator.multiply(2.5, 4), DELTA);
        assertEquals(0.25, calculator.multiply(0.5, 0.5), DELTA);
    }

    // normal division, including results that are not whole numbers
    @ParameterizedTest
    @CsvSource({
            "10, 2, 5",
            "7, 2, 3.5",
            "1, 4, 0.25",
            "1, 3, 0.3333333333333333"
    })
    void divideReturnsQuotient(double a, double b, double expected) {
        assertEquals(expected, calculator.divide(a, b), DELTA);
    }

    // 1/2 and 2/1 should be different
    @Test
    void divideUsesCorrectArgumentOrder() {
        assertEquals(0.5, calculator.divide(1, 2), DELTA);
        assertEquals(2.0, calculator.divide(2, 1), DELTA);
    }

    // signs in divide
    @ParameterizedTest
    @CsvSource({
            "-9, 3, -3",
            "9, -3, -3",
            "-9, -3, 3"
    })
    void divideFollowsSignRules(double a, double b, double expected) {
        assertEquals(expected, calculator.divide(a, b), DELTA);
    }

    // 0 / 5 is fine, only dividing by zero is a problem
    @Test
    void divideZeroNumeratorGivesZero() {
        assertEquals(0.0, calculator.divide(0, 5), DELTA);
    }

    // dividing by something below 1 makes the result bigger
    @Test
    void divideByFractionGivesLargerResult() {
        assertEquals(2.0, calculator.divide(1, 0.5), DELTA);
    }

    // dividing by zero should throw, not return Infinity (also 0 / 0)
    @Test
    void divideByZeroThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(5, 0));
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(-5, 0));
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(0, 0));
    }

    // positive exponents, odd and even exponent with a negative base
    @ParameterizedTest
    @CsvSource({
            "2, 3, 8",
            "2, 10, 1024",
            "1.5, 2, 2.25",
            "-2, 3, -8",
            "-2, 2, 4",
            "0, 5, 0",
            "1, 100, 1"
    })
    void powerWithPositiveExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // exponent 1 gives the base, exponent 0 gives 1
    @Test
    void powerWithExponentOneAndZero() {
        assertEquals(7.0, calculator.power(7, 1), DELTA);
        assertEquals(-7.0, calculator.power(-7, 1), DELTA);
        assertEquals(1.0, calculator.power(5, 0), DELTA);
        assertEquals(1.0, calculator.power(-3, 0), DELTA);
    }

    // negative exponents, e.g. 2^-2 = 0.25
    @ParameterizedTest
    @CsvSource({
            "2, -2, 0.25",
            "10, -1, 0.1",
            "-2, -1, -0.5",
            "-2, -2, 0.25",
            "4, -1, 0.25"
    })
    void powerWithNegativeExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // 0 to a negative power is 1/0, so it should throw
    @Test
    void powerZeroToNegativeExponentThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.power(0, -1));
        assertThrows(IllegalArgumentException.class, () -> calculator.power(0, -3));
    }

    // normal roots, 0, and a number below 1
    @ParameterizedTest
    @CsvSource({
            "16, 4",
            "1, 1",
            "2, 1.4142135623730951",
            "0, 0",
            "0.25, 0.5",
            "144, 12"
    })
    void sqrtReturnsSquareRoot(double x, double expected) {
        assertEquals(expected, calculator.sqrt(x), DELTA);
    }

    // negative input has no real root
    @Test
    void sqrtOfNegativeNumberThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-4));
        assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-1));
    }

    // -0.0001 is just below zero
    @Test
    void sqrtOfSmallNegativeNumberThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-0.0001));
    }

    // 0! and 1! are both 1, plus a few small and normal values
    @ParameterizedTest
    @CsvSource({
            "0, 1",
            "1, 1",
            "2, 2",
            "3, 6",
            "5, 120",
            "10, 3628800"
    })
    void factorialReturnsCorrectValue(int n, long expected) {
        assertEquals(expected, calculator.factorial(n));
    }

    // 20! is the biggest one that still fits in a long
    @Test
    void factorialOfTwentyFitsInLong() {
        assertEquals(2432902008176640000L, calculator.factorial(20));
    }

    // 21! doesn't fit in a long anymore
    @Test
    void factorialOfTwentyOneThrowsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> calculator.factorial(21));
    }

    // large n, in case it overflows instead of throwing
    @Test
    void factorialOfVeryLargeNumberThrowsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> calculator.factorial(25));
        assertThrows(ArithmeticException.class, () -> calculator.factorial(66));
        assertThrows(ArithmeticException.class, () -> calculator.factorial(100));
    }

    // factorial of a negative number doesn't exist
    @Test
    void factorialOfNegativeNumberThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.factorial(-1));
        assertThrows(IllegalArgumentException.class, () -> calculator.factorial(-5));
    }
}