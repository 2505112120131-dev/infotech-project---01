package com.panamatrix.finance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PortfolioPricerTest {

    @Test
    void matchesSingleOptionPricing() {
        var p = PortfolioPricer.randomPortfolio(1000, 42);
        var result = PortfolioPricer.priceAll(p);
        for (int i = 0; i < 1000; i++) {
            double expected = BlackScholes.price(p.spot()[i], p.strike()[i],
                    p.rate()[i], p.volatility()[i], p.time()[i], p.isCall()[i]);
            assertEquals(expected, result.price()[i], 1e-3);
        }
    }
}
