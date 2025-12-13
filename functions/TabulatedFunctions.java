package functions;
import java.io.*;

public class TabulatedFunctions {
     private TabulatedFunctions() {
        throw new UnsupportedOperationException("Класс TabulatedFunctions не может быть инстанцирован");
    }

    public static TabulatedFunction tabulate(Function function, double leftX, double rightX, int pointsCount) {
        // Проверка корректности входных данных
        if (leftX < function.getLeftDomainBorder() || rightX > function.getRightDomainBorder()) {
            throw new IllegalArgumentException(
                "Границы табулирования [" + leftX + ", " + rightX + "] " +
                "выходят за область определения функции [" + 
                function.getLeftDomainBorder() + ", " + function.getRightDomainBorder() + "]"
            );
        }
        
        if (leftX >= rightX) {
            throw new IllegalArgumentException(
                "Левая граница (" + leftX + ") должна быть меньше правой (" + rightX + ")"
            );
        }
        
        if (pointsCount < 2) {
            throw new IllegalArgumentException(
                "Количество точек должно быть не менее 2, получено: " + pointsCount
            );
        }
        
        // Создаем массив точек
        FunctionPoint[] points = new FunctionPoint[pointsCount];
        
        // Вычисляем шаг
        double step = (rightX - leftX) / (pointsCount - 1);
        
        // Заполняем массив точек
        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            double y = function.getFunctionValue(x);
            points[i] = new FunctionPoint(x, y);
        }
        
        // Возвращаем табулированную функцию (по умолчанию используем массивную реализацию)
        return new ArrayTabulatedFunction(points);
    }

    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) throws IOException {
        DataOutputStream dataOut = new DataOutputStream(out);
        
        // Записываем количество точек
        int pointsCount = function.getPointsCount();
        dataOut.writeInt(pointsCount);
        
        // Записываем координаты точек
        for (int i = 0; i < pointsCount; i++) {
            double x = function.getPointX(i);
            double y = function.getPointY(i);
            dataOut.writeDouble(x);
            dataOut.writeDouble(y);
        }
        
        dataOut.flush();
    }

    public static TabulatedFunction inputTabulatedFunction(InputStream in) throws IOException {
        DataInputStream dataIn = new DataInputStream(in);
        int pointsCount = dataIn.readInt();
            
            // Читаем координаты точек
            FunctionPoint[] points = new FunctionPoint[pointsCount];
            for (int i = 0; i < pointsCount; i++) {
                double x = dataIn.readDouble();
                double y = dataIn.readDouble();
                points[i] = new FunctionPoint(x, y);
            }
            
            return new ArrayTabulatedFunction(points);
            
    } 

    public static void writeTabulatedFunction(TabulatedFunction function, Writer out) throws IOException {
        PrintWriter writer = new PrintWriter(out);
        
        // Записываем количество точек
        writer.print(function.getPointsCount());
        
        // Записываем координаты точек
        for (int i = 0; i < function.getPointsCount(); i++) {
            writer.print(" " + function.getPointX(i) + " " + function.getPointY(i));
        }
        
        writer.flush();
        // НЕ закрываем поток - это ответственность вызывающего кода
    }

    public static TabulatedFunction readTabulatedFunction(Reader in) throws IOException {
        // Используем StreamTokenizer для разбора чисел
        StreamTokenizer tokenizer = new StreamTokenizer(in);
        
        // Настраиваем tokenizer для чтения чисел
        tokenizer.resetSyntax();
        tokenizer.parseNumbers();  // Автоматически настраивает для чтения чисел
        tokenizer.whitespaceChars(' ', ' ');
        tokenizer.whitespaceChars('\t', '\t');
        tokenizer.whitespaceChars('\n', '\n');
        tokenizer.whitespaceChars('\r', '\r');
        // Также разрешаем символы для чисел (на всякий случай)
        tokenizer.wordChars('0', '9');  // цифры
        tokenizer.wordChars('.', '.');  // точка
        tokenizer.wordChars('-', '-');  // минус
        tokenizer.wordChars('E', 'E');  // экспонента заглавная
        tokenizer.wordChars('e', 'e');  // экспонента строчная
        
        if (tokenizer.nextToken() != StreamTokenizer.TT_NUMBER) {
            throw new IOException("Ожидалось количество точек");
        }
        int pointsCount = (int) tokenizer.nval;

        if (pointsCount < 2) {
            throw new IOException("Количество точек должно быть не менее 2");
        }
        // Читаем координаты точек
        FunctionPoint[] points = new FunctionPoint[pointsCount];
        for (int i = 0; i < pointsCount; i++) {
            // Читаем x
            if (tokenizer.nextToken() != StreamTokenizer.TT_NUMBER) {
                throw new IOException("Ожидалась координата x точки " + i);
            }
            double x = tokenizer.nval;
            
            // Читаем y
            if (tokenizer.nextToken() != StreamTokenizer.TT_NUMBER) {
                throw new IOException("Ожидалась координата y точки " + i);
            }
            double y = tokenizer.nval;
            
            points[i] = new FunctionPoint(x, y);
            }
            
            return new ArrayTabulatedFunction(points);
    }

}
    
