
package com.panamatrix.benchmark;

import com.panamatrix.vector.VectorMath;

public class VectorBenchmark {

    // Keeps calculated results from being discarded
    private static volatile float[] resultSink;

    // Normal Java addition
    public static float[] scalarAdd(float[] a, float[] b) {

        float[] result = new float[a.length];

        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + b[i];
        }

        return result;
    }

    // Measure Scalar execution time
    public static long measureScalar(
            float[] a, float[] b, int iterations) {

        long start = System.nanoTime();

        for (int i = 0; i < iterations; i++) {
            resultSink = scalarAdd(a, b);
        }

        long end = System.nanoTime();

        return (end - start) / iterations;
    }

    // Measure SIMD execution time
    public static long measureSIMD(
            float[] a, float[] b, int iterations) {

        long start = System.nanoTime();

        for (int i = 0; i < iterations; i++) {
            resultSink = VectorMath.add(a, b);
        }

        long end = System.nanoTime();

        return (end - start) / iterations;
    }

    public static void main(String[] args) {

        int[] sizes = {1000, 10000, 100000, 1000000};

        int[] warmups = {500, 100, 20, 3};
        int[] iterations = {2000, 500, 50, 5};

        System.out.println("SCALAR VS SIMD PERFORMANCE");
        System.out.println("Average execution time per operation");
        System.out.println("========================================");

        for (int index = 0; index < sizes.length; index++) {

            int size = sizes[index];

            float[] a = new float[size];
            float[] b = new float[size];

            for (int i = 0; i < size; i++) {
                a[i] = i + 1;
                b[i] = i + 2;
            }

            // Warm up both implementations
            measureScalar(a, b, warmups[index]);
            measureSIMD(a, b, warmups[index]);

            // Measure both implementations
            long scalarTime =
                    measureScalar(a, b, iterations[index]);

            long simdTime =
                    measureSIMD(a, b, iterations[index]);

            System.out.println("\nArray size: " + size);
            System.out.println("Scalar: " + scalarTime + " ns");
            System.out.println("SIMD:   " + simdTime + " ns");

            if (scalarTime > simdTime) {
                System.out.println("SIMD is faster in this measurement.");
            } else if (scalarTime < simdTime) {
                System.out.println("Scalar is faster in this measurement.");
            } else {
                System.out.println("Both have equal measured time.");
            }

            System.out.println("----------------------------------------");
        }

        System.out.println("\nBenchmark completed.");
    }
}
