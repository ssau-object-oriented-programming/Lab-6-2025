package threads;

import functions.Function;
import functions.Functions;

public class Integrator extends Thread {
    private Task task;
    private ReadWriteSemaphore semaphore;
    
    // Конструктор без tasksCount - берем из Task
    public Integrator(Task task, ReadWriteSemaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
        this.setName("Integrator-Thread");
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
                
                Thread.sleep(5);
                
                // Используем семафор для чтения
                semaphore.startRead();
                Function function = task.getFunction();
                double left = task.getLeft();
                double right = task.getRight();
                double step = task.getStep();
                semaphore.endRead();
                
                System.out.printf("Integrator %d: Processing %.4f %.4f %.4f%n", 
                    i + 1, left, right, step);
                
                double result = Functions.integrate(function, left, right, step);
                
                System.out.printf("Integrator %d: Result %.4f %.4f %.4f %.6f%n", 
                    i + 1, left, right, step, result);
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