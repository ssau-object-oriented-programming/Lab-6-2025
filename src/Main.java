import functions.basic.*;
import threads.*;
import java.util.concurrent.Semaphore;
import static functions.Functions.*;

public class Main {
    public static void main(String[] args) {
        testExponent();
        nonThread();
        simpleThreads();
        complicatedThreads();
    }

    private static void testExponent() {
        System.out.println("\nИнтеграл экспоненты от 0 до 1\n");

        double theoretic = Math.E - 1;
        System.out.printf("Теоретическое значение: %.8f%n", theoretic);

        Exp exp = new Exp();
        System.out.println("Результат интегрирования экспоненты от 0 до 1 с шагом:");

        double result = integral(exp, 0, 1, 0.1);
        System.out.printf("шаг 0.1 : %.10f; погрешность: %.8f%n", result, result - theoretic);

        result = integral(exp, 0, 1, 0.01);
        System.out.printf("шаг 0.01 : %.10f; погрешность: %.8f%n", result, result - theoretic);

        result = integral(exp, 0, 1, 0.001);
        System.out.printf("шаг 0.001 : %.10f; погрешность: %.8f%n", result, result - theoretic);

        result = integral(exp, 0, 1, 0.0001);
        System.out.printf("шаг 0.0001 : %.10f; погрешность: %.8f%n", result, result - theoretic);
    }


    public static void nonThread() {
        System.out.println("\nМетод nonThread()");

        Task task = new Task();
        int taskCount = 100;
        task.setTaskCount(taskCount);

        for (int i = 0; i < taskCount; i++) {

            double base = 1 + Math.random() * 9;
            double left = Math.random() * 100;
            double right = 100 + Math.random() * 100;
            double step = Math.random();

            task.setLeftBorder(left);
            task.setRightBorder(right);
            task.setDiscretStep(step);

            System.out.printf("Source %.4f %.4f %.4f%n", left, right, step);

            try {
                Log logFunction = new Log(base);
                double result = integral(logFunction, left, right, step);

                System.out.printf("Result %.4f %.4f %.4f %.7f%n", left, right, step, result);
            } catch (Exception e) {
                System.out.println("Ошибка интегрирования: " + e.getMessage());
            }
        }
    }

    public static void  simpleThreads() {
        System.out.println("\nМетод simpleThreads()");

        Task task = new Task();
        task.setTaskCount(100);

        Thread generator = new Thread(new SimpleGenerator(task));
        Thread integrator = new Thread(new SimpleIntegrator(task));

        generator.setPriority(Thread.NORM_PRIORITY);
        integrator.setPriority(Thread.NORM_PRIORITY);

        generator.start();
        integrator.start();

        try {
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван");
            Thread.currentThread().interrupt();
        }
    }

    public static void complicatedThreads() {
        System.out.println("\nМетод complicatedThreads()");

        Task task = new Task();
        task.setTaskCount(100);

        Semaphore semaphore = new Semaphore(1, true);

        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        generator.start();
        integrator.start();

        try {
            Thread.sleep(50);

            System.out.println("\nОсновной поток: прерываю потоки...");
            generator.interrupt();
            integrator.interrupt();

            generator.join(1000);
            integrator.join(1000);

            if (generator.isAlive() || integrator.isAlive()) {
                System.out.println("Некоторые потоки не завершились");
            }
            else {
                System.out.println("Оба потока завершены");
            }

        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван");
            Thread.currentThread().interrupt();
        }
    }
}