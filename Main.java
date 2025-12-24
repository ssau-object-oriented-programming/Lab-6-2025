import functions.Function;
import functions.basic.*;
import functions.Functions;
import threads.*;

public class Main {
    public static void main(String[] args) {
//        System.out.println("=== Задание 1: Интегрирование экспоненты ===");
//        testIntegration();
//
//        System.out.println("\n=== Задание 2: Последовательная версия ===");
//        nonThread();
//
//        System.out.println("\n=== Задание 3: Простая многопоточная версия ===");
//        simpleThreads();

        System.out.println("\n=== Задание 4: Усложненная многопоточная версия ===");
        complicatedThreads();
    }

    private static void testIntegration() {
        Exp exp = new Exp();
        double left = 0;
        double right = 1;
        double theoretical = Math.exp(1) - Math.exp(0);

        System.out.println("Теоретическое значение интеграла от 0 до 1: " + theoretical);

        double step = 0.1;
        double result = 0;
        double error = 1;

        while (Math.abs(error) > 1e-7) { //адаптивный подбор шага
            result = Functions.integrate(exp, left, right, step);
            error = result - theoretical;
            System.out.printf("Шаг: %.10f, Результат: %.10f, Ошибка: %.10f%n", step, result, error);
            step /= 2;
        }
        System.out.println("Необходимый шаг для точности 1e-7: " + step * 2);
    }

    public static void nonThread() {
        Task task = new Task();
        task.setTaskCount(100);

        for (int i = 0; i < task.getTaskCount(); i++) {

            double base = 1 + Math.random() * 9;
            Log logFunc = new Log(base);


            task.setFunction(logFunc);
            task.setLeft(100 * Math.random());
            task.setRight(100 + 100 * Math.random());
            task.setStep(Math.random());

            System.out.printf("Source %.4f %.4f %.4f%n",
                    task.getLeft(), task.getRight(), task.getStep());

            double result;
            try {
                result = Functions.integrate(task.getFunction(),
                        task.getLeft(), task.getRight(), task.getStep());

                System.out.printf("Result %.4f %.4f %.4f %.10f%n",
                        task.getLeft(), task.getRight(), task.getStep(), result);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка при интегрировании: " + e.getMessage());
            }
        }
    }

    public static void simpleThreads() {
        Task task = new Task();
        task.setTaskCount(100);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        generatorThread.setPriority(Thread.NORM_PRIORITY);
        integratorThread.setPriority(Thread.NORM_PRIORITY);

        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void complicatedThreads() {
        Task task = new Task();
        task.setTaskCount(100);
        Semaphore semaphore = new Semaphore();

        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        generator.setPriority(Thread.NORM_PRIORITY);
        integrator.setPriority(Thread.NORM_PRIORITY);
        integrator.start();

        try {
            Thread.sleep(10); // чтобы интегратор точно успел
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        generator.start();
        try {
            generator.join();
            System.out.println("Main: Генератор завершил работу");

            integrator.join();
            System.out.println("Main: Интегратор завершил работу");

            System.out.println("\nMain: Все потоки завершили работу корректно");
        } catch (InterruptedException e) {
            e.printStackTrace();
            generator.interrupt();
            integrator.interrupt();
        }
    }
}