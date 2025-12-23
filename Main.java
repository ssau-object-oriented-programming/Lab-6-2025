import functions.*;
import functions.basic.*;
import threads.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Последовательная версия ===");
        nonThread();

        System.out.println("\n\n=== Простая многопоточная версия ===");
        simpleThreads();

        System.out.println("\n\n=== Продвинутая многопоточная версия ===");
        complicatedThreads();
    }

    public static void nonThread() {
        System.out.println("Количество заданий: 100");

        for (int i = 0; i < 100; i++) {
            // работа с рандом
            double base = Math.random() * 9 + 1; // основание на отрезке от 1 до 10
            Function log = new Log(base);
            double leftB = Math.random() * 100; // левая граница от 0 до 100
            double rightB = Math.random() * 100 + 100; // правая граница от 100 до 200
            double step = Math.random(); // шаг дискретизации от 0 до 1

            System.out.printf("Задача %d: Source %.2f %.2f %.2f (основание: %.2f)%n",
                    i + 1, leftB, rightB, step, base);

            // вычисляем интеграл
            try {
                double result = Functions.integrate(log, leftB, rightB, step);
                System.out.printf("Задача %d: Result %.2f %.2f %.2f %.2f%n%n",
                        i + 1, leftB, rightB, step, result);
            } catch (IllegalArgumentException e) {
                System.out.printf("Задача %d: Ошибка при интегрировании: %s%n%n",
                        i + 1, e.getMessage());
            }
        }
    }

    public static void simpleThreads() {
        // Используем конструктор без параметров
        Task task = new Task();
        task.setTaskCount(100);

        System.out.println("Количество заданий: " + task.getTaskCount());
        System.out.println("Запуск потоков с нормальными приоритетами...");

        //создаем потоки
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        // Устанавливаем имена для наглядности
        generatorThread.setName("SimpleGenerator");
        integratorThread.setName("SimpleIntegrator");

        //запускаем потоки
        generatorThread.start();
        integratorThread.start();

        try {
            // ждем завершения потоков
            generatorThread.join();
            integratorThread.join();
            System.out.println("Оба потока завершили работу успешно");
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
            Thread.currentThread().interrupt();
        }
    }

    public static void complicatedThreads() {
        // Тест 1: Полное выполнение без прерывания
        System.out.println("=== Тест 1: Полное выполнение без прерывания ===");
        runComplicatedThreadsTest(false, false);

        // Тест 2: С прерыванием через 50 мс
        System.out.println("\n\n=== Тест 2: С прерыванием через 50 мс ===");
        runComplicatedThreadsTest(true, false);

        // Тест 3: С разными приоритетами
        System.out.println("\n\n=== Тест 3: С разными приоритетами ===");
        runComplicatedThreadsTest(false, true);
    }

    private static void runComplicatedThreadsTest(boolean interrupt, boolean differentPriorities) {
        // Используем конструктор без параметров
        Task task = new Task();
        int taskCount = 100;
        task.setTaskCount(taskCount);

        System.out.println("Количество заданий: " + task.getTaskCount());
        System.out.println("Прерывание: " + (interrupt ? "включено (через 50 мс)" : "выключено"));
        System.out.println("Разные приоритеты: " + (differentPriorities ? "включены" : "выключены"));

        // Создаем ReadWriteSemaphore
        ReadWriteSemaphore semaphore = new ReadWriteSemaphore();

        // Создаем потоки с правильными параметрами
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        if (differentPriorities) {
            generator.setPriority(Thread.MAX_PRIORITY);
            integrator.setPriority(Thread.MIN_PRIORITY);
            System.out.println("Приоритет Generator: " + generator.getPriority());
            System.out.println("Приоритет Integrator: " + integrator.getPriority());
        }

        System.out.println("Запуск потоков...");

        // Запоминаем время начала
        long startTime = System.currentTimeMillis();

        generator.start();
        integrator.start();

        try {
            if (interrupt) {
                // Ждем 50 мс и прерываем
                Thread.sleep(50);

                System.out.println("\nПрерываю потоки через 50 мс...");
                generator.interrupt();
                integrator.interrupt();
            }

            // Ждём завершения потоков (с таймаутом 10 секунд для полного выполнения)
            generator.join(10000);
            integrator.join(10000);

            // Проверяем, завершились ли потоки
            if (generator.isAlive()) {
                System.out.println("Предупреждение: Generator все еще работает после таймаута");
                generator.interrupt();
            }
            if (integrator.isAlive()) {
                System.out.println("Предупреждение: Integrator все еще работает после таймаута");
                integrator.interrupt();
            }

            // Даем дополнительное время для завершения
            if (generator.isAlive() || integrator.isAlive()) {
                Thread.sleep(100);
            }

        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Общее время выполнения: " + (endTime - startTime) + " мс");

        // Получаем количество обработанных задач
        int processedCount = integrator.getProcessedCount();
        System.out.println("Обработано задач Integrator'ом: " + processedCount + " из " + taskCount);

        if (!interrupt) {
            // Проверяем, что все задачи обработаны
            if (processedCount == taskCount) {
                System.out.println(" Все задачи успешно обработаны!");
            } else if (processedCount > 0) {
                System.out.println(" Обработано " + processedCount + " из " + taskCount + " задач");
            } else {
                System.out.println(" Задачи не были обработаны");
            }
        } else {
            System.out.println("При прерывании обработано: " + processedCount + " задач");
        }

        System.out.println("Статус Generator: " + (generator.isAlive() ? "активен" : "завершен"));
        System.out.println("Статус Integrator: " + (integrator.isAlive() ? "активен" : "завершен"));
        System.out.println("Прерваны: Generator=" + generator.isInterrupted() +
                ", Integrator=" + integrator.isInterrupted());
    }
}