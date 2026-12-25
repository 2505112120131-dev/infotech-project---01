
package com.panamatrix.vector;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorMathTest {

    @Test
    void testVectorAddition() {

        float[] a = {10, 20, 30, 40};
        float[] b = {1, 2, 3, 4};

        float[] expected = {11, 22, 33, 44};

        float[] actual = VectorMath.add(a, b);

        assertArrayEquals(expected, actual);
    }

    @Test
    void testDifferentArrayLengths() {

        float[] a = {10, 20, 30};
        float[] b = {1, 2};

        assertThrows(
                IllegalArgumentException.class,
                () -> VectorMath.add(a, b)
        );
    }

@Test
void testLargeArrayAddition() {

    float[] a = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
    float[] b = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};

    float[] expected = {11, 22, 33, 44, 55, 66, 77, 88, 99, 110};

    float[] actual = VectorMath.add(a, b);

    assertArrayEquals(expected, actual);
}

@Test
void testNegativeNumberAddition() {

    float[] a = {-10, -20, 30, 40};
    float[] b = {5, 10, -10, -20};

    float[] expected = {-5, -10, 20, 20};

    float[] actual = VectorMath.add(a, b);

    assertArrayEquals(expected, actual);
}

@Test
void testVectorSubtraction() {

    float[] a = {10, 20, 30, 40};
    float[] b = {1, 2, 3, 4};

    float[] expected = {9, 18, 27, 36};

    float[] actual = VectorMath.subtract(a, b);

    assertArrayEquals(expected, actual);
}

@Test
void testVectorMultiplication() {

    float[] a = {2, 3, 4, 5};
    float[] b = {5, 4, 3, 2};

    float[] expected = {10, 12, 12, 10};

    float[] actual = VectorMath.multiply(a, b);

    assertArrayEquals(expected, actual);
}

@Test
void testVectorDivision() {

    float[] a = {10, 20, 30, 40};
    float[] b = {2, 4, 5, 8};

    float[] expected = {5, 5, 6, 5};

    float[] actual = VectorMath.divide(a, b);

    assertArrayEquals(expected, actual);
}

@Test
void testDivisionWithZero() {

    float[] a = {10, 0};
    float[] b = {0, 0};

    float[] actual = VectorMath.divide(a, b);

    assertEquals(Float.POSITIVE_INFINITY, actual[0]);
    assertTrue(Float.isNaN(actual[1]));
}

@Test
void testVectorSquareRoot() {

    float[] input = {4, 9, 16, 25};

    float[] expected = {2, 3, 4, 5};

    float[] actual = VectorMath.sqrt(input);

    assertArrayEquals(expected, actual);
}

@Test
void testEmptyArrayAddition() {

    float[] a = {};
    float[] b = {};

    float[] actual = VectorMath.add(a, b);

    assertArrayEquals(new float[]{}, actual);
}


@Test
void testSingleElementAddition() {

    float[] a = {15};
    float[] b = {5};

    float[] expected = {20};

    float[] actual = VectorMath.add(a, b);

    assertArrayEquals(expected, actual);
}

@Test
void testSquareRootOfNegativeNumber() {

    float[] input = {-4};

    float[] actual = VectorMath.sqrt(input);

    assertTrue(Float.isNaN(actual[0]));
}

@Test
void testNineElementAddition() {
    float[] a = {1, 2, 3, 4, 5, 6, 7, 8, 9};
    float[] b = {1, 1, 1, 1, 1, 1, 1, 1, 1};

    assertArrayEquals(
        new float[]{2, 3, 4, 5, 6, 7, 8, 9, 10},
        VectorMath.add(a, b)
    );
}

@Test
void testNineElementSubtraction() {
    float[] a = {10, 20, 30, 40, 50, 60, 70, 80, 90};
    float[] b = {1, 2, 3, 4, 5, 6, 7, 8, 9};

    assertArrayEquals(
        new float[]{9, 18, 27, 36, 45, 54, 63, 72, 81},
        VectorMath.subtract(a, b)
    );
}

@Test
void testNineElementMultiplication() {
    float[] a = {1, 2, 3, 4, 5, 6, 7, 8, 9};
    float[] b = {2, 2, 2, 2, 2, 2, 2, 2, 2};

    assertArrayEquals(
        new float[]{2, 4, 6, 8, 10, 12, 14, 16, 18},
        VectorMath.multiply(a, b)
    );
}

@Test
void testNineElementDivision() {
    float[] a = {10, 20, 30, 40, 50, 60, 70, 80, 90};
    float[] b = {2, 2, 2, 2, 2, 2, 2, 2, 2};

    assertArrayEquals(
        new float[]{5, 10, 15, 20, 25, 30, 35, 40, 45},
        VectorMath.divide(a, b)
    );
}

@Test
void testSquareRootWithNineElements() {
    float[] input = {1, 4, 9, 16, 25, 36, 49, 64, 81};

    assertArrayEquals(
        new float[]{1, 2, 3, 4, 5, 6, 7, 8, 9},
        VectorMath.sqrt(input)
    );
}

@Test
void testMismatchedLengthsForSubtraction() {
    assertThrows(
        IllegalArgumentException.class,
        () -> VectorMath.subtract(
            new float[]{1, 2},
            new float[]{1}
        )
    );
}

@Test
void testMismatchedLengthsForMultiplication() {
    assertThrows(
        IllegalArgumentException.class,
        () -> VectorMath.multiply(
            new float[]{1, 2},
            new float[]{1}
        )
    );
}

@Test
void testMismatchedLengthsForDivision() {
    assertThrows(
        IllegalArgumentException.class,
        () -> VectorMath.divide(
            new float[]{1, 2},
            new float[]{1}
        )
    );
}

}
