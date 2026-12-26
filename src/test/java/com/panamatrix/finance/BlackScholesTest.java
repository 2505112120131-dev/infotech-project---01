package com.panamatrix.finance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlackScholesTest {

    private static double call(double S, double sigma, double t) {
        return BlackScholes.price(S, 100, 0.05, sigma, t, true);
    }

    private static double put(double S, double sigma, double t) {
        return BlackScholes.price(S, 100, 0.05, sigma, t, false);
    }

    @Test
    void knownPrices() {
        assertEquals(10.4506, call(100, 0.2, 1), 1e-4);
        assertEquals(5.5735, put(100, 0.2, 1), 1e-4);
    }

    @Test
    void putCallParity() {
        double expected = 100 - 100 * Math.exp(-0.05);
        assertEquals(expected, call(100, 0.2, 1) - put(100, 0.2, 1), 1e-9);
    }

    @Test
    void zeroVolatility() {
        assertEquals(100 - 100 * Math.exp(-0.05), call(100, 0, 1), 1e-9);
        assertEquals(0, put(100, 0, 1), 1e-9);
    }

    @Test
    void zeroTimeToExpiry() {
        assertEquals(10, call(110, 0.2, 0), 1e-9);
        assertEquals(10, put(90, 0.2, 0), 1e-9);
    }

    @Test
    void negativeStockPrice() {
        assertThrows(IllegalArgumentException.class, () -> call(-100, 0.2, 1));
    }

    @Test
    void negativeVolatility() {
        assertThrows(IllegalArgumentException.class, () -> call(100, -0.2, 1));
    }

    @Test
    void otherInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> call(100, 0.2, -1));
        assertThrows(IllegalArgumentException.class, () -> call(Double.NaN, 0.2, 1));
    }
}
