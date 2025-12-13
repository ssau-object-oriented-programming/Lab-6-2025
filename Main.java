import functions.*;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;
import threads.Task;

import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) {
        System.out.println("\n1. Тетстирование инетгрирования");
        testIntegration();

        System.out.println("\n\n2. Тетстирование задания 2");
        nonThread();

        System.out.println("\n\n3. Тетстирование задания 3");
        simpleThreads();

        System.out.println("\n\n4. Тетстирование задания 4");
        complicatedThreads();
    }

    //задание 1
    public static void testIntegration() {

        //создаем экспоненциальную функцию
        Exp expFunction = new Exp();

        double theoreticalValue = Math.E - 1;
        System.out.println("Теоретическое значение интеграла: " + theoreticalValue);

        double[] steps = {1.0, 0.1, 0.01, 0.001, 0.0001, 0.00001, 0.000001};


        for (double step : steps) {
            double calculatedValue = Functions.integrate(expFunction, 0, 1, step);
            double error = Math.abs(calculatedValue - theoreticalValue);

            System.out.printf("\nШаг: %.8f", step);
            System.out.printf("\nВычисление: %.15f ", calculatedValue);
            System.out.printf("\nПогрешность: %.10f%n", error);

            //проверяем, достигнута ли требуемая точность
            if (error < 1e-7) {
                System.out.printf("\nТребуемая точность достигнута при шаге: " + step);
                break;
            }
        }
    }

    //задание 2
    public static void nonThread() {
        Task task = new Task(null, 0, 0, 0, 100);

        for (int i = 0; i < task.getTaskCount(); i++) {
            double base = Math.random() * 9 + 1; //основание логорифма
            Function log = new Log(base);
            double leftBorder = Math.random() * 100; //левая граница
            double rightBorder = 100 + Math.random() * 100; //правая граница
            double step = Math.random(); //шаг

            System.out.printf("\nSource %.2f %.2f %.2f%n", leftBorder, rightBorder, step);

            //вычисляем интеграл
            try {
                double result = Functions.integrate(log, leftBorder, rightBorder, step);
                System.out.printf("Result %.2f %.2f %.2f %.2f%n", leftBorder, rightBorder, step, result);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage() + "\n");
            }
        }
    }

    //задание 3
    public static void simpleThreads() {
        Task task = new Task(null, 0, 0, 0, 100);

        //создаем потоки
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        //устанавливаем приоритеты потокам
//        generatorThread.setPriority(Thread.MAX_PRIORITY);
//        integratorThread.setPriority(Thread.MIN_PRIORITY);

        //запускаем потоки
        generatorThread.start();
        integratorThread.start();

        //ждем завершения потоков
        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Поток прерван");
        }
    }

    //задание 4
    public static void complicatedThreads() {
        Task task = new Task(null, 0, 0, 0, 100);

        Semaphore semaphoreGen = new Semaphore(1);
        Semaphore semaphoreInteg = new Semaphore(0);

        Generator generator = new Generator(task, semaphoreGen, semaphoreInteg);
        Integrator integrator = new Integrator(task, semaphoreGen, semaphoreInteg);

        //запускаем потоки
        generator.start();
        integrator.start();

        try {
            Thread.sleep(50);//пауза 50 мс

            //прерываем оба потока
            generator.interrupt();
            integrator.interrupt();

            //ждем завершения
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Работа прервана");
        }
    }
}


