package com.panamatrix.finance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class VectorGreeksTest {

    @Test
    void matchesScalarResults() {
        // 1003 is not a multiple of 8, so leftover options are tested too
        var portfolio = PortfolioPricer.randomPortfolio(1003, 42);
        var scalar = PortfolioPricer.priceAll(portfolio);
        var simd = VectorGreeks.priceAll(portfolio);

        assertArrayEquals(scalar.price(), simd.price(), 0.01f);
        assertArrayEquals(scalar.delta(), simd.delta(), 0.001f);
        assertArrayEquals(scalar.gamma(), simd.gamma(), 0.001f);
        assertArrayEquals(scalar.vega(), simd.vega(), 0.01f);
        assertArrayEquals(scalar.theta(), simd.theta(), 0.01f);
    }
}
