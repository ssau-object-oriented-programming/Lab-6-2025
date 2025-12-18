import functions.Function;
import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНАЯ РАБОТА №6 ===");
        
        System.out.println("\n--- ЗАДАНИЕ 1: Метод интегрирования ---");
        testIntegration();
        
        System.out.println("\n--- ЗАДАНИЕ 2: Последовательная версия ---");
        nonThread();
        
        System.out.println("\n--- ЗАДАНИЕ 3: Простые потоки ---");
        simpleThreads();
        
        System.out.println("\n--- ЗАДАНИЕ 4: Потоки с семафором ---");
        complicatedThreads();
    }
    
    private static void testIntegration() {
        try {
            Function exp = new Exp();
            double theoretical = Math.E - 1;
            
            System.out.println("Интеграл exp(x) от 0 до 1:");
            System.out.printf("Теоретическое значение: %.10f\n", theoretical);
            
            double step = 1.0;
            double error = 1.0;
            
            System.out.println("Поиск шага для точности 1e-7:");
            while (error > 1e-7) {
                double result = Functions.integrate(exp, 0, 1, step);
                error = Math.abs(result - theoretical);
                System.out.printf("Шаг=%.10f, результат=%.10f, ошибка=%.10f\n",
                    step, result, error);
                
                if (error <= 1e-7) {
                    System.out.printf("Шаг %.10f обеспечивает точность 1e-7\n", step);
                    break;
                }
                step /= 2.0;
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
    
    private static void nonThread() {
        Task task = new Task(100);
        
        for (int i = 0; i < task.getTasksCount(); i++) {
            double base = 1.0 + Math.random() * 9.0;
            Function logFunc = new Log(base);
            
            double leftX = Math.random() * 100.0;
            double rightX = 100.0 + Math.random() * 100.0;
            double step = Math.random();
            
            task.setFunction(logFunc);
            task.setLeftX(leftX);
            task.setRightX(rightX);
            task.setStep(step);
            
            System.out.printf("Source %.2f %.2f %.4f\n", leftX, rightX, step);
            
            try {
                double result = Functions.integrate(logFunc, leftX, rightX, step);
                System.out.printf("Result %.2f %.2f %.4f %.6f\n", 
                    leftX, rightX, step, result);
            } catch (Exception e) {
                System.out.printf("Error: %s\n", e.getMessage());
            }
            
            task.next();
        }
        System.out.println("Обработано 100 заданий");
    }
    
    private static void simpleThreads() {
        Task task = new Task(100);
        
        Thread generator = new Thread(new SimpleGenerator(task));
        Thread integrator = new Thread(new SimpleIntegrator(task));
        
        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);
        
        System.out.println("Приоритет генератора: MAX");
        System.out.println("Приоритет интегратора: MIN");
        
        generator.start();
        integrator.start();
        
        try {
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Потоки прерваны");
        }
        
        System.out.println("Оба потока завершены");
    }
    
    private static void complicatedThreads() {
        Task task = new Task(100);
        Semaphore semaphore = new Semaphore();
        
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);
        
        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);
        
        System.out.println("Приоритет генератора: MAX");
        System.out.println("Приоритет интегратора: MIN");
        
        generator.start();
        integrator.start();
        
        try {
            // УВЕЛИЧИВАЕМ до 2000 мс (2 секунды)!
            Thread.sleep(2000);
            
            generator.interrupt();
            integrator.interrupt();
            
            generator.join();
            integrator.join();
            
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван");
        }
        
        System.out.println("Потоки с семафором завершены");
        System.out.println("Прерывание через 2000 мс выполнено");
    }
}