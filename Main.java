import functions.*;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("ЛАБОРАТОРНАЯ РАБОТА №6 - МНОГОПОТОЧНОЕ ИНТЕГРИРОВАНИЕ");
            System.out.println("=====================================================\n");
            
            // 1
            testIntegration();
            
            // 2
            nonThread();
            
            // 3
            simpleThreads();
            
            // 4
            complicatedThreads();
            
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Тестирование метода интегрирования (задание 1)
     */
    private static void testIntegration() {
        System.out.println("ЗАДАНИЕ 1:");
        
        Exp expFunction = new Exp();
        
        double theoreticalValue = Math.E - 1;
        System.out.printf("Теоретическое значение интеграла exp(x) на [0,1]: %.10f%n", theoreticalValue);
        
        double[] steps = {1.0, 0.1, 0.01, 0.001, 0.0001, 0.00001};
        
        System.out.println("\nСравнение точности при разных шагах:");
        System.out.println("   Шаг\t\tВычисленное значение\tПогрешность");
        System.out.println("------------------------------------------------");
        
        for (double step : steps) {
            try {
                double computedValue = Functions.integrate(expFunction, 0, 1, step);
                double diff = Math.abs(computedValue - theoreticalValue);
                
                System.out.printf("%.6f\t%.10f\t%.10f%n", step, computedValue, diff);
                
                if (diff < 1e-7) {
                    System.out.printf(" Точность до 7 знака достигнута при шаге: %.6f%n", step);
                    break;
                }
            } catch (Exception e) {
                System.out.println("Ошибка при шаге " + step + ": " + e.getMessage());
            }
        }
        System.out.println();
    }
    
    /**
     * Последовательная версия программы (задание 2)
     */
    private static void nonThread() {
        System.out.println("ЗАДАНИЕ 2:");
        
        Task task = new Task(100);
        
        System.out.println("Запуск " + task.getTasksCount() + " заданий интегрирования:");
        System.out.println("==================================================");
        
        for (int i = 0; i < task.getTasksCount(); i++) {
            try {
                double base = 1 + Math.random() * 9;
                Log logFunction = new Log(base);
                double leftX = Math.random() * 100;
                double rightX = 100 + Math.random() * 100;
                double step = 0.001 + Math.random() * 0.999;

                task.setFunction(logFunction);
                task.setLeftX(leftX);
                task.setRightX(rightX);
                task.setStep(step);
                
                System.out.printf("Source %.4f %.4f %.4f%n", leftX, rightX, step);
                
                double result = Functions.integrate(logFunction, leftX, rightX, step);
                
                System.out.printf("Result %.4f %.4f %.4f %.8f%n", 
                    leftX, rightX, step, result);
                System.out.println("---");
                    
            } catch (Exception e) {
                System.out.println("Ошибка в задании " + (i+1) + ": " + e.getMessage());
            }
        }
        

        System.out.println("Все задания завершены!\n");
    }
    
    /**
     * Простая многопоточная версия программы (задание 3)
     */
    private static void simpleThreads() {
        System.out.println("ЗАДАНИЕ 3:");
        
        Task task = new Task(100);
        
        System.out.println("Запуск:");
        
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));
        // Запускаем интегратор первым, чтобы он был готов принимать данные
        integratorThread.start();
        generatorThread.start();
        
        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
            Thread.currentThread().interrupt();
        }
        System.out.println("Многопоточное выполнение завершено!\n");
    }
    
    /**
     * Усложненная многопоточная версия с семафором (задание 4)
     */
    private static void complicatedThreads() {
        System.out.println("ЗАДАНИЕ 4:");
        
        Task task = new Task(100); 
        
        System.out.println("Запуск:");
        
        Thread generatorThread = new Generator(task);
        Thread integratorThread = new Integrator(task);
        
        generatorThread.start();
        integratorThread.start();
        
        try {
            // Даем больше времени для демонстрации чередования
            Thread.sleep(5000);
            
            if (generatorThread.isAlive() || integratorThread.isAlive()) {
                System.out.println("\nПрерывание потоков через 5 секунд...");
                generatorThread.interrupt();
                integratorThread.interrupt();
                
                generatorThread.join(100);
                integratorThread.join(100);
            }
            
        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
            Thread.currentThread().interrupt();
        }

        System.out.println("Усложненная многопоточная версия завершена!");
    }
}