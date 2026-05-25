package io.mitochondria.ex1;

public class Task3 {
    private static final double EPS = 1e-10;

    public static Result computeOriginal() {
        double sum = 0.0;
        int n = 1;

        while (true) {

            double term = 1.0 / (n * n + 1.0);

            if (term < EPS)
                break;

            sum += term;
            n++;
        }

        return new Result(sum, n - 1);
    }

    public static Result computeTransformed() {
        double sum = 0.0;
        int n = 1;

        while (true) {

            double term = 1.0 / (Math.pow(n, 4) * (n * n + 1.0));

            if (term < EPS)
                break;

            sum += term;
            n++;
        }

        double constantPart =
            Math.PI * Math.PI / 6.0
                - Math.pow(Math.PI, 4) / 90.0;

        sum += constantPart;

        return new Result(sum, n - 1);
    }

    static class Result {
        double value;
        int terms;

        Result(double value, int terms) {
            this.value = value;
            this.terms = terms;
        }
    }

    public static void main(String[] args) {

        System.out.println("Original series:");
        Result original = computeOriginal();
        System.out.println("Sum approximately = " + original.value);
        System.out.println("Terms used = " + original.terms);
        System.out.println();

        System.out.println("Transformed series:");
        Result transformed = computeTransformed();
        System.out.println("Sum approximately = " + transformed.value);
        System.out.println("Terms used = " + transformed.terms);
    }
}