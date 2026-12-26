package com.panamatrix.finance;

public class BlackScholes {

    // Chance that a standard normal value is below x
    static double cdf(double x) {
        double k = 1 / (1 + 0.2316419 * Math.abs(x));
        double poly = k * (0.319381530 + k * (-0.356563782
                + k * (1.781477937 + k * (-1.821255978 + k * 1.330274429))));
        double pdf = Math.exp(-x * x / 2) / Math.sqrt(2 * Math.PI);
        double result = 1 - pdf * poly;
        return x >= 0 ? result : 1 - result;
    }

    public static double price(double S, double K, double r, double sigma,
                               double t, boolean isCall) {
        double d1 = (Math.log(S / K) + (r + sigma * sigma / 2) * t)
                / (sigma * Math.sqrt(t));
        double d2 = d1 - sigma * Math.sqrt(t);
        double discountedK = K * Math.exp(-r * t);
        return isCall
                ? S * cdf(d1) - discountedK * cdf(d2)
                : discountedK * cdf(-d2) - S * cdf(-d1);
    }

    public static void main(String[] args) {
        System.out.println(price(100, 100, 0.05, 0.2, 1, true));
        System.out.println(price(100, 100, 0.05, 0.2, 1, false));
    }
}
