package io.mitochondria.ex5;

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

public class Task1 {
    private record Model(String name, double[] coeffs) {}

    private static final double[] X = {1, 3, 5, 7, 9, 11};
    private static final double[] Y = {2.0, 10.1, 22.6, 37.1, 54.5, 73.2};

    public static void main(String[] args) {
        double[] x = X;
        double[] y = Y;

        Model linear = new Model("Линейная", fitLinear(x, y));
        Model power = new Model("Степенная", fitPower(x, y));
        Model exponential = new Model("Показательная", fitExponential(x, y));
        Model quadratic = new Model("Квадратичная", fitQuadratic(x, y));

        printModel(linear, x, y);
        printModel(power, x, y);
        printModel(exponential, x, y);
        printModel(quadratic, x, y);

        showChart(x, y, linear, power, exponential, quadratic);
    }

    private static void printModel(Model model, double[] x, double[] y) {
        String formula = switch (model.name) {
            case "Линейная" -> String.format("y = %.2f*x + %.2f", model.coeffs[0], model.coeffs[1]);
            case "Степенная" -> String.format("y = %.2f*x^%.2f", model.coeffs[0], model.coeffs[1]);
            case "Показательная" -> String.format("y = %.2f*e^(%.2f*x)", model.coeffs[0], model.coeffs[1]);
            case "Квадратичная" -> String.format("y = %.2f*x^2 + %.2f*x + %.2f", model.coeffs[0], model.coeffs[1], model.coeffs[2]);
            default -> "";
        };
        double sse = sse(model, x, y);
        System.out.printf("%s: %s, SSE = %.6f%n", model.name, formula, sse);
    }

    private static double[] fitLinear(double[] x, double[] y) {
        int n = x.length;
        double sx = 0, sy = 0, sxx = 0, sxy = 0;
        for (int i = 0; i < n; i++) {
            sx += x[i]; sy += y[i]; sxx += x[i] * x[i]; sxy += x[i] * y[i];
        }
        double a = (n * sxy - sx * sy) / (n * sxx - sx * sx);
        double b = (sy - a * sx) / n;
        return new double[]{a, b};
    }

    private static double[] fitPower(double[] x, double[] y) {
        int n = x.length;
        double[] lx = new double[n];
        double[] ly = new double[n];
        for (int i = 0; i < n; i++) {
            if (x[i] <= 0 || y[i] <= 0) throw new IllegalArgumentException("Степенная требует x > 0 и y > 0");
            lx[i] = Math.log(x[i]); ly[i] = Math.log(y[i]);
        }
        double[] ab = fitLinear(lx, ly);
        return new double[]{Math.exp(ab[1]), ab[0]};
    }

    private static double[] fitExponential(double[] x, double[] y) {
        int n = x.length;
        double[] ly = new double[n];
        for (int i = 0; i < n; i++) {
            if (y[i] <= 0) throw new IllegalArgumentException("Показательная требует y > 0");
            ly[i] = Math.log(y[i]);
        }
        double[] ab = fitLinear(x, ly);
        return new double[]{Math.exp(ab[1]), ab[0]};
    }

    private static double[] fitQuadratic(double[] x, double[] y) {
        int n = x.length;
        double sx = 0, sx2 = 0, sx3 = 0, sx4 = 0, sy = 0, sxy = 0, sx2y = 0;
        for (int i = 0; i < n; i++) {
            double xi = x[i], yi = y[i], x2 = xi * xi;
            sx += xi; sx2 += x2; sx3 += x2 * xi; sx4 += x2 * x2;
            sy += yi; sxy += xi * yi; sx2y += x2 * yi;
        }
        double[][] a = {{sx4, sx3, sx2}, {sx3, sx2, sx}, {sx2, sx, n}};
        double[] b = {sx2y, sxy, sy};
        return solve3x3(a, b);
    }

    private static double[] solve3x3(double[][] a, double[] b) {
        double[][] m = new double[3][4];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(a[i], 0, m[i], 0, 3);
            m[i][3] = b[i];
        }
        for (int col = 0; col < 3; col++) {
            int pivot = col;
            for (int row = col + 1; row < 3; row++) {
                if (Math.abs(m[row][col]) > Math.abs(m[pivot][col])) pivot = row;
            }
            double[] tmp = m[col]; m[col] = m[pivot]; m[pivot] = tmp;
            double div = m[col][col];
            for (int j = col; j < 4; j++) m[col][j] /= div;
            for (int row = 0; row < 3; row++) {
                if (row == col) continue;
                double factor = m[row][col];
                for (int j = col; j < 4; j++) m[row][j] -= factor * m[col][j];
            }
        }
        return new double[]{m[0][3], m[1][3], m[2][3]};
    }

    private static double eval(Model model, double x) {
        return switch (model.name) {
            case "Линейная" -> model.coeffs[0] * x + model.coeffs[1];
            case "Степенная" -> model.coeffs[0] * Math.pow(x, model.coeffs[1]);
            case "Показательная" -> model.coeffs[0] * Math.exp(model.coeffs[1] * x);
            case "Квадратичная" -> model.coeffs[0] * x * x + model.coeffs[1] * x + model.coeffs[2];
            default -> Double.NaN;
        };
    }

    private static double sse(Model model, double[] x, double[] y) {
        double sum = 0;
        for (int i = 0; i < x.length; i++) {
            double d = y[i] - eval(model, x[i]);
            sum += d * d;
        }
        return sum;
    }


    private static void showChart(double[] x, double[] y, Model... models) {
        double minX = x[0], maxX = x[x.length - 1];

        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries pointsSeries = new XYSeries("Экспериментальные точки");
        for (int i = 0; i < x.length; i++) {
            pointsSeries.add(x[i], y[i]);
        }
        dataset.addSeries(pointsSeries);

        int samples = 300;
        for (Model model : models) {
            XYSeries series = new XYSeries(model.name);
            for (int i = 0; i <= samples; i++) {
                double t = minX + (maxX - minX) * i / samples;
                series.add(t, eval(model, t));
            }
            dataset.addSeries(series); // Серии №1, №2, №3, №4
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
            "МНК", "x", "y", dataset,
            PlotOrientation.VERTICAL, true, true, false
        );

        XYPlot plot = (XYPlot) chart.getPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        renderer.setSeriesLinesVisible(0, false); // Скрываем линию для точек
        renderer.setSeriesShapesVisible(0, true);  // ВКЛЮЧАЕМ ОТОБРАЖЕНИЕ ТОЧЕК (кружочков)
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-4, -4, 8, 8)); // Делаем их побольше
        renderer.setSeriesPaint(0, Color.RED);   // Красим точки в красный для контраста

        for (int i = 1; i <= models.length; i++) {
            renderer.setSeriesLinesVisible(i, true);  // Включаем линии
            renderer.setSeriesShapesVisible(i, false); // Скрываем маркеры на линиях
        }

        plot.setRenderer(renderer);

        JFrame frame = new JFrame("МНК");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }
}