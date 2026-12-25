
package com.panamatrix.vector;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;

public class VectorMath {

    // Defines the size of the vector operation
    private static final VectorSpecies<Float> SPECIES =
            FloatVector.SPECIES_256;

    // Adds two arrays using SIMD
    public static float[] add(float[] a, float[] b) {

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "Both arrays must have the same length"
            );
        }

        float[] result = new float[a.length];

        int i = 0;

        // Process multiple values together
        for (; i < SPECIES.loopBound(a.length); i += SPECIES.length()) {

            FloatVector va = FloatVector.fromArray(SPECIES, a, i);
            FloatVector vb = FloatVector.fromArray(SPECIES, b, i);

            FloatVector vr = va.add(vb);

            vr.intoArray(result, i);
        }

        // Process remaining values
        for (; i < a.length; i++) {
            result[i] = a[i] + b[i];
        }

        return result;
    }

public static float[] subtract(float[] a, float[] b) {

    if (a.length != b.length) {
        throw new IllegalArgumentException(
                "Both arrays must have the same length"
        );
    }

    float[] result = new float[a.length];

    int i = 0;

    for (; i < SPECIES.loopBound(a.length); i += SPECIES.length()) {

        FloatVector va = FloatVector.fromArray(SPECIES, a, i);
        FloatVector vb = FloatVector.fromArray(SPECIES, b, i);

        FloatVector vr = va.sub(vb);

        vr.intoArray(result, i);
    }

    for (; i < a.length; i++) {
        result[i] = a[i] - b[i];
    }

    return result;
}

public static float[] multiply(float[] a, float[] b) {

    if (a.length != b.length) {
        throw new IllegalArgumentException(
                "Both arrays must have the same length"
        );
    }

    float[] result = new float[a.length];

    int i = 0;

    for (; i < SPECIES.loopBound(a.length); i += SPECIES.length()) {

        FloatVector va = FloatVector.fromArray(SPECIES, a, i);
        FloatVector vb = FloatVector.fromArray(SPECIES, b, i);

        FloatVector vr = va.mul(vb);

        vr.intoArray(result, i);
    }

    for (; i < a.length; i++) {
        result[i] = a[i] * b[i];
    }

    return result;
}

public static float[] divide(float[] a, float[] b) {

    if (a.length != b.length) {
        throw new IllegalArgumentException(
                "Both arrays must have the same length"
        );
    }

    float[] result = new float[a.length];

    int i = 0;

    for (; i < SPECIES.loopBound(a.length); i += SPECIES.length()) {

        FloatVector va = FloatVector.fromArray(SPECIES, a, i);
        FloatVector vb = FloatVector.fromArray(SPECIES, b, i);

        FloatVector vr = va.div(vb);

        vr.intoArray(result, i);
    }

    for (; i < a.length; i++) {
        result[i] = a[i] / b[i];
    }

    return result;
}

public static float[] sqrt(float[] a) {

    float[] result = new float[a.length];

    int i = 0;

    for (; i < SPECIES.loopBound(a.length); i += SPECIES.length()) {

        FloatVector va = FloatVector.fromArray(SPECIES, a, i);

        FloatVector vr = va.sqrt();

        vr.intoArray(result, i);
    }

    for (; i < a.length; i++) {
        result[i] = (float) Math.sqrt(a[i]);
    }

    return result;
}
    


}
