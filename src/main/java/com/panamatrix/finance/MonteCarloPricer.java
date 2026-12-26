package com.panamatrix.finance;

import java.util.Random;

public class MonteCarloPricer {

    public static float[] randomNormals(int count, long seed) {
        Random random = new Random(seed);
        float[] values = new float[count];
        for (int i = 0; i < count; i++) {
            values[i] = (float) random.nextGaussian();
        }
        return values;
    }

    public static double price(double S, double K, double r, double sigma,
                               double t, boolean isCall, float[] normals) {
        BlackScholes.price(S, K, r, sigma, t, isCall); // checks inputs
        if (normals.length == 0) {
            throw new IllegalArgumentException("Need at least one simulation");
        }

        float drift = (float) ((r - sigma * sigma / 2) * t);
        float volatility = (float) (sigma * Math.sqrt(t));
        double total = 0;

        for (float z : normals) {
            float finalPrice = (float) S * (float) Math.exp(drift + volatility * z);
            float profit = isCall ? finalPrice - (float) K : (float) K - finalPrice;
            total += Math.max(profit, 0);
        }
        return Math.exp(-r * t) * total / normals.length;
    }

    public static void main(String[] args) {
        float[] normals = randomNormals(1_000_000, 42);
        long start = System.nanoTime();
        double result = price(100, 100, 0.05, 0.2, 1, true, normals);
        double millis = (System.nanoTime() - start) / 1_000_000.0;
        System.out.println("Price: " + result);
        System.out.println("Time (ms): " + millis);
    }
}
