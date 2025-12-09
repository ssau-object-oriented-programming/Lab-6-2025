import java.util.Random;

import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import functions.basic.Sin;
import threads.Generator;
import threads.Semaphore;
import threads.Integrator;
import threads.SimpleGenerator;
import threads.SimpleIntegrator;
import threads.Task;

public class Main {
    public static void main(String[] args) {
        try {
            // Создаем экспоненту
            Exp exp = new Exp();
            double left = 0;
            double right = 1;

            // Теоретическое значение интеграла ∫e^x dx от 0 до 1 = e - 1
            double theoretical = Math.E - 1;

            System.out.println("=== ВЫЧИСЛЕНИЕ ИНТЕГРАЛА ЭКСПОНЕНТЫ НА [0, 1] ===\n");
            System.out.printf("Теоретическое значение: %.15f\n", theoretical);

            // Ищем шаг для точности 10^-7 (7 знаков после запятой)
            System.out.println("\nПоиск шага для точности 10^-7:");
            System.out.println("========================================");

            // Начинаем с крупного шага и постепенно уменьшаем
            double step = 0.1;
            boolean precisionAchieved = false;
            int iteration = 1;

            while (!precisionAchieved && iteration <= 20) {
                double integral = Functions.integration(exp, left, right, step);
                double error = Math.abs(integral - theoretical);

                System.out.printf("%2d. Шаг: %-10.6f Интеграл: %-18.15f Погрешность: %.2e",
                        iteration, step, integral, error);

                if (error < 1e-7) {
                    System.out.println(" ✓ ТОЧНОСТЬ ДОСТИГНУТА!");
                    precisionAchieved = true;

                    System.out.println("\nРЕЗУЛЬТАТ:");
                    System.out.println("----------------------------------------");
                    System.out.printf("Требуемый шаг: %.10f\n", step);
                    System.out.printf("Количество сегментов: %.0f\n", (right - left) / step);
                    System.out.printf("Вычисленный интеграл: %.15f\n", integral);
                    System.out.printf("Теоретический интеграл: %.15f\n", theoretical);
                    System.out.printf("Абсолютная погрешность: %.2e\n", error);
                    System.out.printf("Относительная погрешность: %.2e%%\n", (error / theoretical) * 100);
                } else {
                    System.out.println();
                }

                // Уменьшаем шаг для следующей итерации
                step /= 2.0;
                iteration++;
            }

            if (!precisionAchieved) {
                System.out.println("\nНе удалось достичь требуемой точности за 20 итераций");
            }

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("======================================================================");
        nonThread();
        System.out.println("======================================================================");
        simpleThreads();
        System.out.println("======================================================================");
        complicatedThreads();
    }



public static void nonThread() {
        System.out.println("ВЫЗОВ МЕТОДА nonThread():");
        Task task = new Task(); // Создаем объект задания
        task.setTasksCount(100); // минимум 100 заданий
        Random random = new Random();

        for (int i = 0; i < task.getTasksCount(); i++) {
            // 1. Создать логарифмическую функцию со случайным основанием от 1 до 10
            double base = 1 + random.nextDouble() * 9; // [1, 10)
            Log logFunction = new Log(base);
            task.setFunction(logFunction); 
            // 2. Левая граница от 0 до 100
            double left = random.nextDouble() * 100; // [0, 100)
            task.setLeft(left);
            // 3. Правая граница от 100 до 200
            double right = 100 + random.nextDouble() * 100; // [100, 200)
            task.setRight(right);
            // 4. Шаг дискретизации от 0 до 1
            double step = random.nextDouble(); // [0, 1)
            task.setStep(step);
            // 5. Вывести сообщение Source
            System.out.printf("Source %.6f %.6f %.6f%n", 
                task.getLeft(), task.getRight(), task.getStep());
            try {
                // 6. Вычислить значение интеграла
                double result = Functions.integration(
                    task.getFunction(), 
                    task.getLeft(), 
                    task.getRight(), 
                    task.getStep()
                );
                // 7. Вывести сообщение Result
                System.out.printf("Result %.6f %.6f %.6f %.6f%n", 
                    task.getLeft(), task.getRight(), task.getStep(), result);
                    
            } catch (IllegalArgumentException e) {
                // Если интервал выходит за область определения логарифма
                System.out.printf("Result %.6f %.6f %.6f ERROR: %s%n",
                    task.getLeft(), task.getRight(), task.getStep(), e.getMessage());
            }
        }
    }

        public static void simpleThreads() {
        System.out.println("ВЫЗОВ МЕТОДА simpleThreads():");
        // Создаем объект задания
        Task task = new Task();
        task.setTasksCount(100); // минимум 100 заданий
        
        // Создаем потоки
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));
        
        // Устанавливаем приоритеты (для тестирования)
        generatorThread.setPriority(Thread.MIN_PRIORITY);
        integratorThread.setPriority(Thread.MAX_PRIORITY);
        
        // Запускаем потоки
        generatorThread.start();
        integratorThread.start();
        
        // Ждем завершения потоков
        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.err.println("Основной поток прерван: " + e.getMessage());
        }
    }

    public static void complicatedThreads() {
        System.out.println("ВЫЗОВ МЕТОДА complicatedThreads():");
        // Создаем объект задания
        Task task = new Task();
        task.setTasksCount(100);

        // Создаем семафор
        Semaphore semaphore = new Semaphore();

        // Создаем потоки
        Generator generatorThread = new Generator(task, semaphore);
        Integrator integratorThread = new Integrator(task, semaphore);

        // Устанавливаем приоритеты (для тестирования)
        generatorThread.setPriority(Thread.MIN_PRIORITY);
        integratorThread.setPriority(Thread.MAX_PRIORITY);

        // Запускаем потоки
        generatorThread.start();
        integratorThread.start();

        // Основной поток выжидает БОЛЬШЕ миллисекунд (500 вместо 50)
        try {
            Thread.sleep(500); // Увеличьте до 500 мс
        } catch (InterruptedException e) {
            System.err.println("Основной поток прерван во время ожидания: " + e.getMessage());
        }

        // Прерываем работу потоков
        generatorThread.interrupt();
        integratorThread.interrupt();

        // Ждем завершения потоков
        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.err.println("Основной поток прерван при ожидании завершения: " + e.getMessage());
        }

        System.out.println("Оба потока завершены");
    }
}