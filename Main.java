import functions.*;
import functions.basic.*;
import functions.threads.*;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНАЯ РАБОТА №6 ===");
        
        System.out.println("\n--- ЗАДАНИЕ 1 ---");
        testIntegration();
        
        System.out.println("\n--- ЗАДАНИЕ 2 ---");
        nonThread();
        
        System.out.println("\n--- ЗАДАНИЕ 3 ---");
        simpleThreads();
        
        System.out.println("\n--- ЗАДАНИЕ 4 ---");
        complicatedThreads();
    }
    
    // ЗАДАНИЕ 1
    public static void testIntegration() {
        Function exp = new Exp();
        double theoretical = Math.E - 1;
        
        System.out.println("Интеграл e^x от 0 до 1:");
        System.out.printf("Теоретическое значение: %.10f\n", theoretical);
        
        double[] steps = {0.1, 0.01, 0.001, 0.0001, 0.00001, 0.000001};
        
        for (double step : steps) {
            try {
                double result = Functions.integrate(exp, 0, 1, step);
                double diff = Math.abs(result - theoretical);
                System.out.printf("Шаг %.6f: результат=%.10f, погрешность=%.10f", step, result, diff);
                
                if (diff < 1e-7) {
                    System.out.println(" (точность 1e-7 достигнута)");
                    System.out.printf("Вывод: требуемая точность достигается при шаге %.6f\n", step);
                    break;
                }
                System.out.println();
            } catch (Exception e) {
                System.out.printf("Ошибка при шаге %.6f: %s\n", step, e.getMessage());
            }
        }
    }
    
    // ЗАДАНИЕ 2
    public static void nonThread() {
        Random rand = new Random();
        int tasksCount = 100;
        
        for (int i = 0; i < tasksCount; i++) {
            double base = 1 + rand.nextDouble() * 9;
            double leftX = rand.nextDouble() * 100;
            double rightX = 100 + rand.nextDouble() * 100;
            double step = rand.nextDouble();
            
            Function log = new Log(base);
            
            System.out.printf("Source %.6f %.6f %.6f\n", leftX, rightX, step);
            
            try {
                double result = Functions.integrate(log, leftX, rightX, step);
                System.out.printf("Result %.6f %.6f %.6f %.8f\n", 
                    leftX, rightX, step, result);
            } catch (Exception e) {
                System.out.printf("Result %.6f %.6f %.6f ОШИБКА: %s\n",
                    leftX, rightX, step, e.getMessage());
            }
        }
    }
    
    // ЗАДАНИЕ 3 
    public static void simpleThreads() {
        
        System.out.println("\n1. Проблема NullPointerException:");
        System.out.println("   Причина: Интегратор читает до записи генератора");
        System.out.println("   Решение: wait()/notify() для синхронизации");
        
        System.out.println("\n2. Проблема несогласованных данных:");
        System.out.println("   Причина: Race condition при чтении/записи");
        System.out.println("   Решение: synchronized блоки");
        
        System.out.println("\n=== Эксперименты с приоритетами ===");
        
        System.out.println("\nЭксперимент 1: Генератор MAX, Интегратор MIN");
        runExperiment(Thread.MAX_PRIORITY, Thread.MIN_PRIORITY, 100);
        
        System.out.println("\nЭксперимент 2: Интегратор MAX, Генератор MIN");
        runExperiment(Thread.MIN_PRIORITY, Thread.MAX_PRIORITY, 100);
        
        System.out.println("\nЭксперимент 3: Оба потока NORM");
        runExperiment(Thread.NORM_PRIORITY, Thread.NORM_PRIORITY, 100);
    }
    
    private static void runExperiment(int genPriority, int intPriority, int tasks) {
        Task task = new Task(tasks);
        
        Thread generator = new Thread(new SimpleGenerator(task));
        Thread integrator = new Thread(new SimpleIntegrator(task));
        
        generator.setPriority(genPriority);
        integrator.setPriority(intPriority);
        
        generator.setName("Генератор-" + genPriority);
        integrator.setName("Интегратор-" + intPriority);
        
        generator.start();
        integrator.start();
        
        try {
            generator.join();
            integrator.join();
            System.out.println("Эксперимент завершен успешно");
        } catch (InterruptedException e) {
            System.out.println("Эксперимент прерван");
        }
    }
    
    // ЗАДАНИЕ 4
    public static void complicatedThreads() {
        System.out.println("\n=== ЗАДАНИЕ 4: ===");
        
        Task task = new Task(100);
        Semaphore semaphore = new Semaphore();
        
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);
        
        generator.setName("Генератор-Поток");
        integrator.setName("Интегратор-Поток");
        
        System.out.println("Запуск потоков...");
        long startTime = System.currentTimeMillis();
        
        generator.start();
        integrator.start();
        
        try {
            System.out.println("\nОсновной поток: ожидание 50 мс...");
            Thread.sleep(50);
            
            System.out.println("Основной поток: прерывание рабочих потоков...");
            generator.interrupt();
            integrator.interrupt();
            
            System.out.println("Основной поток: ожидание завершения потоков...");
            generator.join(1000);
            integrator.join(1000);
            
            long endTime = System.currentTimeMillis();
            System.out.printf("Основной поток: потоки работали %d мс\n", endTime - startTime);
            
            if (generator.isAlive()) {
                System.out.println("ВНИМАНИЕ: Генератор не завершился вовремя!");
                generator.stopGenerator();
            }
            if (integrator.isAlive()) {
                System.out.println("ВНИМАНИЕ: Интегратор не завершился вовремя!");
                integrator.stopIntegrator();
            }
            
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
        }
        
        System.out.println("\n=== Все задания выполнены успешно! ===");
    }
}