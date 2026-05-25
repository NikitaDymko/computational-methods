package io.mitochondria.ex4;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Task1 {
    static final double[][] A = {
        {12.14,  1.32, -0.78, -2.75},
        {-0.89, 16.75,  1.88, -1.55},
        { 2.65, -1.27,-15.64, -0.64},
        { 2.44,  1.52,  1.93,-11.43}
    };

    static final double[] b = {14.78, -12.14, -11.65, 4.26};
    static final double EPS = 0.000001;
    static final int MAX_ITER = 1000;
    static final int n = 4;

    static double residual(double[] x) {
        double res = 0;
        for (int i = 0; i < n; i++) {
            double row = 0;
            for (int j = 0; j < n; j++) row += A[i][j] * x[j];
            res += Math.abs(row - b[i]);
        }
        return res;
    }

    static List<Double> jacobi(double[] x0) {
        System.out.println("\nМетод Якоби");
        System.out.printf("Начальное приближение: [%.2f, %.2f, %.2f, %.2f]%n",
            x0[0], x0[1], x0[2], x0[3]);

        double[] x = x0.clone();
        double[] xNew = new double[n];
        List<Double> residuals = new ArrayList<>();

        int iter = 0;
        while (iter < MAX_ITER) {
            for (int i = 0; i < n; i++) {
                double sum = b[i];
                for (int j = 0; j < n; j++) {
                    if (j != i) sum -= A[i][j] * x[j];
                }
                xNew[i] = sum / A[i][i];
            }

            double delta = 0;
            for (int i = 0; i < n; i++)
                delta = Math.max(delta, Math.abs(xNew[i] - x[i]));

            System.arraycopy(xNew, 0, x, 0, n);
            iter++;

            double res = residual(x);
            residuals.add(res);
            System.out.printf("Итерация %3d: delta=%.6f, ||r||=%.6f%n", iter, delta, res);

            if (delta < EPS) break;
        }

        printResult(x, iter);

        return residuals;
    }

    static List<Double> seidel(double[] x0) {
        System.out.println("\nМетод Зейделя");
        System.out.printf("Начальное приближение: [%.2f, %.2f, %.2f, %.2f]%n",
            x0[0], x0[1], x0[2], x0[3]);

        double[] x = x0.clone();
        List<Double> residuals = new ArrayList<>();

        int iter = 0;
        while (iter < MAX_ITER) {
            double delta = 0;

            for (int i = 0; i < n; i++) {
                double sum = b[i];
                for (int j = 0; j < n; j++) {
                    if (j != i) sum -= A[i][j] * x[j];
                }
                double xNew = sum / A[i][i];
                delta = Math.max(delta, Math.abs(xNew - x[i]));
                x[i] = xNew;
            }

            iter++;
            double res = residual(x);
            residuals.add(res);
            System.out.printf("Итерация %3d: delta=%.6f, ||r||=%.6f%n", iter, delta, res);

            if (delta < EPS) break;
        }

        printResult(x, iter);

        return residuals;
    }

    static void printResult(double[] x, int iter) {
        System.out.println("Решение:");
        for (int i = 0; i < n; i++)
            System.out.printf("  x%d = %.6f%n", i + 1, x[i]);
        System.out.printf("Точность достигнута за %d итераций%n", iter);
    }

    static void showChart(List<Double> jacobiRes, List<Double> seidelRes, String title) {
        XYSeries seriesJ = new XYSeries("Якоби");
        for (int i = 0; i < jacobiRes.size(); i++)
            seriesJ.add(i + 1, jacobiRes.get(i));

        XYSeries seriesS = new XYSeries("Зейдель");
        for (int i = 0; i < seidelRes.size(); i++)
            seriesS.add(i + 1, seidelRes.get(i));

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(seriesJ);
        dataset.addSeries(seriesS);

        JFreeChart chart = ChartFactory.createXYLineChart(
            title,
            "Итерация",
            "Норма невязки ||Ax-b||",
            dataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );

        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        double[] x0 = {0, 0, 0, 0};
        List<Double> jacobiRes1 = jacobi(x0.clone());
        List<Double> seidelRes1 = seidel(x0.clone());
        showChart(jacobiRes1, seidelRes1, "Начальное приближение: [0,0,0,0]");

        double[] x1 = {1, -1, 1, -1};
        List<Double> jacobiRes2 = jacobi(x1.clone());
        List<Double> seidelRes2 = seidel(x1.clone());
        showChart(jacobiRes2, seidelRes2, "Начальное приближение: [1,-1,1,-1]");
    }
}