import functions.Function;
import functions.basic.Exp;
import functions.basic.Log;
import functions.Functions;
import threads.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Лабораторная работа №6 ===");
        System.out.println();
        
        System.out.println("Задание 1: Интегрирование экспоненты");
        task1();
        System.out.println();
        
        System.out.println("Задание 2: Последовательная версия");
        task2();
        System.out.println();
        
        System.out.println("Задание 3: Простая многопоточная версия");
        task3();
        System.out.println();
        
        System.out.println("Задание 4: Улучшенная многопоточная версия с семафорами");
        task4();
        System.out.println();
        
        System.out.println("=== Все задания выполнены ===");
    }
    
    private static void task1() {
        try {
            Function exp = new Exp();
            double a = 0.0;
            double b = 1.0;
            double theoretical = Math.E - 1;
            
            System.out.printf("Теоретическое значение интеграла e^x на [%.1f, %.1f]: %.10f\n", 
                a, b, theoretical);
            
            double[] steps = {0.1, 0.01, 0.001, 0.0001, 0.00001};
            
            for (double step : steps) {
                try {
                    double result = Functions.integrate(exp, a, b, step);
                    double error = Math.abs(result - theoretical);
                    System.out.printf("Шаг=%.5f, результат=%.10f, ошибка=%.10f\n", 
                        step, result, error);
                    
                    if (error < 1e-7) {
                        System.out.printf("Достигнута точность 1e-7 при шаге %.5f\n", step);
                    }
                } catch (Exception e) {
                    System.out.printf("Ошибка при шаге %.5f: %s\n", step, e.getMessage());
                }
            }
            
            System.out.println("\nОпределение минимального шага для точности 1e-7:");
            double step = 1.0;
            for (int i = 0; i < 10; i++) {
                step /= 10.0;
                try {
                    double result = Functions.integrate(exp, a, b, step);
                    double error = Math.abs(result - theoretical);
                    if (error < 1e-7) {
                        System.out.printf("Минимальный шаг для точности 1e-7: %.10f\n", step);
                        break;
                    }
                } catch (Exception e) {
                    System.out.printf("Шаг %.10f слишком мал для вычислений\n", step);
                }
            }
            
        } catch (Exception e) {
            System.out.println("Ошибка в задании 1: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void task2() {
        try {
            int tasksCount = 100;
            System.out.printf("Выполнение %d заданий последовательно:\n", tasksCount);
            nonThread(tasksCount);
        } catch (Exception e) {
            System.out.println("Ошибка в задании 2: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void nonThread(int tasksCount) {
        Task task = new Task(tasksCount);
        
        for (int i = 0; i < tasksCount; i++) {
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
        
        System.out.printf("Обработано %d заданий\n", tasksCount);
    }
    
    private static void task3() {
        try {
            int tasksCount = 100;
            System.out.printf("Выполнение %d заданий в двух потоках:\n", tasksCount);
            simpleThreads(tasksCount);
        } catch (Exception e) {
            System.out.println("Ошибка в задании 3: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void simpleThreads(int tasksCount) {
        Task task = new Task(tasksCount);
        
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));
        
        generatorThread.setPriority(Thread.NORM_PRIORITY);
        integratorThread.setPriority(Thread.NORM_PRIORITY);
        
        generatorThread.start();
        integratorThread.start();
        
        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван: " + e.getMessage());
        }
        
        System.out.println("Оба потока завершили работу");
    }
    
    private static void task4() {
        try {
            int tasksCount = 100;
            System.out.printf("Выполнение %d заданий с семафорами:\n", tasksCount);
            complicatedThreads(tasksCount);
        } catch (Exception e) {
            System.out.println("Ошибка в задании 4: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void complicatedThreads(int tasksCount) {
        Task task = new Task(tasksCount);
        
        java.util.concurrent.Semaphore writeSem = new java.util.concurrent.Semaphore(1);
        java.util.concurrent.Semaphore readSem = new java.util.concurrent.Semaphore(0);
        
        Generator generator = new Generator(task, writeSem, readSem);
        Integrator integrator = new Integrator(task, writeSem, readSem);
        
        generator.setPriority(Thread.NORM_PRIORITY);
        integrator.setPriority(Thread.NORM_PRIORITY);
        
        generator.start();
        integrator.start();
        
        try {
            generator.join();
            
            Thread.sleep(100);
            
            if (integrator.isAlive()) {
                integrator.interrupt();
            }
            
            integrator.join();
            
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван: " + e.getMessage());
            
            generator.interrupt();
            integrator.interrupt();
        }
        
        System.out.println("Потоки с семафорами завершили работу");
        
        int currentTask = task.getCurrentTask();
        System.out.printf("Сгенерировано %d заданий\n", currentTask);
    }
}