import functions.*;
import functions.basic.*;
import functions.meta.*;
import threads.*;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) {
        // интегральчик
        Function expFunction = new Exp();
        // Теоретическое значение интеграла exp(x) от 0 до 1
        double theoreticalValue = Math.E - 1; // e^1 - e^0 = e - 1
        double calculatedValue = Functions.integrate(expFunction, 0, 1, 0.1);
        println("Теоретическое значение: " + theoreticalValue);
        println("Значение, полученное при помощи функции: " + calculatedValue);
        println("Шаг = " + 0.0001);

        // Тестирование последовательной версии
        //nonThread();
        //simpleThreads();
        complicatedThreads();
    }

    /** Последовательная версия программы */
    public static void nonThread() {
        println("\nПоследовательная версия (nonThread)");

        Random random = new Random();
        Task task = new Task();
        task.setTasksCount(100);

        for (int i = 0; i < task.getTasksCount(); i++) {
            // Создаем логарифмическую функцию со случайным основанием от 1 до 10
            double base = 1 + random.nextDouble() * 9; // от 1 до 10
            Function logFunction = new Log(base);

            // Устанавливаем параметры задания
            double left = random.nextDouble() * 100; // от 0 до 100
            double right = 100 + random.nextDouble() * 100; // от 100 до 200
            double step = random.nextDouble(); // от 0 до 1

            task.setFunction(logFunction);
            task.setLeftBorder(left);
            task.setRightBorder(right);
            task.setStep(step);

            // Выводим сообщение о задании
            System.out.printf("Source %.6f %.6f %.6f%n", left, right, step);

            // Вычисляем интеграл
            double result = Functions.integrate(logFunction, left, right, step);

            // Выводим результат
            System.out.printf("Result %.6f %.6f %.6f %.6f%n", left, right, step, result);
        }
    }

    /** Простая многопоточная версия */
    public static void simpleThreads() {
        println("\nПростая многопоточная версия (simpleThreads)");

        int tasksCount = 100;
        Task task = new Task(tasksCount);

        // Создаем потоки
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        // Запускаем потоки
        generatorThread.start();
        integratorThread.start();

    }

    /** Усовершенствованная многопоточная версия с Semaphore */
    public static void complicatedThreads() {
        println("Усовершенствованная многопоточная версия с Semaphore");

        int tasksCount = 100;
        Task task = new Task(tasksCount);

        // Создаем семафоры для синхронизации
        // dataReady: 0 разрешений - интегратор ждет данных
        // dataProcessed: 1 разрешение - генератор может начать работу
        Semaphore dataReady = new Semaphore(0);
        Semaphore dataProcessed = new Semaphore(1);

        // Создаем потоки
        Generator generator = new Generator(task, dataReady, dataProcessed);
        Integrator integrator = new Integrator(task, dataReady, dataProcessed);

        // Запускаем потоки
        generator.start();
        integrator.start();

        try {
            Thread.sleep(50);
            // прерывание
            generator.interrupt();
            integrator.interrupt();
            // ожидание завершения
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Main был прерван");
        }
    }

//----------------------------------------------------Прочая лабуда-----------------------------------------------------

    /** Короткий вывод
     * @param o то, что будет выводиться
     */
    private static void println(Object o) {
        System.out.println(o);
    }

    /** Пустая Строка
     */
    private static void println() {
        println("");
    }
}