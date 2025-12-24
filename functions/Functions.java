package functions;

import functions.meta.*;

/**
 * Вспомогательный класс со статическими методами для работы с функциями.
 * Не может быть инстанциирован.
 */
public class Functions {
    
    /**
     * Приватный конструктор для предотвращения создания экземпляров класса
     */
    private Functions() {
        throw new AssertionError("Нельзя создавать экземпляры класса Functions");
    }
    
    /**
     * Возвращает функцию, полученную из исходной сдвигом вдоль осей
     * @param f исходная функция
     * @param shiftX сдвиг по оси X (может быть отрицательным)
     * @param shiftY сдвиг по оси Y (может быть отрицательным)
     * @return функция f(x + shiftX) + shiftY
     */
    public static Function shift(Function f, double shiftX, double shiftY) {
        return new Shift(f, shiftX, shiftY);
    }
    
    /**
     * Возвращает функцию, полученную из исходной масштабированием вдоль осей
     * @param f исходная функция
     * @param scaleX коэффициент масштабирования по оси X (может быть отрицательным)
     * @param scaleY коэффициент масштабирования по оси Y (может быть отрицательным)
     * @return функция scaleY * f(scaleX * x)
     */
    public static Function scale(Function f, double scaleX, double scaleY) {
        return new Scale(f, scaleX, scaleY);
    }
    
    /**
     * Возвращает функцию, являющуюся заданной степенью исходной
     * @param f исходная функция
     * @param power степень
     * @return функция [f(x)]^power
     */
    public static Function power(Function f, double power) {
        return new Power(f, power);
    }
    
    /**
     * Возвращает функцию, являющуюся суммой двух исходных
     * @param f1 первая функция
     * @param f2 вторая функция
     * @return функция f1(x) + f2(x)
     */
    public static Function sum(Function f1, Function f2) {
        return new Sum(f1, f2);
    }
    
    /**
     * Возвращает функцию, являющуюся произведением двух исходных
     * @param f1 первая функция
     * @param f2 вторая функция
     * @return функция f1(x) * f2(x)
     */
    public static Function mult(Function f1, Function f2) {
        return new Mult(f1, f2);
    }
    
    /**
     * Возвращает функцию, являющуюся композицией двух исходных
     * @param f1 внутренняя функция
     * @param f2 внешняя функция
     * @return функция f2(f1(x))
     */
    public static Function composition(Function f1, Function f2) {
        return new Composition(f1, f2);
    }
    
    /**
     * Дополнительный метод: создает квадрат функции
     * @param f исходная функция
     * @return функция [f(x)]^2
     */
    public static Function square(Function f) {
        return new Power(f, 2);
    }
    
    /**
     * Дополнительный метод: создает обратную функцию (1/f(x))
     * @param f исходная функция
     * @return функция 1/f(x)
     */
    public static Function inverse(Function f) {
        return new Power(f, -1);
    }
    
    /**
     * Дополнительный метод: создает разность двух функций
     * @param f1 первая функция
     * @param f2 вторая функция
     * @return функция f1(x) - f2(x)
     */
    public static Function difference(Function f1, Function f2) {
        return sum(f1, scale(f2, 1, -1));
    }
    
    /**
     * Дополнительный метод: создает частное двух функций
     * @param f1 числитель
     * @param f2 знаменатель
     * @return функция f1(x) / f2(x)
     */
    public static Function quotient(Function f1, Function f2) {
        return mult(f1, inverse(f2));
    }
    
    /**
     * Вычисляет интеграл функции методом трапеций
     * @param f функция для интегрирования
     * @param left левая граница области интегрирования
     * @param right правая граница области интегрирования
     * @param step шаг дискретизации (должен быть положительным)
     * @return значение интеграла
     * @throws IllegalArgumentException если интервал интегрирования выходит за границы области определения функции
     * @throws IllegalArgumentException если шаг дискретизации не положительный
     */
    public static double integrate(Function f, double left, double right, double step) {
        if (step <= 0) {
            throw new IllegalArgumentException("Шаг дискретизации должен быть положительным: step = " + step);
        }
        
        // Проверяем, что интервал интегрирования находится в области определения функции
        if (left < f.getLeftDomainBorder() || right > f.getRightDomainBorder()) {
            throw new IllegalArgumentException(
                String.format("Интервал интегрирования [%.2f, %.2f] выходит за границы области определения [%.2f, %.2f]",
                    left, right, f.getLeftDomainBorder(), f.getRightDomainBorder()));
        }
        
        // Если левая граница больше правой, меняем их местами и меняем знак интеграла
        if (left > right) {
            return -integrate(f, right, left, step);
        }
        
        // Вычисляем количество полных шагов
        int n = (int) Math.floor((right - left) / step);
        
        // Остаточный отрезок (меньше шага)
        double remainder = right - (left + n * step);
        
        double integral = 0.0;
        
        // Обрабатываем полные шаги
        for (int i = 0; i < n; i++) {
            double x0 = left + i * step;
            double x1 = x0 + step;
            
            double y0 = f.getFunctionValue(x0);
            double y1 = f.getFunctionValue(x1);
            
            // Проверяем, что значения функции определены
            if (Double.isNaN(y0) || Double.isNaN(y1)) {
                throw new IllegalArgumentException(
                    String.format("Функция не определена в точке x = %.2f или x = %.2f", x0, x1));
            }
            
            // Площадь трапеции: (основание1 + основание2) * высота / 2
            integral += (y0 + y1) * step / 2.0;
        }
        
        // Обрабатываем остаточный отрезок, если он есть
        if (remainder > 1e-10) { // Учитываем погрешность вычислений с плавающей точкой
            double x0 = left + n * step;
            double x1 = right;
            
            double y0 = f.getFunctionValue(x0);
            double y1 = f.getFunctionValue(x1);
            
            if (Double.isNaN(y0) || Double.isNaN(y1)) {
                throw new IllegalArgumentException(
                    String.format("Функция не определена в точке x = %.2f или x = %.2f", x0, x1));
            }
            
            integral += (y0 + y1) * remainder / 2.0;
        }
        return integral;
    }
    
    /**
     * Перегруженная версия метода integrate с автоматическим выбором шага
     * @param f функция для интегрирования
     * @param left левая граница области интегрирования
     * @param right правая граница области интегрирования
     * @param numSteps количество шагов для разбиения интервала
     * @return значение интеграла
     */
    public static double integrate(Function f, double left, double right, int numSteps) {
        if (numSteps <= 0) {
            throw new IllegalArgumentException("Количество шагов должно быть положительным: numSteps = " + numSteps);
        }
        
        // Автоматически вычисляем шаг
        double step = (right - left) / numSteps;
        return integrate(f, left, right, step);
    }
    
    /**
     * Перегруженная версия метода integrate со стандартным шагом (1000 шагов на интервал)
     * @param f функция для интегрирования
     * @param left левая граница области интегрирования
     * @param right правая граница области интегрирования
     * @return значение интеграла
     */
    public static double integrate(Function f, double left, double right) {
        return integrate(f, left, right, 1000);
    }
}