package com.panamatrix.finance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MonteCarloPricerTest {

    @Test
    void closeToBlackScholes() {
        float[] normals = MonteCarloPricer.randomNormals(1_000_000, 42);
        double result = MonteCarloPricer.price(100, 100, 0.05, 0.2, 1, true, normals);
        assertEquals(10.4506, result, 0.1);
    }
}
