package functions.tabulated;

import functions.*;
import java.io.*;
import java.util.StringTokenizer;

public final class TabulatedFunctions {

    private TabulatedFunctions() {
        throw new UnsupportedOperationException("Нельзя создавать экземпляры утилитного класса");
    }

    public static TabulatedFunction createTabulatedFunction(double leftX, double rightX, int pointsCount) {
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        }

        return new ArrayTabulatedFunction(leftX, rightX, pointsCount);
    }

    public static TabulatedFunction createTabulatedFunction(double leftX, double rightX, double[] values) {
        if (values.length < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        }

        return new ArrayTabulatedFunction(leftX, rightX, values);
    }

    public static TabulatedFunction createTabulatedFunction(FunctionPoint[] points) {
        if (points.length < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }

        return new ArrayTabulatedFunction(points);
    }

    public static TabulatedFunction createTabulatedFunction(String fileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            // Читаем количество точек
            String line = reader.readLine();
            if (line == null) {
                throw new IOException("Файл пуст");
            }

            int pointsCount = Integer.parseInt(line.trim());
            if (pointsCount < 2) {
                throw new IOException("Количество точек должно быть не менее 2");
            }

            // Читаем точки
            FunctionPoint[] points = new FunctionPoint[pointsCount];
            for (int i = 0; i < pointsCount; i++) {
                line = reader.readLine();
                if (line == null) {
                    throw new IOException("Недостаточно данных в файле");
                }

                StringTokenizer tokenizer = new StringTokenizer(line);
                if (tokenizer.countTokens() < 2) {
                    throw new IOException("Неверный формат данных в строке: " + line);
                }

                double x = Double.parseDouble(tokenizer.nextToken());
                double y = Double.parseDouble(tokenizer.nextToken());
                points[i] = new FunctionPoint(x, y);
            }

            // Проверяем упорядоченность по X
            for (int i = 1; i < pointsCount; i++) {
                if (points[i].getX() <= points[i - 1].getX()) {
                    throw new IOException("Точки должны быть упорядочены по возрастанию X");
                }
            }

            return new ArrayTabulatedFunction(points);
        } catch (NumberFormatException e) {
            throw new IOException("Неверный числовой формат в файле", e);
        }
    }

    public static void outputTabulatedFunction(TabulatedFunction function, String fileName) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println(function.getPointsCount());
            for (int i = 0; i < function.getPointsCount(); i++) {
                FunctionPoint point = function.getPoint(i);
                writer.println(point.getX() + " " + point.getY());
            }
        }
    }

    public static TabulatedFunction inputTabulatedFunction(BufferedReader in) throws IOException {
        System.out.print("Введите количество точек: ");
        String line = in.readLine();
        if (line == null) {
            throw new IOException("Поток ввода завершен");
        }

        int pointsCount = Integer.parseInt(line.trim());
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }

        FunctionPoint[] points = new FunctionPoint[pointsCount];
        for (int i = 0; i < pointsCount; i++) {
            System.out.printf("Введите точку %d (x y): ", i + 1);
            line = in.readLine();
            if (line == null) {
                throw new IOException("Поток ввода завершен");
            }

            StringTokenizer tokenizer = new StringTokenizer(line);
            if (tokenizer.countTokens() < 2) {
                throw new IOException("Неверный формат данных");
            }

            double x = Double.parseDouble(tokenizer.nextToken());
            double y = Double.parseDouble(tokenizer.nextToken());
            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunction(points);
    }

    public static void outputTabulatedFunction(TabulatedFunction function, PrintWriter out) {
        out.println(function.getPointsCount());
        for (int i = 0; i < function.getPointsCount(); i++) {
            FunctionPoint point = function.getPoint(i);
            out.println(point.getX() + " " + point.getY());
        }
    }

    public static TabulatedFunction createTabulatedFunctionLL(double leftX, double rightX, int pointsCount) {
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        }

        return new LinkedListTabulatedFunction(leftX, rightX, pointsCount);
    }

    public static TabulatedFunction createTabulatedFunctionLL(double leftX, double rightX, double[] values) {
        if (values.length < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        }

        return new LinkedListTabulatedFunction(leftX, rightX, values);
    }

    public static TabulatedFunction createTabulatedFunctionLL(FunctionPoint[] points) {
        if (points.length < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }

        return new LinkedListTabulatedFunction(points);
    }

    public static TabulatedFunction createTabulatedFunction(String type, double leftX, double rightX, int pointsCount) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Тип функции не указан");
        }

        switch (type.toLowerCase()) {
            case "array":
                return createTabulatedFunction(leftX, rightX, pointsCount);
            case "linkedlist":
                return createTabulatedFunctionLL(leftX, rightX, pointsCount);
            default:
                throw new IllegalArgumentException("Неизвестный тип функции: " + type);
        }
    }

    public static TabulatedFunction createTabulatedFunction(String type, double leftX, double rightX, double[] values) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Тип функции не указан");
        }

        switch (type.toLowerCase()) {
            case "array":
                return createTabulatedFunction(leftX, rightX, values);
            case "linkedlist":
                return createTabulatedFunctionLL(leftX, rightX, values);
            default:
                throw new IllegalArgumentException("Неизвестный тип функции: " + type);
        }
    }

    public static TabulatedFunction createTabulatedFunction(String type, FunctionPoint[] points) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Тип функции не указан");
        }

        switch (type.toLowerCase()) {
            case "array":
                return createTabulatedFunction(points);
            case "linkedlist":
                return createTabulatedFunctionLL(points);
            default:
                throw new IllegalArgumentException("Неизвестный тип функции: " + type);
        }
    }
}