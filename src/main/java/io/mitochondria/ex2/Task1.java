package io.mitochondria.ex2;

import java.util.Scanner;

public class Task1 {
    private static final double EPS = 1e-12;

    public static void solve(double a, double b, double c) {
        // Все коэффициенты 0
        if (Math.abs(a) < EPS && Math.abs(b) < EPS && Math.abs(c) < EPS) {
            System.out.println("Решение - любое число");
            return;
        }

        // Переполнение - зло
        double scale = Math.max(Math.abs(a), Math.max(Math.abs(b), Math.abs(c)));
        if (scale > 1e150 || scale < 1e-150) {
            System.out.println("Переполнение - зло!");
            a /= scale;
            b /= scale;
            c /= scale;
        }

        // Линейное уравнение
        if (Math.abs(a) < EPS * scale) {
            if (Math.abs(b) < EPS * scale) {
                System.out.println("Решений нет");
                return;
            }
            double x = -c / b;
            System.out.println("x = " + x);
            return;
        }

        // Квадратное
        double D = b * b - 4 * a * c;

        if (D < 0) {
            System.out.println("Комплексные корни");
            return;
        }

        double sqrtD = Math.sqrt(D);
        double signB = (b >= 0) ? 1 : -1;
        double x1 = (-b - signB * sqrtD) / (2 * a);
        double x2;

        if (Math.abs(x1) < EPS) {
            x2 = (-b + signB * sqrtD) / (2 * a);
        } else {
            x2 = c / (a * x1);
        }

        System.out.println("x1 = " + x1);
        System.out.println("x2 = " + x2);
    }

    public static void main(String[] args) {
        double a = 1;

        double b = -1e3;

        double c = 1;

        solve(a, b, c);
    }
}