package com.panamatrix.finance;

import java.util.Random;

public class PortfolioPricer {

    public record Portfolio(float[] spot, float[] strike, float[] rate,
                            float[] volatility, float[] time, boolean[] isCall) {
    }

    public record Result(float[] price, float[] delta, float[] gamma,
                         float[] vega, float[] theta) {
    }

    public static Portfolio randomPortfolio(int n, long seed) {
        Random random = new Random(seed);
        Portfolio p = new Portfolio(new float[n], new float[n], new float[n],
                new float[n], new float[n], new boolean[n]);
        for (int i = 0; i < n; i++) {
            p.spot()[i] = random.nextFloat(50, 150);
            p.strike()[i] = random.nextFloat(50, 150);
            p.rate()[i] = 0.05f;
            p.volatility()[i] = random.nextFloat(0.1f, 0.5f);
            p.time()[i] = random.nextFloat(0.1f, 2);
            p.isCall()[i] = random.nextBoolean();
        }
        return p;
    }

    public static Result priceAll(Portfolio p) {
        int n = p.spot().length;
        Result result = new Result(new float[n], new float[n], new float[n],
                new float[n], new float[n]);
        for (int i = 0; i < n; i++) {
            double s = p.spot()[i];
            double k = p.strike()[i];
            double r = p.rate()[i];
            double v = p.volatility()[i];
            double t = p.time()[i];
            boolean call = p.isCall()[i];
            Greeks g = Greeks.of(s, k, r, v, t, call);
            result.price()[i] = (float) BlackScholes.price(s, k, r, v, t, call);
            result.delta()[i] = (float) g.delta();
            result.gamma()[i] = (float) g.gamma();
            result.vega()[i] = (float) g.vega();
            result.theta()[i] = (float) g.theta();
        }
        return result;
    }

    public static void main(String[] args) {
        Portfolio portfolio = randomPortfolio(100_000, 42);
        long start = System.nanoTime();
        Result result = priceAll(portfolio);
        double millis = (System.nanoTime() - start) / 1_000_000.0;
        System.out.println("Options priced: " + result.price().length);
        System.out.println("Time (ms): " + millis);
    }
}
