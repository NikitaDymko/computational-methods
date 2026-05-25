package io.mitochondria.ex3;

import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.special.Erf;

public class Task1 {
    static double norm(double[][] A) {
        int n = A.length;
        double max = 0;

        for (int j = 0; j < n; j++) {
            double sum = 0;

            for (int i = 0; i < n; i++) {
                sum += Math.abs(A[i][j]);
            }

            max = Math.max(max, sum);
        }

        return max;
    }

    static double cond(double[][] A) {
        RealMatrix m = new Array2DRowRealMatrix(A);
        double[][] invData = new LUDecomposition(m).getSolver().getInverse().getData();

        return norm(A) * norm(invData);
    }

    static double residual(double[][] A, double[] x, double[] b) {
        int n = A.length;
        double res = 0;

        for (int i = 0; i < n; i++) {
            double row = 0;

            for (int j = 0; j < n; j++) {
                row += A[i][j] * x[j];
            }

            res += Math.abs(row - b[i]);
        }

        return res;
    }

    public static void main(String[] args) {
        double e1 = Erf.erf(0.80);
        double e2 = Erf.erf(0.90);
        double e3 = Erf.erf(1.10);

        double[][] A1 = {
            {1.00, 0.80, 0.64},
            {1.00, 0.90, 0.81},
            {1.00, 1.10, 1.21}
        };
        double[] b1 = {e1, e2, e3};

        RealMatrix m1 = new Array2DRowRealMatrix(A1);
        RealVector bv1 = new ArrayRealVector(b1);
        double[] x = new LUDecomposition(m1).getSolver().solve(bv1).toArray();

        System.out.printf("x1 = %.10f%n", x[0]);
        System.out.printf("x2 = %.10f%n", x[1]);
        System.out.printf("x3 = %.10f%n", x[2]);
        System.out.printf("cond(A) = %.6f%n", cond(A1));
        System.out.printf("Residual = %.2e%n", residual(A1, x, b1));

        double sum = x[0] + x[1] + x[2];
        double erf1 = Erf.erf(1.0);
        System.out.printf("%nx1+x2+x3 = %.10f%n", sum);
        System.out.printf("erf(1.0)  = %.10f%n", erf1);

        double[][] A2 = {
            {0.1, 0.2, 0.3},
            {0.4, 0.5, 0.6},
            {0.7, 0.8, 0.9}
        };
        double[] b2 = {0.1, 0.3, 0.5};

        RealMatrix m2 = new Array2DRowRealMatrix(A2);
        double det = new LUDecomposition(m2).getDeterminant();

        System.out.printf("det(A) = %.2e%n", det);

        // Параметрически:
        // x1 = 1/3 + t
        // x2 = 1/3 - 2t
        // x3 = t
    }
}