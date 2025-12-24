import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import java.util.Locale;
import java.util.Random;
import threads.*;

public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        
        // Задание 1: Проверка метода интегрирования
        System.out.println("=== Задание 1: Интеграл экспоненты ===");
        testIntegration();
        
        // Задание 2: Последовательное выполнение
        System.out.println("\n=== Задание 2: nonThread ===");
        nonThread();
        
        // Задание 3: Простые потоки
        System.out.println("\n=== Задание 3: simpleThreads ===");
        simpleThreads();
        
        // Задание 4: Сложные потоки
        System.out.println("\n=== Задание 4: complicatedThreads ===");
        complicatedThreads();
    }
    
    private static void testIntegration() {
        Exp exp = new Exp();
        double left = 0;
        double right = 1;
        double theoreticalValue = Math.E - 1;
        double step = 0.1;
        
        // Подбор шага для точности 1e-7
        while (step > 1e-10) {
            try {
                double calculated = Functions.integrate(exp, left, right, step);
                if (Math.abs(calculated - theoreticalValue) < 1e-7) {
                    System.out.printf("Точность 1e-7 достигнута при шаге: %.8f%n", step);
                    System.out.printf("Вычислено: %.9f, Теоретическое: %.9f%n", 
                            calculated, theoreticalValue);
                    return;
                }
                step /= 2;
            } catch (Exception e) {
                step /= 2;
            }
        }
        System.out.println("Не удалось достичь требуемой точности");
    }
    
    public static void nonThread() {
        Random random = new Random();
        Task task = new Task(100); // 100 заданий
        
        for (int i = 0; i < task.tasksCount; i++) {
            try {
                // Генерация данных
                double base = 1.1 + random.nextDouble() * 8.9;
                task.function = new Log(base);
                task.leftX = random.nextDouble() * 100;
                task.rightX = 100 + random.nextDouble() * 100;
                task.step = 0.001 + random.nextDouble() * 0.999;
                
                // Корректировка
                if (task.leftX < 0.001) task.leftX = 0.001;
                if (task.rightX <= task.leftX) task.rightX = task.leftX + 1.0;
                if (task.step > (task.rightX - task.leftX)) 
                    task.step = (task.rightX - task.leftX) / 10.0;
                
                System.out.printf("Source %.4f %.4f %.4f%n", 
                    task.leftX, task.rightX, task.step);
                
                double res = Functions.integrate(task.function, 
                    task.leftX, task.rightX, task.step);
                
                System.out.printf("Result %.4f %.4f %.4f %.6f%n", 
                    task.leftX, task.rightX, task.step, res);
                    
            } catch (Exception e) {
                System.out.printf("Ошибка в задании %d: %s%n", i + 1, e.getMessage());
            }
        }
    }
    
    public static void simpleThreads() {
        Task task = new Task(100);
        Thread generator = new Thread(new SimpleGenerator(task));
        Thread integrator = new Thread(new SimpleIntegrator(task));
        
        // Изменение приоритетов (опционально)
        generator.setPriority(Thread.NORM_PRIORITY);
        integrator.setPriority(Thread.MAX_PRIORITY);
        
        generator.start();
        integrator.start();
        
        try {
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    public static void complicatedThreads() {
    Task task = new Task(100);  // tasksCount передается в конструктор Task
    ReadWriteSemaphore semaphore = new ReadWriteSemaphore();
    
    // Теперь конструкторы принимают только task и semaphore
    Generator generator = new Generator(task, semaphore);
    Integrator integrator = new Integrator(task, semaphore);
    
    // Установка приоритетов (можно менять для тестирования)
    generator.setPriority(Thread.NORM_PRIORITY);
    integrator.setPriority(Thread.NORM_PRIORITY);
    
    generator.start();
    integrator.start();
    
    // Прерывание через 50 мс
    try {
        Thread.sleep(50);
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    
    System.out.println("> Main thread interrupting child threads...");
    generator.interrupt();
    integrator.interrupt();
    
    // Ожидание завершения
    try {
        generator.join();
        integrator.join();
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    
    System.out.println("> All threads finished");
}
}