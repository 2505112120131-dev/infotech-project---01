package com.panamatrix.finance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GreeksTest {

    @Test
    void callGreeks() {
        Greeks g = Greeks.of(100, 100, 0.05, 0.2, 1, true);
        assertEquals(0.6368, g.delta(), 1e-3);
        assertEquals(0.0188, g.gamma(), 1e-3);
        assertEquals(37.524, g.vega(), 1e-3);
        assertEquals(-6.414, g.theta(), 1e-3);
        assertEquals(53.232, g.rho(), 1e-3);
    }

    @Test
    void putGreeks() {
        Greeks g = Greeks.of(100, 100, 0.05, 0.2, 1, false);
        assertEquals(-0.3632, g.delta(), 1e-3);
        assertEquals(-1.658, g.theta(), 1e-3);
        assertEquals(-41.890, g.rho(), 1e-3);
    }
}
