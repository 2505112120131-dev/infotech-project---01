package com.panamatrix.finance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BlackScholesTest {

    @Test
    void callAndPutPrices() {
        assertEquals(10.4506, BlackScholes.price(100, 100, 0.05, 0.2, 1, true), 1e-4);
        assertEquals(5.5735, BlackScholes.price(100, 100, 0.05, 0.2, 1, false), 1e-4);
    }
}
