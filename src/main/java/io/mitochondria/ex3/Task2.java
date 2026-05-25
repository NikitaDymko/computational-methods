package io.mitochondria.ex3;

public class Task2 {
    public static void main() {
        int n = 5;

        // главная
        double[] beta  = { 1,  4, -2,  1, -1};
        // нижняя
        double[] alpha = { 0, -2,  2,  1,  3};
        // верхняя
        double[] gamma = { 3, -1,  1,  1,  0};
        // результат
        double[] b     = { 5,  1,  3, -2, -1};

        double[] c = new double[n + 1];
        double[] d = new double[n + 1];

        // старт
        c[2] = -gamma[0] / beta[0];
        d[1] = b[0] / beta[0];

        for (int i = 2; i <= n; i++) {
            double den = alpha[i - 1] * c[i] + beta[i - 1];

            if (i < n) {
                c[i + 1] = -gamma[i - 1] / den;
            }

            d[i] = (b[i - 1] - alpha[i - 1] * d[i - 1]) / den;
        }

        double[] x = new double[n + 1];

        double denN = alpha[n - 1] * c[n] + beta[n - 1];
        x[n] = (b[n - 1] - alpha[n - 1] * d[n - 1]) / denN;

        for (int i = n - 1; i >= 1; i--) {
            x[i] = c[i + 1] * x[i + 1] + d[i];
        }

        double residual = 0;
        for (int i = 1; i <= n; i++) {
            double row = beta[i - 1] * x[i];

            if (i > 1) {
                row += alpha[i - 1] * x[i - 1];
            }
            if (i < n) {
                row += gamma[i - 1] * x[i + 1];
            }

            residual += Math.abs(row - b[i - 1]);
        }

        System.out.printf("Residual = %.2e%n", residual);

    }
}









