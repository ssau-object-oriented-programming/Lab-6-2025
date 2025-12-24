package threads;

import functions.basic.Log;
import java.util.Random;

public class Generator extends Thread {
    private Task task;
    private ReadWriteSemaphore semaphore;
    private Random random;
    
    // Конструктор без tasksCount - берем из Task
    public Generator(Task task, ReadWriteSemaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
        this.random = new Random();
        this.setName("Generator-Thread");
    }
    
    @Override
    public void run() {
        System.out.println(getName() + ": Запущен");
        
        try {
            for (int i = 0; i < task.tasksCount; i++) {  // Берем из task
                if (Thread.currentThread().isInterrupted()) {
                    System.out.println(getName() + ": Прерван");
                    break;
                }
                
                // Генерация данных
                double base = 1.1 + random.nextDouble() * 8.9;
                double left = random.nextDouble() * 100;
                double right = 100 + random.nextDouble() * 100;
                double step = 0.001 + random.nextDouble() * 0.999;
                
                // Корректировка
                if (left < 0.001) left = 0.001;
                if (right <= left) right = left + 1.0;
                if (step > (right - left)) step = (right - left) / 10.0;
                
                // Используем семафор для записи
                semaphore.startWrite();
                task.setTaskData(new Log(base), left, right, step);
                semaphore.endWrite();
                
                System.out.printf("Generator %d: Source %.4f %.4f %.4f%n", 
                    i + 1, left, right, step);
                
                Thread.sleep(10);
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + ": Прерван во время работы");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println(getName() + ": Ошибка - " + e.getMessage());
        } finally {
            System.out.println(getName() + ": Завершен");
        }
    }
}