package io.mitochondria.ex1;

import org.apache.commons.math3.special.Erf;
import org.apache.commons.math3.util.Pair;

public class Task1 {
    public static Pair<Double, Integer> errorFunction(double x) {
        double result = 0.0;
        double newElement = 0.0;
        double multiplier = 2.0 / Math.sqrt(Math.PI);
        int n = 0;

        while (true) {
            newElement = Math.pow(-1, n) * Math.pow(x, 2 * n + 1) / (factorial(n) * 2 * n + 1);
            double newResult = result + newElement;

            if (result == newResult) {
                break;
            }

            result = newResult;
            n++;
        }

        return Pair.create(multiplier * result, n);
    }

    public static double factorial(int n) {
        double result = 1.0;

        for (int i = 2; i <= n; i++) {
            result *= i;
        }

        return result;
    }

    public static void main(String[] args) {
        double[] xValues = {0.1, 0.8, 1.5, 2.1, 3.2};

        for (double xValue : xValues) {
            Pair<Double, Integer> result = errorFunction(xValue);
            double exactResult = Erf.erf(xValue);

            System.out.println("x = " + xValue + "\t\t" + "result = " + result.getKey() + "\t\t" + "exact result = " + exactResult + "last number = " + "\t\t" + "difference = " + Math.abs(exactResult - result.getKey()) + "\t\t" + "last element number = " + result.getValue());
        }
    }
}