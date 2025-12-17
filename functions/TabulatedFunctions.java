package functions;

import java.io.*;

public final class TabulatedFunctions {
    private TabulatedFunctions() {
        throw new AssertionError("Нельзя создавать экземпляры класса TabulatedFunctions");
    }

    public static TabulatedFunction tabulate(Function function, double leftX, double rightX, int pointsCount) {
        if (function == null) {
            throw new IllegalArgumentException("Функция не может быть null");
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Количество точек должно быть не менее 2");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница должна быть меньше правой");
        }

        if (leftX < function.getLeftDomainBorder() || rightX > function.getRightDomainBorder()) {
            throw new IllegalArgumentException("Границы табулирования выходят за область определения функции");
        }

        double[] values = new double[pointsCount];
        double step = (rightX - leftX) / (pointsCount - 1);

        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            double y = function.getFunctionValue(x);

            if (Double.isNaN(y)) {
                throw new IllegalArgumentException("Функция не определена в точке x = %.2f");
            }

            values[i] = y;
        }

        return new ArrayTabulatedFunction(leftX, rightX, values);
    }

    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) throws IOException {
        if (function == null || out == null) {
            throw new IllegalArgumentException();
        }

        try (DataOutputStream dataOut = new DataOutputStream(out)) {
            int pointsCount = function.getPointsCount();
            dataOut.writeInt(pointsCount);

            for (int i = 0; i < pointsCount; i++) {
                dataOut.writeDouble(function.getPointX(i));
                dataOut.writeDouble(function.getPointY(i));
            }

            dataOut.flush();
        }
    }

    public static TabulatedFunction inputTabulatedFunction(InputStream in) throws IOException {
        if (in == null) {
            throw new IllegalArgumentException();
        }

        try (DataInputStream dataIn = new DataInputStream(in)) {
            int pointsCount = dataIn.readInt();

            if (pointsCount < 2) {
                throw new IOException();
            }

            FunctionPoint[] points = new FunctionPoint[pointsCount];

            for (int i = 0; i < pointsCount; i++) {
                double x = dataIn.readDouble();
                double y = dataIn.readDouble();
                points[i] = new FunctionPoint(x, y);
            }

            return new ArrayTabulatedFunction(points);
        }
    }

    public static void writeTabulatedFunction(TabulatedFunction function, Writer out) throws IOException {
        if (function == null || out == null) {
            throw new IllegalArgumentException();
        }

        try (BufferedWriter writer = new BufferedWriter(out)) {
            int pointsCount = function.getPointsCount();
            writer.write(String.valueOf(pointsCount));
            writer.newLine();

            for (int i = 0; i < pointsCount; i++) {
                writer.write(function.getPointX(i) + " " + function.getPointY(i));
                writer.newLine();
            }

            writer.flush();
        }
    }

    public static TabulatedFunction readTabulatedFunction(Reader in) throws IOException {
        if (in == null) {
            throw new IllegalArgumentException();
        }

        StreamTokenizer tokenizer = new StreamTokenizer(in);

        if (tokenizer.nextToken() != StreamTokenizer.TT_NUMBER) {
            throw new IOException();
        }

        int pointsCount = (int) tokenizer.nval;
        if (pointsCount < 2) {
            throw new IOException();
        }

        FunctionPoint[] points = new FunctionPoint[pointsCount];

        for (int i = 0; i < pointsCount; i++) {
            if (tokenizer.nextToken() != StreamTokenizer.TT_NUMBER) {
                throw new IOException();
            }
            double x = tokenizer.nval;

            if (tokenizer.nextToken() != StreamTokenizer.TT_NUMBER) {
                throw new IOException();
            }
            double y = tokenizer.nval;

            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunction(points);
    }
}
