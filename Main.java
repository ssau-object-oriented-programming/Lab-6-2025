import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;
import threads.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Тестирование метода интегрирования ===");

        // 1. Создаем экспоненту
        Function expFunction = new Exp();

        // 2. Теоретическое значение интеграла от 0 до 1: e^1 - e^0 = e - 1 ≈ 1.718281828459045
        double theoreticalValue = Math.E - 1;
        System.out.printf("Теоретическое значение интеграла exp(x) от 0 до 1: %.15f%n", theoreticalValue);

        // 3. Тестируем с разными шагами
        double[] steps = {1.0, 0.5, 0.1, 0.05, 0.01, 0.005, 0.001, 0.0005, 0.0001, 0.00005, 0.00001};

        System.out.println("\nРезультаты интегрирования с разными шагами:");
        System.out.println("Шаг\t\tЗначение интеграла\t\tПогрешность");
        System.out.println("--------------------------------------------------------------");

        for (double step : steps) {
            try {
                double integralValue = Functions.integrate(expFunction, 0, 1, step);
                double error = Math.abs(integralValue - theoreticalValue);
                System.out.printf("%.5f\t\t%.15f\t\t%.15f%n", step, integralValue, error);
            } catch (Exception e) {
                System.out.println("Ошибка при шаге " + step + ": " + e.getMessage());
            }
        }

        // 4. Определяем шаг для точности в 7 знаке после запятой
        System.out.println("\n=== Поиск шага для точности 1e-7 ===");

        double targetPrecision = 1e-7;
        double currentStep = 0.1;
        double bestStep = currentStep;
        boolean found = false;

        for (int i = 0; i < 20; i++) {
            try {
                double integralValue = Functions.integrate(expFunction, 0, 1, currentStep);
                double error = Math.abs(integralValue - theoreticalValue);

                System.out.printf("Шаг: %.10f, Ошибка: %.15f", currentStep, error);

                if (error < targetPrecision) {
                    bestStep = currentStep;
                    found = true;
                    break;
                } else {
                    System.out.println();
                }

                currentStep /= 2.0;
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                break;
            }
        }

        if (found) {
            System.out.printf("\nМинимальный шаг для точности 1e-7: %.10f%n", bestStep);
            System.out.printf("При этом шаге интеграл: %.15f%n",
                    Functions.integrate(expFunction, 0, 1, bestStep));
        } else {
            System.out.println("Не удалось достичь требуемой точности с доступными шагами");
        }

        // 5. Дополнительные тесты с другими функциями
        System.out.println("\n=== Тестирование с другими функциями ===");

        // Синус на отрезке от 0 до π
        Function sinFunction = new Sin();
        try {
            double sinIntegral = Functions.integrate(sinFunction, 0, Math.PI, 0.001);
            System.out.printf("Интеграл sin(x) от 0 до π: %.10f (теоретическое: 2.0)%n", sinIntegral);
        } catch (Exception e) {
            System.out.println("Ошибка при интегрировании синуса: " + e.getMessage());
        }

        // Проверка обработки ошибок
        System.out.println("\n=== Проверка обработки ошибок ===");

        // 1. Выход за границы области определения
        Function logFunction = new Log(2);
        try {
            double result = Functions.integrate(logFunction, -1, 1, 0.1);
            System.out.println("Этот код не должен выполниться");
        } catch (IllegalArgumentException e) {
            System.out.println("Поймано ожидаемое исключение: " + e.getMessage());
        }

        // 2. Некорректный шаг
        try {
            double result = Functions.integrate(expFunction, 0, 1, 0);
            System.out.println("Этот код не должен выполниться");
        } catch (IllegalArgumentException e) {
            System.out.println("Поймано ожидаемое исключение: " + e.getMessage());
        }

        // 3. Некорректные границы
        try {
            double result = Functions.integrate(expFunction, 1, 0, 0.1);
            System.out.println("Этот код не должен выполниться");
        } catch (IllegalArgumentException e) {
            System.out.println("Поймано ожидаемое исключение: " + e.getMessage());
        }

        // Вызываем метод nonThread() для тестирования
        System.out.println("=== Запуск последовательной версии программы ===");
        nonThread();
    }

    public static void nonThread() {
        // Создаем объект задания
        Task task = new Task();

        // Устанавливаем количество выполняемых заданий (минимум 100)
        int taskCount = 150;
        task.setTaskCount(taskCount);

        System.out.println("Количество заданий: " + taskCount);
        System.out.println("------------------------------------------------");

        // Счетчик успешно выполненных задач
        int successfulTasks = 0;

        for (int i = 0; i < taskCount; i++) {
            try {
                // 1. Создаем логарифмическую функцию со случайным основанием от 1 до 10
                double base = 1.0 + Math.random() * 9.0;
                if (Math.abs(base - 1.0) < 1e-10) {
                    base = 1.5;
                }
                Function logFunction = new Log(base);

                // 2. Левая граница области интегрирования (от 0 до 100)
                double leftBorder = Math.random() * 100.0;

                // 3. Правая граница области интегрирования (от 100 до 200)
                double rightBorder = 100.0 + Math.random() * 100.0;

                // Убедимся, что левая граница меньше правой
                if (leftBorder >= rightBorder) {
                    double temp = leftBorder;
                    leftBorder = rightBorder;
                    rightBorder = temp;
                }

                // Проверяем, что левая граница > 0
                if (leftBorder <= 0) {
                    leftBorder = 0.1;
                }

                // 4. Шаг дискретизации (от 0 до 1, но > 0)
                double step = Math.random();
                if (step <= 0) {
                    step = 0.01;
                }

                // 5. Выводим сообщение о параметрах задачи
                System.out.printf("Задача %d: Source %.4f %.4f %.4f (основание логарифма: %.4f)%n",
                        i + 1, leftBorder, rightBorder, step, base);

                // 6. Вычисляем значение интеграла
                try {
                    double integralResult = Functions.integrate(logFunction, leftBorder, rightBorder, step);

                    // 7. Выводим результат
                    System.out.printf("Задача %d: Result %.4f %.4f %.4f %.8f%n",
                            i + 1, leftBorder, rightBorder, step, integralResult);

                    successfulTasks++;

                } catch (IllegalArgumentException e) {
                    System.out.printf("Задача %d: Ошибка интегрирования - %s%n",
                            i + 1, e.getMessage());
                }

                // Небольшая пауза для наглядности (можно убрать)
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

            } catch (IllegalArgumentException e) {
                System.out.printf("Задача %d: Ошибка создания задачи - %s%n",
                        i + 1, e.getMessage());
            }
        }

        // Итоговая статистика
        System.out.println("\n=== Итоговая статистика ===");
        System.out.printf("Всего задач: %d%n", taskCount);
        System.out.printf("Успешно выполнено: %d%n", successfulTasks);
        System.out.printf("Неудачных: %d%n", taskCount - successfulTasks);
    }

    public static void simpleThreads() {
        // Создаем объект задания
        Task task = new Task();

        // Устанавливаем количество выполняемых заданий (минимум 100)
        int taskCount = 120;
        task.setTaskCount(taskCount);

        System.out.println("Количество заданий: " + taskCount);
        System.out.println("------------------------------------------------");

        // Создаем потоки
        Thread generatorThread = new Thread(new SimpleGenerator(task), "Generator");
        Thread integratorThread = new Thread(new SimpleIntegrator(task), "Integrator");

        // Устанавливаем приоритеты
        generatorThread.setPriority(Thread.NORM_PRIORITY);
        integratorThread.setPriority(Thread.NORM_PRIORITY);

        // Запускаем потоки
        generatorThread.start();
        integratorThread.start();

        // Ждем завершения потоков
        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
            Thread.currentThread().interrupt();
        }

        System.out.println("\n=== Оба потока завершили работу ===");
    }

    public static void complicatedThreads() {
        System.out.println("=== Тест 1: Обычный запуск ===");
        testComplicatedThreads(false, false);

        System.out.println("\n=== Тест 2: С разными приоритетами ===");
        testComplicatedThreads(true, false);

        System.out.println("\n=== Тест 3: С прерыванием через 50 мс ===");
        testComplicatedThreads(false, true);
    }

    private static void testComplicatedThreads(boolean useDifferentPriorities, boolean interruptAfterDelay) {
        // Создаем объект задания
        Task task = new Task();

        // Устанавливаем количество выполняемых заданий
        int taskCount = 120;
        task.setTaskCount(taskCount);

        System.out.println("Количество заданий: " + taskCount);
        System.out.println("Использование разных приоритетов: " + useDifferentPriorities);
        System.out.println("Прерывание через 50 мс: " + interruptAfterDelay);
        System.out.println("------------------------------------------------");

        // Создаем семафор
        ReadWriteSemaphore semaphore = new ReadWriteSemaphore();

        // Создаем потоки
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        // Устанавливаем приоритеты
        if (useDifferentPriorities) {
            generator.setPriority(Thread.MAX_PRIORITY);
            integrator.setPriority(Thread.MIN_PRIORITY);
            System.out.println("Приоритеты: Generator=" + generator.getPriority() +
                    ", Integrator=" + integrator.getPriority());
        } else {
            generator.setPriority(Thread.NORM_PRIORITY);
            integrator.setPriority(Thread.NORM_PRIORITY);
        }

        // Запускаем потоки
        long startTime = System.currentTimeMillis();
        generator.start();
        integrator.start();

        if (interruptAfterDelay) {
            try {
                // Ждем 50 миллисекунд
                Thread.sleep(50);

                // Прерываем потоки
                System.out.println("\nОсновной поток: Прерываю потоки через 50 мс...");
                generator.interrupt();
                integrator.interrupt();

            } catch (InterruptedException e) {
                System.out.println("Основной поток был прерван");
                Thread.currentThread().interrupt();
            }
        }

        // Ждем завершения потоков
        try {
            generator.join(5000);
            integrator.join(5000);

            if (generator.isAlive()) {
                System.out.println("Generator все еще работает после таймаута, прерываю...");
                generator.interrupt();
            }

            if (integrator.isAlive()) {
                System.out.println("Integrator все еще работает после таймаута, прерываю...");
                integrator.interrupt();
            }

        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван во время ожидания");
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Выводим статистику
        System.out.println("\n=== Статистика выполнения ===");
        System.out.println("Общее время выполнения: " + duration + " мс");
        System.out.println("Состояние Generator: " + (generator.isAlive() ? "жив" : "завершен"));
        System.out.println("Состояние Integrator: " + (integrator.isAlive() ? "жив" : "завершен"));
        System.out.println("Прерваны: Generator=" + generator.isInterrupted() +
                ", Integrator=" + integrator.isInterrupted());

        // Получаем количество обработанных задач
        int processedCount = integrator.getProcessedCount();
        System.out.println("Обработано задач Integrator'ом: " + processedCount + " из " + taskCount);
    }
}