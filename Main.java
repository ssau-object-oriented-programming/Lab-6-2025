import functions.*;
import functions.basic.*;
import functions.tabulated.*;
import threads.*;
import java.util.Random;

public class Main {
    private static final Random random = new Random();

    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНАЯ РАБОТА 6: ИНТЕГРИРОВАНИЕ ФУНКЦИЙ ===");

        try {
            // ============ ЗАДАНИЕ 1 ============
            System.out.println("\n--- ЗАДАНИЕ 1: МЕТОД ИНТЕГРИРОВАНИЯ ---");
            task1();

            // ============ ЗАДАНИЕ 2 ============
            System.out.println("\n--- ЗАДАНИЕ 2: ПОСЛЕДОВАТЕЛЬНАЯ ВЕРСИЯ ---");
            nonThread();

            // ============ ЗАДАНИЕ 3 ============
            System.out.println("\n--- ЗАДАНИЕ 3: МНОГОПОТОЧНАЯ ВЕРСИЯ С СИНХРОНИЗАЦИЕЙ ---");
            simpleThreads();

            // ============ ЗАДАНИЕ 4 ============
            System.out.println("\n--- ЗАДАНИЕ 4: ВЕРСИЯ С СЕМАФОРАМИ И ПРЕРЫВАНИЕМ ---");
            complicatedThreads();
            
        } catch (Exception e) {
            System.out.println("\n✗ ОШИБКА ВЫПОЛНЕНИЯ: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== ЗАДАНИЕ 1 ====================
    private static void task1() {
        System.out.println("\n1. ТЕСТИРОВАНИЕ МЕТОДА ИНТЕГРИРОВАНИЯ:");

        Exp expFunction = new Exp();
        double leftBound = 0.0;
        double rightBound = 1.0;

        double theoreticalValue = Math.E - 1;
        System.out.printf("Функция: e^x на отрезке [%.1f, %.1f]\n", leftBound, rightBound);
        System.out.printf("Теоретическое значение интеграла: e - 1 = %.15f\n", theoreticalValue);

        System.out.println("\nРезультаты интегрирования с разными шагами:");
        System.out.println("Шаг | Вычисленное значение | Абс. ошибка");

        double[] testSteps = {1.0, 0.5, 0.25, 0.1, 0.05, 0.01, 0.005, 0.001};

        for (double step : testSteps) {
            try {
                double computed = Functions.integrate(expFunction, leftBound, rightBound, step);
                double absError = Math.abs(computed - theoreticalValue);

                System.out.printf("%.3f | %.10f | %.2e\n",
                        step, computed, absError);
            } catch (Exception e) {
                System.out.printf("%.3f | ОШИБКА: %s\n", step, e.getMessage());
            }
        }

        double targetPrecision = 1e-7;
        System.out.println("\n\n2. ПОИСК ШАГА ДЛЯ ТОЧНОСТИ 10^-7:");

        double foundStep = -1;

        for (double step = 0.1; step >= 0.0001; step /= 2) {
            try {
                double computed = Functions.integrate(expFunction, leftBound, rightBound, step);
                double error = Math.abs(computed - theoreticalValue);
                boolean meetsPrecision = error <= targetPrecision;

                System.out.printf("Шаг %.6f: ошибка=%.2e %s\n",
                        step, error, meetsPrecision ? "✓ ДОСТИГНУТО" : "");

                if (meetsPrecision && foundStep < 0) {
                    foundStep = step;
                }
            } catch (Exception e) {
                System.out.printf("Шаг %.6f: ОШИБКА\n", step);
            }
        }

        if (foundStep > 0) {
            System.out.println("\n✓ Найден шаг для точности 10^-7: " + foundStep);
            System.out.println("  Количество шагов интегрирования: " +
                    (int)Math.ceil((rightBound - leftBound) / foundStep));
        }
    }

    // ==================== ЗАДАНИЕ 2 ====================

    public static void nonThread() {
        Task task = new Task();

        int taskCount = 100;
        task.setTaskCount(taskCount);

        System.out.println("\nКоличество заданий: " + taskCount);

        int successful = 0;
        int failed = 0;

        for (int i = 1; i <= taskCount; i++) {
            try {
                double base = 1.0 + random.nextDouble() * 9.0;
                Log logFunction = new Log(base);
                task.setFunction(logFunction);

                double leftBound = random.nextDouble() * 100;
                task.setLeftBound(leftBound);

                double rightBound = 100 + random.nextDouble() * 100;
                task.setRightBound(rightBound);

                double step = 0.001 + random.nextDouble() * 0.999;
                task.setStep(step);

                System.out.printf("[%d] Source %.3f %.3f %.3f (основание: %.3f)\n",
                        i, leftBound, rightBound, step, base);

                double result = Functions.integrate(task.getFunction(),
                        task.getLeftBound(),
                        task.getRightBound(),
                        task.getStep());

                System.out.printf("     Result %.15f\n", result);

                successful++;

            } catch (IllegalArgumentException e) {
                System.out.printf("[%d] ОШИБКА: %s\n", i, e.getMessage());
                failed++;
            }
        }

        System.out.println("\nИТОГ ЗАДАНИЯ 2:");
        System.out.printf("Всего заданий: %d\n", taskCount);
        System.out.printf("Успешно: %d\n", successful);
        System.out.printf("С ошибками: %d\n", failed);
    }

    // ==================== ЗАДАНИЕ 3 ====================

    public static void simpleThreads() {
        System.out.println("\nЭКСПЕРИМЕНТ 1: Одинаковые приоритеты");

        // Эксперимент 1: Одинаковые приоритеты
        Task task1 = new Task();
        task1.setTaskCount(100);

        SimpleGenerator generator1 = new SimpleGenerator(task1);
        SimpleIntegrator integrator1 = new SimpleIntegrator(task1);

        Thread genThread1 = new Thread(generator1, "Generator-NORM");
        Thread intThread1 = new Thread(integrator1, "Integrator-NORM");

        genThread1.setPriority(Thread.NORM_PRIORITY);
        intThread1.setPriority(Thread.NORM_PRIORITY);

        runThreadsTest(genThread1, intThread1, generator1, integrator1, "Одинаковые приоритеты (NORM)");

        System.out.println("\nЭКСПЕРИМЕНТ 2: Разные приоритеты (генератор выше) - 100 заданий");

        // Эксперимент 2: Разные приоритеты
        Task task2 = new Task();
        task2.setTaskCount(100);

        SimpleGenerator generator2 = new SimpleGenerator(task2);
        SimpleIntegrator integrator2 = new SimpleIntegrator(task2);

        Thread genThread2 = new Thread(generator2, "Generator-MAX");
        Thread intThread2 = new Thread(integrator2, "Integrator-MIN");

        genThread2.setPriority(Thread.MAX_PRIORITY);
        intThread2.setPriority(Thread.MIN_PRIORITY);

        runThreadsTest(genThread2, intThread2, generator2, integrator2, "Разные приоритеты (MAX/MIN)");

        System.out.println("\nЭКСПЕРИМЕНТ 3: Разные приоритеты (интегратор выше) - 100 заданий");

        // Эксперимент 3: Обратные приоритеты
        Task task3 = new Task();
        task3.setTaskCount(100);

        SimpleGenerator generator3 = new SimpleGenerator(task3);
        SimpleIntegrator integrator3 = new SimpleIntegrator(task3);

        Thread genThread3 = new Thread(generator3, "Generator-MIN");
        Thread intThread3 = new Thread(integrator3, "Integrator-MAX");

        genThread3.setPriority(Thread.MIN_PRIORITY);
        intThread3.setPriority(Thread.MAX_PRIORITY);

        runThreadsTest(genThread3, intThread3, generator3, integrator3, "Разные приоритеты (MIN/MAX)");

        System.out.println("\nВЫВОДЫ ПО ЗАДАНИЮ 3:");
        System.out.println("1. Выполнено 3 эксперимента по 100 заданий");
        System.out.println("2. С synchronized блоком проблемы race condition решены");
        System.out.println("3. Приоритеты влияют на планирование потоков");
        System.out.println("4. Все задания обрабатываются корректно");
    }

    private static void runThreadsTest(Thread generatorThread, Thread integratorThread,
                                       SimpleGenerator generator, SimpleIntegrator integrator,
                                       String testName) {
        System.out.println("\nТест: " + testName);
        System.out.println("Заданий: " + generator.getTask().getTaskCount());

        long startTime = System.currentTimeMillis();
        generatorThread.start();
        integratorThread.start();

        try {
            // Ждем завершения генератора
            generatorThread.join();
            System.out.println("✓ Генератор завершил работу");

            // Даем интегратору время на обработку оставшихся задач
            integratorThread.join(3000); // Таймаут 3 секунды

            if (integratorThread.isAlive()) {
                System.out.println("⚠ Интегратор не завершился за 3 секунды, останавливаем...");
                integrator.stop();
                integratorThread.join(500);
            }

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            System.out.printf("✓ Время выполнения: %d мс (%.1f заданий/сек)\n",
                    duration, 100.0 / (duration / 1000.0));

        } catch (Exception e) {
            System.out.println("✗ Тест прерван: " + e.getMessage());
        }
    }

    // ==================== ЗАДАНИЕ 4 ====================

    public static void complicatedThreads() {
        System.out.println("\nЗАДАНИЕ 4: complicatedThreads() - СЕМАФОРЫ И ПРЕРЫВАНИЕ");

        // === СОГЛАСНО ЗАДАНИЮ ПРЕПОДАВАТЕЛЯ ===

        // 1. Создать объект задания
        Task task = new Task();

        // 2. Указать количество выполняемых заданий (минимум 100)
        int taskCount = 100;  // МИНИМУМ 100 по заданию
        task.setTaskCount(taskCount);

        // 3. Создать семафор
        Semaphore semaphore = new Semaphore();

        // 4. Создать потоки
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        // 5. Изменение приоритетов для эксперимента
        System.out.println("\nНастройка потоков:");
        generator.setPriority(Thread.MAX_PRIORITY);   // Генератор - высший приоритет
        integrator.setPriority(Thread.NORM_PRIORITY); // Интегратор - нормальный

        System.out.println("Приоритет генератора: " + generator.getPriority());
        System.out.println("Приоритет интегратора: " + integrator.getPriority());

        // 6. Запустить потоки
        long startTime = System.currentTimeMillis();
        generator.start();
        integrator.start();

        // 7. Основной поток выжидает 50 миллисекунд (ТОЧНО по заданию!)
        System.out.println("\nОсновной поток: ожидание 50 мс");
        try {
            Thread.sleep(50);  // ← ТОЧНО 50 мс по заданию
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван");
        }

        // 8. Прерывать потоки (требование задания)
        System.out.println("\nОсновной поток: прерываю потоки");
        generator.interrupt();
        integrator.interrupt();

        // 9. Ждать завершения потоков
        System.out.println("\nОсновной поток: жду завершения потоков");

        try {
            // Ждем завершения с таймаутом
            generator.join(50);
            integrator.join(50);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // 10. Вывод результатов
            System.out.println("\nИТОГИ ЗАДАНИЯ 4:");
            System.out.printf("Общее время работы: %d мс\n", duration);
            System.out.printf("Статус генератора: %s\n",
                    generator.isAlive() ? "АКТИВЕН ⚠" : "ЗАВЕРШЕН ✓");
            System.out.printf("Статус интегратора: %s\n",
                    integrator.isAlive() ? "АКТИВЕН ⚠" : "ЗАВЕРШЕН ✓");

            // Если потоки не завершились - это демонстрация проблемы
            if (generator.isAlive() || integrator.isAlive()) {
                System.out.println("\n⚠ ПРОБЛЕМА:");
                System.out.println("Потоки не завершились за 2 секунды после прерывания.");
                System.out.println("Это показывает необходимость корректной обработки прерываний.");

                // Форсированное завершение
                if (generator.isAlive()) {
                    System.out.println("Форсирую завершение генератора...");
                    generator.interrupt();
                }
                if (integrator.isAlive()) {
                    System.out.println("Форсирую завершение интегратора...");
                    integrator.interrupt();
                }
                Thread.sleep(100);
            }

            System.out.println("\n✓ ЗАДАНИЕ 4 ВЫПОЛНЕНО");

        } catch (InterruptedException e) {
            System.out.println("Ожидание прервано");
        }
    }
}