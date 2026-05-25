package io.mitochondria.ex1;

public class Task2 {
    private static final double EPS = 3e-8;

    public static boolean checkFirstSeries(double x) {
        for (int k = 100_000; k <= 1_000_000; k += 100_000) {

            double k3 = (double) k * k * k;

            double a = 1.0 / Math.sqrt(k3 + x);
            double reference = 1.0 / Math.pow(k, 1.5);

            double ratio = a / reference;

            if (Math.abs(ratio - 1.0) > 1e-6) {
                return false;
            }
        }

        return true;
    }

    public static boolean checkSecondSeries(double x) {
        for (int k = 100_000; k <= 1_000_000; k += 100_000) {

            double k3 = (double) k * k * k;

            double a = 1.0 / Math.sqrt(k3 - x);
            double reference = 1.0 / Math.pow(k, 1.5);

            double ratio = a / reference;

            if (Math.abs(ratio - 1.0) > 1e-6) {
                return false;
            }
        }

        return true;
    }

    public static int findNFirstSeries(double x) {
        final double EPS = 3e-8;

        int N = 1;

        while (true) {

            double remainderEstimate = tailFirst(N, x);

            if (remainderEstimate < EPS)
                return N;

            N++;
        }
    }

    private static double tailFirst(int N, double x) {
        double sum = 0.0;
        double step = 1.0;

        for (double t = N; t < N + 1_000_000; t += step) {
            sum += 1.0 / Math.sqrt(t * t * t + x);
        }

        return sum * step;
    }

    public static int findNSecondSeries(double x) {

        final double EPS = 3e-8;

        int N = 2;

        while (true) {

            double remainderEstimate = tailSecond(N, x);

            if (remainderEstimate < EPS)
                return N;

            N++;
        }
    }

    private static double tailSecond(int N, double x) {

        double sum = 0.0;
        double step = 1.0;

        for (double t = N; t < N + 1_000_000; t += step) {
            sum += 1.0 / Math.sqrt(t * t * t - x);
        }

        return sum * step;
    }

    public static long findNFast() {

        final double EPS = 3e-8;

        double value = 2.0 / EPS;

        long N = (long) Math.ceil(value * value);

        return N;
    }

    public static double estimateTimeSeconds(long N) {

        double microsecondsPerTerm = 500.0;

        double totalMicroseconds = N * microsecondsPerTerm;

        return totalMicroseconds / 1_000_000.0;
    }

    public static double acceleratedTerm(int k, double x) {

        double k3 = (double) k * k * k;

        double a = Math.sqrt(k3 + x);
        double b = Math.sqrt(k3 - x);

        return -2.0 * x / (a * b * (a + b));
    }

    public static int findNAccelerated(double x) {

        final double EPS = 3e-8;

        int k = 1;

        while (true) {

            double term = acceleratedTerm(k, x);

            if (Math.abs(term) < EPS)
                return k - 1;

            k++;
        }
    }

    public static double computeS(double x) {

        double sum = 0.0;
        int k = 1;

        while (true) {

            double term = acceleratedTerm(k, x);

            if (Math.abs(term) < EPS)
                break;

            sum += term;
            k++;
        }

        System.out.println("S(x) approximately = " + sum);
        System.out.println("Terms used = " + (k - 1));
        System.out.println();

        return sum;
    }

    public static void main(String[] args) {
        double x = 0.5;

        System.out.println("A)");
        System.out.println("Does the first series Convergence: " + checkFirstSeries(x));
        System.out.println("Does the second series Convergence: " + checkSecondSeries(x));

        System.out.println("B)");
        // TOO LONG
        // System.out.println("The first series: " +  findNFirstSeries(x));
        // System.out.println("The second series: " +  findNSecondSeries(x));
        System.out.println("N = " + findNFast());

        System.out.println("C)");
        System.out.println("Duration: " + estimateTimeSeconds(findNFast()));

        System.out.println("D,E)");

        computeS(0.5);
        computeS(0.99999999);
    }
}