import functions.FunctionPoint;
import functions.Functions;
import functions.InappropriateFunctionPointException;
import functions.TabulatedFunction;
import functions.TabulatedFunctions;

import java.util.Random;

import functions.ArrayTabulatedFunction;
import functions.ExternalizableArrayTabulatedFunction;
import functions.ExternalizableLinkedListTabulatedFunction;
import functions.LinkedListTabulatedFunction;
import functions.Function;

import functions.basic.*;
import functions.meta.*;
import threads.*;

public class Main {
    public static void main(String[] args) {
        // Экспонента
        /*Function exp = new Function() {
            public double getLeftDomainBorder() { return -1000; }
            public double getRightDomainBorder() { return 1000; }
            public double getFunctionValue(double x) { return Math.exp(x); }
        };
        
        double exact = Math.E - 1;
        System.out.println("Точное: " + exact);
        System.out.println();
        
        double h = 0.1;
        
        while (h > 0.0000001) {
            double calc = Functions.integral(exp, 0, 1, h);
            double diff = Math.abs(calc - exact);
            
            System.out.println("h=" + h + " -> " + calc + " (разница=" + diff + ")");
            
            if (diff < 0.0000001) {
                System.out.println("\nОтвет: нужен шаг h <= " + h);
                break;
            }
            
            h = h / 2;
        }

        //nonThread();
        // Тест 1: Генератор важнее
        System.out.println("=== Тест 1: Генератор с высоким приоритетом ===");
        Task task1 = new Task();
        task1.setTaskCount(10);
        
        Thread t1 = new Thread(new SimpleGenerator(task1));
        Thread t2 = new Thread(new SimpleIntegrator(task1));
        
        t1.setPriority(Thread.MAX_PRIORITY); // 10
        t2.setPriority(Thread.MIN_PRIORITY); // 1
        
        t1.start();
        t2.start();
        
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Тест 2: Интегратор важнее
        System.out.println("\n=== Тест 2: Интегратор с высоким приоритетом ===");
        Task task2 = new Task();
        task2.setTaskCount(10);
        
        Thread t3 = new Thread(new SimpleGenerator(task2));
        Thread t4 = new Thread(new SimpleIntegrator(task2));
        
        t3.setPriority(Thread.MIN_PRIORITY); // 1
        t4.setPriority(Thread.MAX_PRIORITY); // 10
        
        t3.start();
        t4.start();
        
        try {
            t3.join();
            t4.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        //simpleThreads();

        
         try {
            System.out.println("\n===== 4 задание Тест с приоритетами (Generator/Integrator) =====");
            complicatedThreads();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }*/
       System.out.println("=== ЗАДАНИЕ 1: Проверка метода интегрирования ===");
        testIntegration();
        
        System.out.println("\n=== ЗАДАНИЕ 2: Последовательная версия ===");
        nonThread();
        
        System.out.println("\n=== ЗАДАНИЕ 3: Простая многопоточная версия ===");
        simpleThreads();
        
        System.out.println("\n=== Тест с приоритетами (генератор важнее) ===");
        testPrioritiesGeneratorFirst();
        
        System.out.println("\n=== Тест с приоритетами (интегратор важнее) ===");
        testPrioritiesIntegratorFirst();
        
        System.out.println("\n=== ЗАДАНИЕ 4: Семафорная версия ===");
        try {
            complicatedThreads();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
       
    // ЗАДАНИЕ 1
    public static void testIntegration() {
        Function exp = new Function() {
                public double getLeftDomainBorder() { return -1000; }
                public double getRightDomainBorder() { return 1000; }
                public double getFunctionValue(double x) { return Math.exp(x); }
            };
            
            double exact = Math.E - 1;
            System.out.println("Точное: " + exact);
            System.out.println();
            
            double h = 0.1;
            
            while (h > 0.0000001) {
                double calc = Functions.integral(exp, 0, 1, h);
                double diff = Math.abs(calc - exact);
                
                System.out.println("h=" + h + " -> " + calc + " (разница=" + diff + ")");
                
                if (diff < 0.0000001) {
                    System.out.println("\nОтвет: нужен шаг h <= " + h);
                    break;
                }
                
                h = h / 2;
            }
        }

    //Заданеи 2 
    public static void nonThread() {
        System.out.println("Последовательное выполнение 10 заданий");
        
        Task task = new Task();
        task.setTaskCount(10);

        Random rand = new Random();
        
        for (int i = 1; i <= 10 /*100 */; i++) {
            // Генерируем параметры
            double base = 1.01 + rand.nextDouble() * 8.9;     // основание 1-10
            double left = rand.nextDouble() * 100;       // 0-100
            double right = 100 + rand.nextDouble() * 100; // 100-200
            double step = 0.1+ rand.nextDouble() * 0.99; // 0.001-1
            
            // Создаем функцию
            Function logFunc = new Log(base);

             // Заполняем задание
            task.setFunction(logFunc);
            task.setLeft(left);
            task.setRight(right);
            task.setStep(step);
            
            
            // Выводим параметры
            System.out.printf("Source <левая граница> <правая граница> <шаг дискретизации> %.2f %.2f %.4f\n", left, right, step);
            
            // Считаем интеграл
            double result;
            try {
                result = Functions.integral(logFunc, left, right, step);
            } catch (Exception e) {
                result = Double.NaN;
            }
            
            // Выводим результат
            System.out.printf("Result <левая граница> <правая граница> <шаг дискретизации> <результат интегрирования> %.2f %.2f %.4f %.6f\n", 
                left, right, step, result);
        }
        
    }


    // Задание 3
     public static void simpleThreads() {
       System.out.println("Многопоточная версия (10 заданий)");
    
        int taskCount = 10;

        for (int i = 0; i < taskCount; i++) {
            final int threadNumber = i;  // Create a final copy
            // Каждое задание в своем Task
            Task task = new Task();
            task.setTaskCount(1);
            
            // Поток-генератор (создает одно задание)
            Thread generator = new Thread(() -> {
                Random rand = new Random();
                double base = 1.1 + rand.nextDouble() * 8.9;
                double left = rand.nextDouble() * 100;
                double right = 100 + rand.nextDouble() * 100;
                double step = 0.001 + rand.nextDouble() * 0.999;
                
                task.setFunction(new Log(base));
                task.setLeft(left);
                task.setRight(right);
                task.setStep(step);
                
                System.out.printf("Generator [%d]: %.2f %.2f %.4f\n", 
                                threadNumber, left, right, step);
            });
            
            // Поток-интегратор (обрабатывает одно задание)
            Thread integrator = new Thread(() -> {
                try {
                    // Ждем немного на всякий случай
                    Thread.sleep(50);
                    
                    double result = Functions.integral(
                        task.getFunction(),
                        task.getLeft(),
                        task.getRight(),
                        task.getStep()
                    );
                    
                    System.out.printf("Integrator [%d]: %.2f %.2f %.4f %.6f\n", 
                                    threadNumber, task.getLeft(), task.getRight(), 
                                    task.getStep(), result);
                } catch (Exception e) {
                    System.out.printf("Integrator [%d]: ошибка\n", threadNumber);
                }
            });
            
            // Запускаем и ждем
            generator.start();
            integrator.start();
            
            try {
                generator.join();
                integrator.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            System.out.println(); // пустая строка
        }
    }

    // Тест с приоритетами (генератор важнее)
    public static void testPrioritiesGeneratorFirst() {
        System.out.println("=== Тест 1: Генератор с высоким приоритетом ===");
        Task task1 = new Task();
        task1.setTaskCount(10);
        
        Thread t1 = new Thread(new SimpleGenerator(task1));
        Thread t2 = new Thread(new SimpleIntegrator(task1));
        
        t1.setPriority(Thread.MAX_PRIORITY); // 10
        t2.setPriority(Thread.MIN_PRIORITY); // 1
        
        t1.start();
        t2.start();
        
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    // Тест с приоритетами (интегратор важнее)
    public static void testPrioritiesIntegratorFirst() {
        System.out.println("\n=== Тест 2: Интегратор с высоким приоритетом ===");
        Task task2 = new Task();
        task2.setTaskCount(10);
        
        Thread t3 = new Thread(new SimpleGenerator(task2));
        Thread t4 = new Thread(new SimpleIntegrator(task2));
        
        t3.setPriority(Thread.MIN_PRIORITY); // 1
        t4.setPriority(Thread.MAX_PRIORITY); // 10
        
        t3.start();
        t4.start();
        
        try {
            t3.join();
            t4.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    //Задание 4 
    public static void complicatedThreads() throws InterruptedException {
        System.out.println("\n=== complicatedThreads() ===");
    
    Task task = new Task();
    Random random = new Random();
    
    // Устанавливаем количество заданий
    int taskCount = 100;
    task.setTaskCount(taskCount);
    System.out.println("Количество заданий: " + taskCount);

    // Создаем семафоры
    java.util.concurrent.Semaphore dataReady = new java.util.concurrent.Semaphore(0);
    java.util.concurrent.Semaphore dataProcessed = new java.util.concurrent.Semaphore(1);
    
    Generator generator = new Generator(task, dataReady, dataProcessed);
    Integrator integrator = new Integrator(task, dataReady, dataProcessed);
    
    System.out.println("Запускаю потоки...");
    long startTime = System.currentTimeMillis();
    generator.start();
    integrator.start();
    
    // Ждем 50 миллисекунд
    Thread.sleep(200);
    
    System.out.println("\n[MAIN] Прошло 200 мс, прерываю потоки...");
    long elapsedTime = System.currentTimeMillis() - startTime;
    System.out.println("Фактическое время работы: " + elapsedTime + " мс");
    
    // Прерываем потоки
    generator.interrupt();
    integrator.interrupt();
    
    // Освобождаем семафоры чтобы потоки могли выйти из tryAcquire
    dataReady.release();
    dataProcessed.release();
    
    // Ждем завершения потоков с таймаутом
    generator.join(100);
    integrator.join(100);
    
    // Если потоки все еще живы, принудительно останавливаем
    if (generator.isAlive() || integrator.isAlive()) {
        System.out.println("Потоки не завершились, принудительно останавливаю...");
        // Еще раз прерываем и освобождаем семафоры
        dataReady.release();
        dataProcessed.release();
        generator.interrupt();
        integrator.interrupt();
        
        Thread.sleep(10);
        
        generator.join(50);
        integrator.join(50);
    }
    
    System.out.println("complicatedThreads() завершен");
    }
}
