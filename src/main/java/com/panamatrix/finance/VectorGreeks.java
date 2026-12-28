package com.panamatrix.finance;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorMask;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

public class VectorGreeks {

    private static final VectorSpecies<Float> SPECIES = FloatVector.SPECIES_256;

    public static PortfolioPricer.Result priceAll(PortfolioPricer.Portfolio p) {
        int n = p.spot().length;
        var out = new PortfolioPricer.Result(new float[n], new float[n],
                new float[n], new float[n], new float[n]);
        int i = 0;

        // 8 options at a time
        for (; i < SPECIES.loopBound(n); i += SPECIES.length()) {
            FloatVector s = FloatVector.fromArray(SPECIES, p.spot(), i);
            FloatVector k = FloatVector.fromArray(SPECIES, p.strike(), i);
            FloatVector r = FloatVector.fromArray(SPECIES, p.rate(), i);
            FloatVector v = FloatVector.fromArray(SPECIES, p.volatility(), i);
            FloatVector t = FloatVector.fromArray(SPECIES, p.time(), i);
            VectorMask<Float> call = VectorMask.fromArray(SPECIES, p.isCall(), i);

            if (!s.compare(VectorOperators.GT, 0f)
                    .and(k.compare(VectorOperators.GT, 0f))
                    .and(v.compare(VectorOperators.GT, 0f))
                    .and(t.compare(VectorOperators.GT, 0f))
                    .allTrue()) {
                throw new IllegalArgumentException("Invalid input near option " + i);
            }

            FloatVector rootT = t.sqrt();
            FloatVector volRootT = v.mul(rootT);
            FloatVector d1 = s.div(k).lanewise(VectorOperators.LOG)
                    .add(r.add(v.mul(v).mul(0.5f)).mul(t))
                    .div(volRootT);
            FloatVector d2 = d1.sub(volRootT);
            FloatVector discountedK = k.mul(r.mul(t).neg().lanewise(VectorOperators.EXP));

            // +1 for a call, -1 for a put
            FloatVector sign = FloatVector.broadcast(SPECIES, -1f).blend(1f, call);
            FloatVector nd1 = cdf(d1.mul(sign));
            FloatVector nd2 = cdf(d2.mul(sign));
            FloatVector pdf = pdf(d1);

            FloatVector price = sign.mul(s.mul(nd1).sub(discountedK.mul(nd2)));
            FloatVector delta = sign.mul(nd1);
            FloatVector gamma = pdf.div(s.mul(volRootT));
            FloatVector vega = s.mul(pdf).mul(rootT);
            FloatVector theta = s.mul(pdf).mul(v).div(rootT.mul(2f)).neg()
                    .sub(sign.mul(r).mul(discountedK).mul(nd2));

            price.intoArray(out.price(), i);
            delta.intoArray(out.delta(), i);
            gamma.intoArray(out.gamma(), i);
            vega.intoArray(out.vega(), i);
            theta.intoArray(out.theta(), i);
        }

        // Leftover options (fewer than 8), one at a time
        for (; i < n; i++) {
            Greeks g = Greeks.of(p.spot()[i], p.strike()[i], p.rate()[i],
                    p.volatility()[i], p.time()[i], p.isCall()[i]);
            out.price()[i] = (float) BlackScholes.price(p.spot()[i], p.strike()[i],
                    p.rate()[i], p.volatility()[i], p.time()[i], p.isCall()[i]);
            out.delta()[i] = (float) g.delta();
            out.gamma()[i] = (float) g.gamma();
            out.vega()[i] = (float) g.vega();
            out.theta()[i] = (float) g.theta();
        }
        return out;
    }

    private static FloatVector pdf(FloatVector x) {
        return x.mul(x).mul(-0.5f).lanewise(VectorOperators.EXP).mul(0.39894228f);
    }

    private static FloatVector cdf(FloatVector x) {
        FloatVector one = FloatVector.broadcast(SPECIES, 1f);
        FloatVector k = one.div(x.abs().mul(0.2316419f).add(1f));
        FloatVector poly = k.mul(1.330274429f).add(-1.821255978f)
                .mul(k).add(1.781477937f)
                .mul(k).add(-0.356563782f)
                .mul(k).add(0.319381530f)
                .mul(k);
        FloatVector tail = pdf(x).mul(poly);
        return one.sub(tail).blend(tail, x.compare(VectorOperators.LT, 0f));
    }

    // Same work as the SIMD version, one option at a time (fair comparison)
    private static void scalarSameWork(PortfolioPricer.Portfolio p,
                                       PortfolioPricer.Result out) {
        for (int i = 0; i < p.spot().length; i++) {
            double s = p.spot()[i], k = p.strike()[i], r = p.rate()[i];
            double v = p.volatility()[i], t = p.time()[i];
            double sign = p.isCall()[i] ? 1 : -1;
            double rootT = Math.sqrt(t);
            double d1 = (Math.log(s / k) + (r + v * v / 2) * t) / (v * rootT);
            double d2 = d1 - v * rootT;
            double dk = k * Math.exp(-r * t);
            double nd1 = BlackScholes.cdf(sign * d1);
            double nd2 = BlackScholes.cdf(sign * d2);
            double pdf = Math.exp(-d1 * d1 / 2) / Math.sqrt(2 * Math.PI);
            out.price()[i] = (float) (sign * (s * nd1 - dk * nd2));
            out.delta()[i] = (float) (sign * nd1);
            out.gamma()[i] = (float) (pdf / (s * v * rootT));
            out.vega()[i] = (float) (s * pdf * rootT);
            out.theta()[i] = (float) (-s * pdf * v / (2 * rootT) - sign * r * dk * nd2);
        }
    }

    public static void main(String[] args) {
        var portfolio = PortfolioPricer.randomPortfolio(100_000, 42);
        var out = priceAll(portfolio);
        double scalar = medianMillis(() -> scalarSameWork(portfolio, out));
        double vector = medianMillis(() -> priceAll(portfolio));
        System.out.printf("Scalar : %.2f ms%n", scalar);
        System.out.printf("SIMD   : %.2f ms%n", vector);
        System.out.printf("Speedup: %.2fx%n", scalar / vector);
    }

    private static double medianMillis(Runnable task) {
        for (int i = 0; i < 100; i++) {
            task.run(); // warm-up
        }
        double[] millis = new double[21];
        for (int i = 0; i < millis.length; i++) {
            long start = System.nanoTime();
            task.run();
            millis[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        java.util.Arrays.sort(millis);
        return millis[10];
    }
}
