import functions.Function;
import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("=== Задание 1: Интеграл экспоненты ===");
        System.out.println("=========================================");
        task1();

        System.out.println("\n=========================================");
        System.out.println("=== Задание 2: Последовательное выполнение ===");
        System.out.println("=========================================");
        task2();

        System.out.println("\n=========================================");
        System.out.println("=== Задание 3: Простые потоки (без семафора) ===");
        System.out.println("=========================================");
       simpleThreads();

        System.out.println("\n=========================================");
        System.out.println("=== Задание 4: Сложные потоки (с Семафором) ===");
        System.out.println("=========================================");
        complicatedThreads();
    }

    // Задание 1

    private static void task1() {
        Function exp = new Exp();
        double leftX = 0;
        double rightX = 1;
        double theoreticalValue = Math.E - 1; // e^1 - e^0
        double step = 0.1;
        double tolerance = 0.0000001; // 7-й знак

        while (true) {
            double calculatedValue = Functions.integrate(exp, leftX, rightX, step);
            double diff = Math.abs(calculatedValue - theoreticalValue);

            System.out.printf("Шаг: %.10f | Ошибка: %.10f%n", step, diff);

            if (diff < tolerance) {
                System.out.println(">>> Требуемая точность достигнута!");
                System.out.println("Необходимый шаг: " + step);
                System.out.println("Результат: " + calculatedValue);
                System.out.println("Теория:    " + theoreticalValue);
                break;
            }
            step /= 2.0;
        }
    }

    // Задание 2
    private static void task2() {
        Task task = new Task(100);
        Random random = new Random();

        for (int i = 0; i < task.taskCount; i++) {
            // Генерация
            double base = 2 + random.nextDouble() * 9; // base > 1
            task.function = new Log(base);
            task.left = 0.1 + random.nextDouble() * 100;
            task.right = 100 + random.nextDouble() * 100;
            task.step = Math.max(0.0001, random.nextDouble());

            System.out.printf("Source: left=%.2f right=%.2f step=%.4f%n",
                    task.left, task.right, task.step);

            // Интегрирование
            double result = Functions.integrate(task.function, task.left, task.right, task.step);

            System.out.printf("Result: left=%.2f right=%.2f step=%.4f res=%.6f%n",
                    task.left, task.right, task.step, result);
        }
    }

    //  Задание 3
    private static void simpleThreads() {
        Task task = new Task(100);

        // Создаем потоки
        Thread generator = new Thread(new SimpleGenerator(task));
        Thread integrator = new Thread(new SimpleIntegrator(task));

        // Приоритеты
        //generator.setPriority(Thread.MIN_PRIORITY);
        //integrator.setPriority(Thread.MAX_PRIORITY);

        generator.start();
        integrator.start();

        try {
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Задание 4
    private static void complicatedThreads() {
        Task task = new Task(100);
        Semaphore semaphore = new Semaphore();

        // Создаем потоки
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        // Приоритеты
        //generator.setPriority(Thread.NORM_PRIORITY);
        //integrator.setPriority(Thread.NORM_PRIORITY);

        generator.start();
        integrator.start();

        /* Блок прерывания (50мс)
        try {
            Thread.sleep(50);
            System.out.println("\n>>> Пытаемся прервать потоки (interrupt)...");
            generator.interrupt();
            integrator.interrupt();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        */
        // Ждем завершения
        try {
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}