package io.mitochondria.ex6;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Random;
import java.util.Scanner;
import java.util.function.DoubleUnaryOperator;

public class Task1 {
    private static final int DEFAULT_SAMPLES = 50_000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите номер варианта n: ");
        int n = scanner.nextInt();
        System.out.print("Введите число случайных точек N (например 10000): ");
        int samples = scanner.nextInt();

        if (n <= 0 || n == 20) {
            throw new IllegalArgumentException("n должно быть > 0 и n != 20");
        }
        if (samples <= 0) {
            throw new IllegalArgumentException("N должно быть > 0");
        }

        Random random = new Random();

        runTask1(n, samples, random);
        runTask2(n, samples, random);
        runTask3(n, samples, random);
        runTask4(n, samples, random);
    }

    private static void runTask1(int n, int samples, Random random) {
        System.out.println("\nЗадание 1:");

        if (n <= 10) {
            DoubleUnaryOperator f = x -> x < n ? 10.0 * x / n : 10.0 * (x - 20.0) / (n - 20.0);

            double minX = 0.0;
            double maxX = 20.0;
            double minY = 0.0;
            double maxY = 10.0;

            AreaEstimate est = estimateAreaUnderCurve(minX, maxX, minY, maxY, samples, random,
                (x, y) -> y >= 0.0 && y <= f.applyAsDouble(x));

            double exact = 100.0;
            printErrors(est.area, exact);
            System.out.printf("Monte-Carlo площадь: %.6f%n", est.area);
            System.out.printf("Точное значение: %.6f%n", exact);

            showTask1ChartSingle("ЛР6.1 (n<=10)", f, minX, maxX, est);
        } else {
            DoubleUnaryOperator f1 = x -> 10.0 * x / n;
            DoubleUnaryOperator f2 = x -> 10.0 * (x - 20.0) / (n - 20.0) + 20.0;

            double y0Low = Math.min(f1.applyAsDouble(0.0), f2.applyAsDouble(0.0));
            double y0High = Math.max(f1.applyAsDouble(0.0), f2.applyAsDouble(0.0));
            double xCross = intersectionX(n);

            double minX = 0.0;
            double maxX = xCross;
            double minY = y0Low;
            double maxY = y0High;

            AreaEstimate est = estimateAreaBetweenCurves(minX, maxX, minY, maxY, samples, random, f1, f2);

            double exact = 0.5 * (y0High - y0Low) * xCross;
            printErrors(est.area, exact);
            System.out.printf("Monte-Carlo площадь: %.6f%n", est.area);
            System.out.printf("Точное значение: %.6f%n", exact);

            showTask1ChartDouble("ЛР6.1 (n>=11)", f1, f2, minX, maxX, est);
        }
    }

    private static void runTask2(int n, int samples, Random random) {
        System.out.println("\nЗадание 2");

        DoubleUnaryOperator f;
        if (n <= 10) {
            f = x -> 11.0 - n * Math.pow(Math.sin(x), 2);
        } else {
            f = x -> 29.0 - n * Math.pow(Math.cos(x), 2);
        }

        double left = 0.0;
        double right = 5.0;
        double estimate = estimateIntegral(left, right, samples, random, f);

        double exact;
        if (n <= 10) {
            exact = 55.0 - n * (2.5 - Math.sin(10.0) / 4.0);
        } else {
            exact = 145.0 - n * (2.5 + Math.sin(10.0) / 4.0);
        }

        System.out.printf("Monte-Carlo интеграл: %.6f%n", estimate);
        System.out.printf("Точное значение: %.6f%n", exact);
        printErrors(estimate, exact);

        showTask2Chart("ЛР6.2 (интеграл)", f, left, right, samples, random);
    }

    private static void runTask3(int n, int samples, Random random) {
        System.out.println("\nЗадание 3");

        double r = n;
        AreaEstimate est = estimatePi(r, samples, random);

        System.out.printf("Оценка pi: %.10f%n", est.area);
        System.out.printf("Math.PI: %.10f%n", Math.PI);
        printErrors(est.area, Math.PI);

        showTask3Chart("ЛР6.3 (оценка pi)", r, est);
    }

    private static void runTask4(int n, int samples, Random random) {
        System.out.println("\nЗадание 4");

        double a;
        double b;
        if (n <= 10) {
            a = 11.0 + n;
            b = 11.0 - n;
        } else {
            a = n + 10.0;
            b = n - 10.0;
        }

        double maxR = Math.sqrt(Math.max(a, b));
        double minX = -maxR;
        double maxX = maxR;
        double minY = -maxR;
        double maxY = maxR;

        AreaEstimate est = estimateAreaUnderPredicate(minX, maxX, minY, maxY, samples, random,
            (x, y) -> {
                double left = (x * x + y * y) * (x * x + y * y);
                double right = a * x * x + b * y * y;
                return left <= right;
            }
        );

        double exact = Math.PI * (a + b) / 2.0;
        System.out.printf("Monte-Carlo площадь: %.6f%n", est.area);
        System.out.printf("Точное значение: %.6f%n", exact);
        printErrors(est.area, exact);

        showTask4Chart("ЛР6.4 (полярная кривая)", a, b, maxR, est);
    }

    private static AreaEstimate estimateAreaUnderCurve(double minX, double maxX, double minY, double maxY,
                                                       int samples, Random random, PointPredicate inside) {
        return estimateAreaUnderPredicate(minX, maxX, minY, maxY, samples, random, inside);
    }

    private static AreaEstimate estimateAreaBetweenCurves(double minX, double maxX, double minY, double maxY,
                                                          int samples, Random random,
                                                          DoubleUnaryOperator f1, DoubleUnaryOperator f2) {
        return estimateAreaUnderPredicate(minX, maxX, minY, maxY, samples, random,
            (x, y) -> {
                double low = Math.min(f1.applyAsDouble(x), f2.applyAsDouble(x));
                double high = Math.max(f1.applyAsDouble(x), f2.applyAsDouble(x));
                return y >= low && y <= high;
            }
        );
    }

    private static AreaEstimate estimatePi(double radius, int samples, Random random) {
        double min = -radius;
        double max = radius;

        AreaEstimate est = estimateAreaUnderPredicate(min, max, min, max, samples, random,
            (x, y) -> x * x + y * y <= radius * radius
        );

        return new AreaEstimate(est.area / (radius * radius), est.pointsIn, est.pointsOut, est.rectArea,
            est.minX, est.maxX, est.minY, est.maxY);
    }

    private static AreaEstimate estimateAreaUnderPredicate(double minX, double maxX, double minY, double maxY,
                                                           int samples, Random random, PointPredicate inside) {
        double width = maxX - minX;
        double height = maxY - minY;
        double rectArea = width * height;

        XYSeries in = new XYSeries("in");
        XYSeries out = new XYSeries("out");

        int hit = 0;
        int keep = Math.min(samples, DEFAULT_SAMPLES);

        for (int i = 0; i < samples; i++) {
            double x = minX + width * random.nextDouble();
            double y = minY + height * random.nextDouble();

            boolean ok = inside.contains(x, y);
            if (ok) {
                hit++;
            }

            if (i < keep) {
                if (ok) {
                    in.add(x, y);
                } else {
                    out.add(x, y);
                }
            }
        }

        double area = rectArea * hit / samples;
        return new AreaEstimate(area, in, out, rectArea, minX, maxX, minY, maxY);
    }

    private static double estimateIntegral(double left, double right, int samples, Random random, DoubleUnaryOperator f) {
        double sum = 0.0;
        for (int i = 0; i < samples; i++) {
            double x = left + (right - left) * random.nextDouble();
            sum += f.applyAsDouble(x);
        }
        return (right - left) * sum / samples;
    }

    private static double intersectionX(int n) {
        double denom = 1.0 / n - 1.0 / (n - 20.0);
        double rhs = 2.0 - 20.0 / (n - 20.0);
        return rhs / denom;
    }

    private static void printErrors(double approx, double exact) {
        double abs = Math.abs(approx - exact);
        double rel = abs / Math.abs(exact);
        System.out.printf("Абсолютная погрешность: %.6e%n", abs);
        System.out.printf("Относительная погрешность: %.6e%n", rel);
    }

    private static void showTask1ChartSingle(String title, DoubleUnaryOperator f, double minX, double maxX,
                                             AreaEstimate est) {
        XYSeries border = new XYSeries("f(x)");
        for (int i = 0; i <= 500; i++) {
            double x = minX + (maxX - minX) * i / 500.0;
            border.add(x, f.applyAsDouble(x));
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(border);
        dataset.addSeries(est.pointsIn);
        dataset.addSeries(est.pointsOut);

        showScatterWithBorder(title, dataset, 0);
    }

    private static void showTask1ChartDouble(String title, DoubleUnaryOperator f1, DoubleUnaryOperator f2,
                                             double minX, double maxX, AreaEstimate est) {
        XYSeries border1 = new XYSeries("f1(x)");
        XYSeries border2 = new XYSeries("f2(x)");
        for (int i = 0; i <= 500; i++) {
            double x = minX + (maxX - minX) * i / 500.0;
            border1.add(x, f1.applyAsDouble(x));
            border2.add(x, f2.applyAsDouble(x));
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(border1);
        dataset.addSeries(border2);
        dataset.addSeries(est.pointsIn);
        dataset.addSeries(est.pointsOut);

        showScatterWithBorder(title, dataset, 1);
    }

    private static void showTask3Chart(String title, double r, AreaEstimate est) {
        XYSeries circle = new XYSeries("Окружность");
        for (int i = 0; i <= 500; i++) {
            double phi = 2.0 * Math.PI * i / 500.0;
            circle.add(r * Math.cos(phi), r * Math.sin(phi));
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(circle);
        dataset.addSeries(est.pointsIn);
        dataset.addSeries(est.pointsOut);

        showScatterWithBorder(title, dataset, 0);
    }

    private static void showTask4Chart(String title, double a, double b, double maxR, AreaEstimate est) {
        XYSeries border = new XYSeries("Граница");
        for (int i = 0; i <= 500; i++) {
            double phi = 2.0 * Math.PI * i / 500.0;
            double r2 = a * Math.cos(phi) * Math.cos(phi) + b * Math.sin(phi) * Math.sin(phi);
            double r = Math.sqrt(Math.max(0.0, r2));
            border.add(r * Math.cos(phi), r * Math.sin(phi));
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(border);
        dataset.addSeries(est.pointsIn);
        dataset.addSeries(est.pointsOut);

        showScatterWithBorder(title, dataset, 0);
    }

    private static void showScatterWithBorder(String title, XYSeriesCollection dataset, int borderCountMinusOne) {
        JFreeChart chart = ChartFactory.createXYLineChart(title, "x", "y", dataset,
            PlotOrientation.VERTICAL, true, true, false);

        XYPlot plot = (XYPlot) chart.getPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        for (int i = 0; i <= borderCountMinusOne; i++) {
            renderer.setSeriesLinesVisible(i, true);
            renderer.setSeriesShapesVisible(i, false);
        }

        int inSeries = borderCountMinusOne + 1;
        int outSeries = borderCountMinusOne + 2;

        renderer.setSeriesLinesVisible(inSeries, false);
        renderer.setSeriesShapesVisible(inSeries, true);
        renderer.setSeriesPaint(inSeries, new Color(0, 128, 0, 180));
        renderer.setSeriesShape(inSeries, new Ellipse2D.Double(-2, -2, 4, 4));

        renderer.setSeriesLinesVisible(outSeries, false);
        renderer.setSeriesShapesVisible(outSeries, true);
        renderer.setSeriesPaint(outSeries, new Color(200, 0, 0, 120));
        renderer.setSeriesShape(outSeries, new Ellipse2D.Double(-2, -2, 4, 4));

        plot.setRenderer(renderer);

        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }

    @FunctionalInterface
    private interface PointPredicate {
        boolean contains(double x, double y);
    }

    private record AreaEstimate(double area, XYSeries pointsIn, XYSeries pointsOut,
                                double rectArea, double minX, double maxX, double minY, double maxY) {}

    private static void showTask2Chart(String title,
                                       DoubleUnaryOperator f,
                                       double minX, double maxX,
                                       int samples, Random random) {

        double maxY = 0.0;
        for (int i = 0; i <= 500; i++) {
            double x = minX + (maxX - minX) * i / 500.0;
            maxY = Math.max(maxY, f.applyAsDouble(x));
        }

        XYSeries curve = new XYSeries("f(x)");
        XYSeries in = new XYSeries("in");
        XYSeries out = new XYSeries("out");

        for (int i = 0; i <= 500; i++) {
            double x = minX + (maxX - minX) * i / 500.0;
            curve.add(x, f.applyAsDouble(x));
        }

        for (int i = 0; i < samples; i++) {
            double x = minX + (maxX - minX) * random.nextDouble();
            double y = maxY * random.nextDouble();

            if (y <= f.applyAsDouble(x)) {
                in.add(x, y);
            } else {
                out.add(x, y);
            }
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(curve);
        dataset.addSeries(in);
        dataset.addSeries(out);

        showScatterWithBorder(title, dataset, 0);
    }
}
