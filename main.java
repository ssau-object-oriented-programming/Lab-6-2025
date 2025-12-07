import functions.basic.*;
import functions.*;
import functions.meta.*;
import threads.*;

import java.io.*;
import java.util.Random;

public class main {
    
    public static void nonThread() {
        Random random = new Random();
        Task task = new Task();
        task.setTasksCount(100); // минимум 100 заданий
        
        for (int i = 0; i < task.getTasksCount(); i++) {
            // Создаем логарифмическую функцию со случайным основанием от 1 до 10
            double base = 1 + random.nextDouble() * 9; // от 1 до 10
            Function logFunction = new Log(base);
            task.setFunction(logFunction);
            
            //  Левая граница от 0 до 100
            double leftBorder = random.nextDouble() * 100;
            task.setLeftBorder(leftBorder);
            
            //  Правая граница от 100 до 200
            double rightBorder = 100 + random.nextDouble() * 100;
            task.setRightBorder(rightBorder);
            
            // Шаг дискретизации от 0 до 1
            double step = random.nextDouble();
            task.setStep(step);
            
            //  Выводим исходные данные
            System.out.printf("Source %.6f %.6f %.6f%n", 
                task.getLeftBorder(), task.getRightBorder(), task.getStep());
            
            //  Вычисляем интеграл
            try {
                double result = Functions.integrate(
                    task.getFunction(), 
                    task.getLeftBorder(), 
                    task.getRightBorder(), 
                    task.getStep()
                );
                
                //  Выводим результат
                System.out.printf("Result %.6f %.6f %.6f %.6f%n", 
                    task.getLeftBorder(), task.getRightBorder(), task.getStep(), result);
                    
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
	
	
	public static void simpleThreads() {
		System.out.println("\n=== Запуск многопоточной версии (simpleThreads) ===");
    
		Task task = new Task();
		task.setTasksCount(100); 	
    
		// Создаем потоки
		Thread generatorThread = new Thread(new SimpleGenerator(task));
		Thread integratorThread = new Thread(new SimpleIntegrator(task));
    
		
		generatorThread.setPriority(Thread.MAX_PRIORITY);
		integratorThread.setPriority(Thread.MIN_PRIORITY);
    
		// Запускаем потоки
		generatorThread.start();
		integratorThread.start();
    
		// Ждем завершения потоков
		try {
			generatorThread.join();
			integratorThread.join();
		} catch (InterruptedException e) {
			System.err.println("Основной поток был прерван: " + e.getMessage());
			Thread.currentThread().interrupt();
		}
    
		System.out.println("=== Многопоточная версия завершена ===");
	}
	
	public static void complicatedThreads() {
		System.out.println("\n=== Запуск многопоточной версии с семафорами (complicatedThreads) ===");
    
		Task task = new Task();
		task.setTasksCount(100);
    
		Semaphore semaphore = new Semaphore();
    
		// Создаем потоки
		Generator generator = new Generator(task, semaphore);
		Integrator integrator = new Integrator(task, semaphore);
    
		// Устанавливаем приоритеты (опционально)
		generator.setPriority(Thread.MAX_PRIORITY);
		integrator.setPriority(Thread.MIN_PRIORITY);
		
		// Запускаем потоки
		generator.start();
		integrator.start();
    
		// Ждем 50 мс и прерываем потоки
		try {
			Thread.sleep(50);
			generator.interrupt();
			integrator.interrupt();
		} catch (InterruptedException e) {
			System.err.println("Основной поток был прерван: " + e.getMessage());
		}
    
		// Ждем завершения потоков
		try {
			generator.join(1000);
			integrator.join(1000);
        
			if (generator.isAlive()) {
				System.out.println("Generator не завершился вовремя");
			}
			if (integrator.isAlive()) {
				System.out.println("Integrator не завершился вовремя");
			}
		} catch (InterruptedException e) {
			System.err.println("Ошибка при ожидании завершения потоков: " + e.getMessage());
		}
    
		System.out.println("=== Версия с семафорами завершена ===");
	}
    
    public static void main(String[] args) {
        
        System.out.println("\n=== Тестирование интеграла exp(x) от 0 до 1 (задание 1) ===");
        // Создаем функцию экспоненты
        Function expFunction = new Exp();
        
        double theoreticalValue = Math.E - 1;
        System.out.printf("Теоретическое значение интеграла exp(x) от 0 до 1: %.15f%n", theoreticalValue);
        
        // Тестируем с разными шагами
        double left = 0;
        double right = 1;
        
        double[] steps = {0.5, 0.1, 0.01, 0.001, 0.0001, 0.00001, 0.000001};
        
        System.out.println("\nРезультаты численного интегрирования методом трапеций:");
        System.out.println("=================================================================");
        System.out.printf("%-15s %-20s %-20s%n", "Шаг", "Численное значение", "Абсолютная погрешность");
        System.out.println("=================================================================");
        
        for (double step : steps) {
            try {
                double numericalValue = Functions.integrate(expFunction, left, right, step);
                double error = Math.abs(numericalValue - theoreticalValue);
                
                System.out.printf("%-15.6f %-20.15f %-20.15f", step, numericalValue, error);
                
                // Проверяем, достигли ли точности в 7 знаков после запятой
                if (error < 1e-7) {
                    System.out.print("  Точность 1e-7");
                }
                System.out.println();
                
            } catch (Exception e) {
                System.out.println("Ошибка при шаге " + step + ": " + e.getMessage());
            }
        }
		
		//System.out.println("=== Задание 2 ===");
        //nonThread();
		
		//System.out.println("\n=== Задание 3 ===");
		//simpleThreads();
		
		System.out.println("\n=== Задание 4 ===");
        complicatedThreads();
		
		
    }
}