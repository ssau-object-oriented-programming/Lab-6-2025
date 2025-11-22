package threads;

import functions.Function;
import functions.basic.Log;
import java.util.Random;

public class SimpleGenerator implements Runnable {
    private final Task task;

    public SimpleGenerator(Task task) {
        this.task = task;
    }

    @Override
    public void run() {
        Random random = new Random();
        
        try {
            for (int i = 0; i < task.getTasksCount(); i++) {
                if (Thread.currentThread().isInterrupted()) {
                    System.out.println("[Simple] Generator interrupted");
                    return;
                }

                // Генерируем случайные параметры
                double base = 1 + random.nextDouble() * 9;
                Function function = new Log(base);
                double leftX = random.nextDouble() * 100;
                double rightX = 100 + random.nextDouble() * 100;
                double step = 0.001 + random.nextDouble() * 0.999;

                synchronized (task.getSyncObject()) {
                    // Ждем, пока предыдущие данные не будут обработаны
                    while (task.isDataReady()) {
                        task.getSyncObject().wait();
                    }

                    // Устанавливаем новые данные
                    task.setFunction(function);
                    task.setLeftX(leftX);
                    task.setRightX(rightX);
                    task.setStep(step);
                    task.setDataReady(true);
                    
                    System.out.printf("[Simple] Source %.4f %.4f %.4f%n", 
                        leftX, rightX, step);
                    
                    // Уведомляем интегратор
                    task.getSyncObject().notifyAll();
                }
            }
            System.out.println("[Simple] Generator completed");
            
        } catch (InterruptedException e) {
            System.out.println("[Simple] Generator interrupted");
        } catch (Exception e) {
            System.out.println("[Simple] Generator error: " + e.getMessage());
        }
    }
}