package io.mitochondria.ex5;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.util.function.DoubleUnaryOperator;

public class Task2 {
    private static final DoubleUnaryOperator F = x -> 1.0 / (1.0 + 25.0 * x * x);

    public static void main(String[] args) {
        runLagrange();
        runSplineForFunction();
        runSplineForTable();
    }

    private static void runLagrange() {
        int[] ns = {5, 10, 15};
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries fSeries = new XYSeries("f(x)=1/(1+25x^2)");
        for (int i = 0; i <= 600; i++) {
            double x = -1.0 + 2.0 * i / 600.0;
            fSeries.add(x, F.applyAsDouble(x));
        }
        dataset.addSeries(fSeries);

        System.out.println("ЛР 5.1 - Лагранж");
        for (int n : ns) {
            double[] xe = equallySpacedNodes(n, -1.0, 1.0);
            double[] ye = values(xe, F);
            Barycentric eq = new Barycentric(xe, ye);

            double[] xc = chebyshevNodes(n, -1.0, 1.0);
            double[] yc = values(xc, F);
            Barycentric ch = new Barycentric(xc, yc);

            double eqErr = maxError(eq::value, F, -1.0, 1.0);
            double chErr = maxError(ch::value, F, -1.0, 1.0);
            System.out.printf("n=%d: max|f-L_eq|=%.6e, max|f-L_ch|=%.6e%n", n, eqErr, chErr);

            XYSeries eqSeries = new XYSeries("L_eq, n=" + n);
            XYSeries chSeries = new XYSeries("L_ch, n=" + n);
            for (int i = 0; i <= 600; i++) {
                double x = -1.0 + 2.0 * i / 600.0;
                eqSeries.add(x, eq.value(x));
                chSeries.add(x, ch.value(x));
            }
            dataset.addSeries(eqSeries);
            dataset.addSeries(chSeries);
        }

        showChart("ЛР 5.1: Лагранж (равноотстоящие/Чебышевские узлы)", dataset);
    }

    private static void runSplineForFunction() {
        int[] ns = {5, 10, 20};
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries fSeries = new XYSeries("f(x)=1/(1+25x^2)");
        for (int i = 0; i <= 600; i++) {
            double x = -1.0 + 2.0 * i / 600.0;
            fSeries.add(x, F.applyAsDouble(x));
        }
        dataset.addSeries(fSeries);

        System.out.println("\nЛР 5.1 - Кубический сплайн");
        for (int n : ns) {
            double[] x = equallySpacedNodes(n, -1.0, 1.0);
            double[] y = values(x, F);
            NaturalCubicSpline spline = new NaturalCubicSpline(x, y);

            double err = maxError(spline::value, F, -1.0, 1.0);
            System.out.printf("n=%d: max|f-S|=%.6e%n", n, err);

            XYSeries sSeries = new XYSeries("Spline, n=" + n);
            for (int i = 0; i <= 600; i++) {
                double xv = -1.0 + 2.0 * i / 600.0;
                sSeries.add(xv, spline.value(xv));
            }
            dataset.addSeries(sSeries);
        }

        showChart("ЛР 5.1: Кубический сплайн для f(x)", dataset);
    }

    private static void runSplineForTable() {
        double[] x = {2, 3, 5, 7};
        double[] y = {4, -2, 6, -3};
        NaturalCubicSpline spline = new NaturalCubicSpline(x, y);

        System.out.println("\nЛР 5.1 - Табличный сплайн");
        for (int i = 0; i < x.length; i++) {
            double s = spline.value(x[i]);
            System.out.printf("x=%.2f -> S(x)=%.6f, y=%.6f, |diff|=%.3e%n", x[i], s, y[i], Math.abs(s - y[i]));
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        XYSeries splineSeries = new XYSeries("Cubic spline");
        XYSeries nodeSeries = new XYSeries("Узлы");

        for (double v = 2; v <= 7; v += 0.02) {
            splineSeries.add(v, spline.value(v));
        }

        for (int i = 0; i < x.length; i++) {
            nodeSeries.add(x[i], y[i]);
        }

        dataset.addSeries(splineSeries);
        dataset.addSeries(nodeSeries);
        showChart("ЛР 5.1: Кубический сплайн по таблице", dataset);
    }

    private static double[] equallySpacedNodes(int n, double left, double right) {
        double[] x = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            x[i] = left + (right - left) * i / n;
        }
        return x;
    }

    private static double[] chebyshevNodes(int n, double left, double right) {
        double[] x = new double[n + 1];
        double c = (left + right) / 2.0;
        double r = (right - left) / 2.0;
        for (int i = 0; i <= n; i++) {
            x[i] = c + r * Math.cos((2.0 * i + 1.0) * Math.PI / (2.0 * (n + 1.0)));
        }
        return x;
    }

    private static double[] values(double[] x, DoubleUnaryOperator f) {
        double[] y = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            y[i] = f.applyAsDouble(x[i]);
        }
        return y;
    }

    private static double maxError(DoubleUnaryOperator g, DoubleUnaryOperator f, double left, double right) {
        double max = 0;
        for (int i = 0; i <= 3000; i++) {
            double x = left + (right - left) * i / 3000.0;
            max = Math.max(max, Math.abs(f.applyAsDouble(x) - g.applyAsDouble(x)));
        }
        return max;
    }

    private static void showChart(String title, XYSeriesCollection dataset) {
        JFreeChart chart = ChartFactory.createXYLineChart(
            title,
            "x",
            "y",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );

        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }

    private static class Barycentric {
        private final double[] x;
        private final double[] y;
        private final double[] w;

        Barycentric(double[] x, double[] y) {
            this.x = x.clone();
            this.y = y.clone();
            this.w = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                double prod = 1.0;
                for (int j = 0; j < x.length; j++) {
                    if (j != i) {
                        prod *= (x[i] - x[j]);
                    }
                }
                w[i] = 1.0 / prod;
            }
        }

        double value(double xx) {
            double num = 0;
            double den = 0;
            for (int i = 0; i < x.length; i++) {
                if (Math.abs(xx - x[i]) < 1e-14) {
                    return y[i];
                }
                double t = w[i] / (xx - x[i]);
                num += t * y[i];
                den += t;
            }
            return num / den;
        }
    }

    private static class NaturalCubicSpline {
        private final double[] x;
        private final double[] a;
        private final double[] b;
        private final double[] c;
        private final double[] d;

        NaturalCubicSpline(double[] x, double[] y) {
            if (x.length != y.length || x.length < 2) {
                throw new IllegalArgumentException("Нужно как минимум 2 узла");
            }

            int n = x.length - 1;
            this.x = x.clone();
            this.a = y.clone();
            this.b = new double[n];
            this.c = new double[n + 1];
            this.d = new double[n];

            double[] h = new double[n];
            for (int i = 0; i < n; i++) {
                h[i] = x[i + 1] - x[i];
                if (h[i] <= 0) {
                    throw new IllegalArgumentException("x должны быть строго возрастающими");
                }
            }

            double[] alpha = new double[n];
            for (int i = 1; i < n; i++) {
                alpha[i] = 3.0 / h[i] * (a[i + 1] - a[i]) - 3.0 / h[i - 1] * (a[i] - a[i - 1]);
            }

            double[] l = new double[n + 1];
            double[] mu = new double[n + 1];
            double[] z = new double[n + 1];

            l[0] = 1.0;
            mu[0] = 0.0;
            z[0] = 0.0;

            for (int i = 1; i < n; i++) {
                l[i] = 2.0 * (x[i + 1] - x[i - 1]) - h[i - 1] * mu[i - 1];
                mu[i] = h[i] / l[i];
                z[i] = (alpha[i] - h[i - 1] * z[i - 1]) / l[i];
            }

            l[n] = 1.0;
            z[n] = 0.0;
            c[n] = 0.0;

            for (int j = n - 1; j >= 0; j--) {
                c[j] = z[j] - mu[j] * c[j + 1];
                b[j] = (a[j + 1] - a[j]) / h[j] - h[j] * (c[j + 1] + 2.0 * c[j]) / 3.0;
                d[j] = (c[j + 1] - c[j]) / (3.0 * h[j]);
            }
        }

        double value(double xx) {
            int i = segment(xx);
            double dx = xx - x[i];
            return a[i] + b[i] * dx + c[i] * dx * dx + d[i] * dx * dx * dx;
        }

        private int segment(double xx) {
            if (xx <= x[0]) {
                return 0;
            }
            if (xx >= x[x.length - 1]) {
                return x.length - 2;
            }

            int left = 0;
            int right = x.length - 1;
            while (left + 1 < right) {
                int mid = (left + right) >>> 1;
                if (xx < x[mid]) {
                    right = mid;
                } else {
                    left = mid;
                }
            }
            return left;
        }
    }
}
