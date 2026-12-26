package com.panamatrix.finance;

public record Greeks(double delta, double gamma, double vega,
                     double theta, double rho) {

    public static Greeks of(double S, double K, double r, double sigma,
                            double t, boolean isCall) {
        BlackScholes.price(S, K, r, sigma, t, isCall); // checks inputs
        if (sigma == 0 || t == 0) {
            throw new IllegalArgumentException("Volatility and time must be above zero");
        }

        double rootT = Math.sqrt(t);
        double d1 = (Math.log(S / K) + (r + sigma * sigma / 2) * t) / (sigma * rootT);
        double d2 = d1 - sigma * rootT;
        double pdf = Math.exp(-d1 * d1 / 2) / Math.sqrt(2 * Math.PI);
        double discountedK = K * Math.exp(-r * t);
        double sign = isCall ? 1 : -1;
        double nd2 = BlackScholes.cdf(sign * d2);

        return new Greeks(
                isCall ? BlackScholes.cdf(d1) : BlackScholes.cdf(d1) - 1,
                pdf / (S * sigma * rootT),
                S * pdf * rootT,
                -S * pdf * sigma / (2 * rootT) - sign * r * discountedK * nd2,
                sign * t * discountedK * nd2);
    }
}
