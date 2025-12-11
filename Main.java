import functions.*;
import functions.basic.*;
import java.util.Random;
import threads.*;

public class Main {
    public static void main(String[] args) {
        Function exp = new Exp();
        double leftX = 0.0;
        double rightX = 1.0;
        double step = 0.1;

        double integral = Functions.integrate(exp, leftX, rightX, step);
        double theoreticalIntegral = Math.exp(1.0) - Math.exp(0.0);

        System.out.println("Тест 1: Интегрирование экспоненты");
        System.out.println("Интеграл по шагам " + step + ": " + integral);
        System.out.println("Теоретический интеграл: " + theoreticalIntegral);
        System.out.println("Разница: " + Math.abs(integral - theoreticalIntegral));

        // Поиск шага для точности 1e-7
        double delta = 1e-7;
        double currentStep = step;
        boolean fit = false;
        
        System.out.println("\nПоиск шага для точности 1e-7:");
        for (int i = 0; i < 100; i++) {
            integral = Functions.integrate(exp, leftX, rightX, currentStep);
            double difference = Math.abs(integral - theoreticalIntegral);
            System.out.printf("Шаг = %e, Интеграл = %.8f, Разность = %e%n", 
                currentStep, integral, difference);

            if(difference < delta) {
                System.out.println("\n✓ Delta= 1e-7 достигается с шагом " + currentStep);
                fit = true;
                break;
            }
            currentStep /= 2.0;
        }

        if (!fit) {
            System.out.println("\nТочность не достигается" + step);
        }
        
        System.out.println("\n" + "=".repeat(50));
        
        // Тест 2: Последовательная версия
        //System.out.println("\n Тест 2: Последовательная версия ");
        //nonThread();
        
        System.out.println("\n" + "=".repeat(50));
        
        // Тест 3: Простая многопоточная версия
        //System.out.println("\n Тест 3: Простая многопоточная версия ");
        //simpleThreads();
        
        System.out.println("\n" + "=".repeat(50));
        
        // Тест 4: Версия с семафором
        System.out.println("\n Тест 4: Версия с семафором ");
        complicatedThreads();
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println(" Все тесты завершены ");
    }

    public static void nonThread() {
        Random random = new Random();
        Task task = new Task();
        int taskCount = 100 + random.nextInt(100);
        task.setTaskCount(taskCount);
        
        System.out.println("Количество заданий: " + taskCount);
        
        int successfulTasks = 0;
        int failedTasks = 0;
        
        for (int i = 0; i < taskCount; i++) {
            // функция логарифма с основанием (1;10)
            double base = 1.0 + 9.0 * random.nextDouble(); 
            Function logFunction = new Log(base);
            task.setFunction(logFunction);
            
            // Левая граница (0; 100)
            double left = 100.0 * random.nextDouble(); 
            task.setLeftBorder(left);
            
            // Правая граница (100; 200)
            double right = 100.0 + 100.0 * random.nextDouble(); 
            task.setRightBorder(right);
            
            // Шаг дискретизации (0; 1)
            double step = random.nextDouble(); 
            task.setStep(step);
            System.out.printf("Source %.4f %.4f %.4f%n", left, right, step);
            
            try {    
                double integral = Functions.integrate(logFunction, left, right, step);
                
                System.out.printf("Result %.4f %.4f %.4f %.8f%n", 
                    left, right, step, integral);
                
                successfulTasks++;
                
            } catch (IllegalArgumentException e) {
                System.out.printf("Result Ошибка: %s%n", e.getMessage());
                failedTasks++;
            } catch (Exception e) {
                System.out.printf("Ошибка в задании %d: %s%n", i + 1, e.getMessage());
                failedTasks++;
            }
        }
        
        // Вывод статистики
        System.out.println("\nСтатистика выполнения:");
        System.out.println("  Успешно выполнено: " + successfulTasks);
        System.out.println("  Не удалось выполнить: " + failedTasks);
        System.out.println("  Всего заданий: " + taskCount);
        
        if (taskCount > 0) {
            double successRate = (successfulTasks * 100.0) / taskCount;
            System.out.printf("  Процент успеха: %.1f%%%n", successRate);
        }
    }

    public static void simpleThreads() {
        Task task = new Task();
        Random random = new Random();
        int taskCount = 100 + random.nextInt(100);
        task.setTaskCount(taskCount);

        System.out.println("Запуск простой многопоточной версии");
        System.out.println("Количество заданий: " + taskCount);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        // Установка приоритетов
        generatorThread.setPriority(Thread.NORM_PRIORITY);
        integratorThread.setPriority(Thread.NORM_PRIORITY);
        
        System.out.println("Приоритеты потоков:");
        System.out.println("  Генератор: " + generatorThread.getPriority());
        System.out.println("  Интегратор: " + integratorThread.getPriority());

        // Запуск потоков
        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
            System.out.println("Потоки успешно завершили работу");
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван: " + e.getMessage());
        }
    }

    public static void complicatedThreads() {
        System.out.println("Запуск версии с семафором");
        
        Task task = new Task();
        Random random = new Random();
        
        int taskCount = 100 + random.nextInt(100);
        task.setTaskCount(taskCount);
        System.out.println("Количество заданий: " + taskCount);

        java.util.concurrent.Semaphore dataReady = new java.util.concurrent.Semaphore(0);
        java.util.concurrent.Semaphore dataProcessed = new java.util.concurrent.Semaphore(1);

        Generator generator = new Generator(task, dataReady, dataProcessed);
        Integrator integrator = new Integrator(task, dataReady, dataProcessed);

        // Установка приоритетов
        generator.setPriority(Thread.NORM_PRIORITY);
        integrator.setPriority(Thread.NORM_PRIORITY);
        
        System.out.println("Приоритеты потоков:");
        System.out.println("  Генератор: " + generator.getPriority());
        System.out.println("  Интегратор: " + integrator.getPriority());

        generator.start();
        integrator.start();

        try {
            // Ждем 50 мс
            Thread.sleep(50);
            
            System.out.println("\nОсновной поток: Прерываю потоки через 50 мс...");
            
            // Прерываем потоки
            generator.interrupt();
            integrator.interrupt();
            
            // Ждем завершения потоков
            generator.join();
            integrator.join();
            
            System.out.println("Потоки корректно завершены после прерывания");
            
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван: " + e.getMessage());
            
            generator.interrupt();
            integrator.interrupt();
            
            try {
                generator.join(1000);
                integrator.join(1000);
            } catch (InterruptedException e2) {
                System.out.println("Основной поток прерван при ожидании завершения потоков");
            }
        }
    }
}