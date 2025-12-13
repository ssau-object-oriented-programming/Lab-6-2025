package functions;

import java.io.*;

public class TabulatedFunctions {

    private TabulatedFunctions(){} //приватный конструктор

    public static TabulatedFunction tabulate(Function function, double leftX, double rightX, int pointsCount) {
        if (function == null)  throw new IllegalArgumentException("Функция не задана");

        if (pointsCount < 2) throw new IllegalArgumentException("Количсетво точек должно быть не менее 2"); //проверка на минимальное количсетво точек

        if (leftX >= rightX) throw new IllegalArgumentException("Левая граница должнна быть меньше правой");

        if (leftX < function.getLeftDomainBorder() || rightX > function.getRightDomainBorder())
        {
            throw new IllegalArgumentException("Границы табулирования выходят за область определения"); //проверка на вхождение границ в область определения
        }

        //массив для значений y
        double[] values = new double[pointsCount];
        double step = Math.abs(rightX - leftX) / (pointsCount - 1); //шаг между точками

        //записываем значения в массив
        for (int i = 0; i < pointsCount; i++)
            values[i] = function.getFunctionValue(leftX + i * step);

        return new ArrayTabulatedFunction(leftX, rightX, values); //создаем табулированную функцию
    }

    //работа с байтовым потоком
    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) throws IOException {
        int pointsCount = function.getPointsCount();
        DataOutputStream outputData = new DataOutputStream(out);
        outputData.writeInt(pointsCount);
        for (int i = 0; i < pointsCount; i++) {
            outputData.writeDouble(function.getPointX(i));
            outputData.writeDouble(function.getPointY(i));
        }
        outputData.flush();
    }

    //чтение данных из файла
    public static TabulatedFunction inputTabulatedFunction(InputStream in) throws IOException {
        DataInputStream inputData = new DataInputStream(in);
        int pointsCount = inputData.readInt();
        FunctionPoint[] points = new FunctionPoint[pointsCount];

        for (int i = 0; i < pointsCount; i++) {
            double x = inputData.readDouble();
            double y = inputData.readDouble();
            points[i] = new FunctionPoint(x, y);
        }

        return new ArrayTabulatedFunction(points);

    }

    //работа с символьным потоком
    public static void writeTabulatedFunction(TabulatedFunction function, Writer out) throws IOException{
        PrintWriter writer = new PrintWriter(out);
        int pointsCount = function.getPointsCount();
        writer.print(pointsCount); //записываем количество точек
        writer.print(" ");//пробел

        for (int i = 0; i < pointsCount; i++) {
            writer.print(function.getPointX(i)); //записываем х
            writer.print(" "); //пробел
            writer.print(function.getPointY(i)); //записываем у
            writer.print(" ");//пробел
        }
        writer.flush(); //сбрасываем буфер
    }


    public static TabulatedFunction readTabulatedFunction(Reader in) throws IOException {
        StreamTokenizer tokenizer = new StreamTokenizer(in); //токенизатор для чтения
        tokenizer.nextToken();
        int pointsCount = (int) tokenizer.nval; //кол-во точек\

        //читаем количество точек и создаем массив
        FunctionPoint[] points = new FunctionPoint[pointsCount];

        for (int i = 0; i < pointsCount; i++) {
            tokenizer.nextToken();
            double x = tokenizer.nval; //х
            tokenizer.nextToken();
            double y = tokenizer.nval; // у
            points[i] = new FunctionPoint(x, y); //новая точка
        }

        return new ArrayTabulatedFunction(points); //табулированная функция из массива точек
    }

}