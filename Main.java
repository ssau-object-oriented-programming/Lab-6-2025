import functions.*;
import functions.basic.*;
import threads.*;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== ТЕСТИРОВАНИЕ ИНТЕГРИРОВАНИЯ ===");
            testIntegration();

            System.out.println("\n=== ПОСЛЕДОВАТЕЛЬНАЯ ВЕРСИЯ ===");
            nonThread();

            System.out.println("\n=== ПРОСТАЯ МНОГОПОТОЧНОСТЬ ===");
            simpleThreads();

            System.out.println("\n=== УСОВЕРШЕНСТВОВАННАЯ МНОГОПОТОЧНОСТЬ ===");
            complicatedThreads();

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testIntegration() {
        try {
            functions.basic.Exp exp = new functions.basic.Exp();

            double theoretical = Math.E - 1;

            double step = 0.1;
            double result;
            do {
                result = Functions.integrate(exp, 0, 1, step);
                System.out.printf("Шаг: %.6f, Результат: %.10f, Погрешность: %.10f%n",
                        step, result, Math.abs(result - theoretical));
                step /= 2;
            } while (Math.abs(result - theoretical) > 1e-7 && step > 1e-10);

            System.out.printf("Итоговый шаг для точности 1e-7: %.8f%n", step * 2);

        } catch (Exception e) {
            System.err.println("Ошибка при тестировании интегрирования: " + e.getMessage());
        }
    }

    private static void nonThread() {
        Random random = new Random();
        Task task = new Task(10);

        for (int i = 0; i < task.getTasksCount(); i++) {
            try {
                // Случайные параметры
                double base = 1 + random.nextDouble() * 9; // от 1 до 10
                double leftBorder = random.nextDouble() * 100; // от 0 до 100
                double rightBorder = 100 + random.nextDouble() * 100; // от 100 до 200
                double step = random.nextDouble(); // от 0 до 1

                // Установка параметров в задание
                task.setFunction(new Log(base));
                task.setLeftBorder(leftBorder);
                task.setRightBorder(rightBorder);
                task.setDiscretizationStep(step);

                // Вывод исходных данных
                System.out.printf("Source %.4f %.4f %.4f%n", leftBorder, rightBorder, step);

                // Вычисление интеграла
                double result = Functions.integrate(task.getFunction(), leftBorder, rightBorder, step);

                // Вывод результата
                System.out.printf("Result %.4f %.4f %.4f %.8f%n", leftBorder, rightBorder, step, result);

            } catch (Exception e) {
                System.err.println("Ошибка при выполнении задания " + i + ": " + e.getMessage());
            }
        }
    }

    private static void simpleThreads() {
        Task task = new Task(10);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        System.out.println("=== ПАРАЛЛЕЛЬНАЯ РАБОТА ПОТОКОВ ===");

        // Запуск потоков
        generatorThread.start();
        integratorThread.start();

        try {
            // Ожидание завершения потоков
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted");
            generatorThread.interrupt();
            integratorThread.interrupt();
        }

        System.out.println("Simple threads completed");
    }

    private static void complicatedThreads() {
        Task task = new Task(10);


        Semaphore dataReady = new Semaphore(0);
        Semaphore dataProcessed = new Semaphore(1);

        Generator generator = new Generator(task, dataReady, dataProcessed);
        Integrator integrator = new Integrator(task, dataReady, dataProcessed);

        System.out.println("\n=== УСОВЕРШЕНСТВОВАННАЯ МНОГОПОТОЧНОСТЬ ===");

        // Запуск потоков
        generator.start();
        integrator.start();

        try {
            // Ждём завершения потоков
            generator.join(3000);
            integrator.join(3000);

            // Если потоки не завершились, прерываем их
            if (generator.isAlive() || integrator.isAlive()) {
                System.out.println("Threads taking too long, interrupting...");
                generator.interrupt();
                integrator.interrupt();

                generator.join(500);
                integrator.join(500);
            }

        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted");
            generator.interrupt();
            integrator.interrupt();
        }

        System.out.println("Complicated threads completed");
    }
}