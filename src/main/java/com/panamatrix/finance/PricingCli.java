package com.panamatrix.finance;

import java.util.Arrays;

public class PricingCli {

    public static void main(String[] args) {
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 100_000;
        if (count <= 0) {
            System.out.println("Number of options must be above zero");
            return;
        }

        var portfolio = PortfolioPricer.randomPortfolio(count, 42);

        // Warm-up: Java gets faster after running the code a few times
        for (int i = 0; i < 100; i++) {
            VectorGreeks.priceAll(portfolio);
        }

        double[] millis = new double[20];
        for (int i = 0; i < millis.length; i++) {
            long start = System.nanoTime();
            VectorGreeks.priceAll(portfolio);
            millis[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        Arrays.sort(millis);
        double median = (millis[9] + millis[10]) / 2;

        System.out.println("===== PanamaMatrix Pricing Report (SIMD) =====");
        System.out.printf("Options priced : %,d%n", count);
        System.out.printf("Best latency   : %.2f ms%n", millis[0]);
        System.out.printf("Median latency : %.2f ms%n", median);
        System.out.printf("Worst latency  : %.2f ms%n", millis[19]);
        System.out.printf("Throughput     : %,.0f options/sec%n", count / (median / 1000));
    }
}