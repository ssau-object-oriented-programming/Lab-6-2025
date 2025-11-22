package threads;

import functions.Function;
import functions.basic.Log;
import java.util.Random;

public class Generator extends Thread {
    private final Task task;

    public Generator(Task task) {
        this.task = task;
    }

    @Override
    public void run() {
        Random random = new Random();
        
        try {
            // Начинаем с разрешения на запись
            task.getSemaphore().beginWrite();
            
            for (int i = 0; i < task.getTasksCount(); i++) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }

                // Генерируем параметры
                double base = 1 + random.nextDouble() * 9;
                Function function = new Log(base);
                double leftX = random.nextDouble() * 100;
                double rightX = 100 + random.nextDouble() * 100;
                double step = 0.001 + random.nextDouble() * 0.999;

                // Устанавливаем параметры в task
                task.setFunction(function);
                task.setLeftX(leftX);
                task.setRightX(rightX);
                task.setStep(step);
                //Thread.sleep(500);

                System.out.printf("[Complicated] Source %.4f %.4f %.4f%n", 
                    leftX, rightX, step);

                // Завершаем запись и разрешаем чтение
                task.getSemaphore().endWrite();
                
                // Ждем, пока интегратор обработает данные
                task.getSemaphore().beginWrite();
            }
            
            // После последней итерации завершаем запись
            task.getSemaphore().endWrite();
            System.out.println("[Complicated] Generator completed");
            
        } catch (InterruptedException e) {
            System.out.println("[Complicated] Generator interrupted");
        }
    }
}