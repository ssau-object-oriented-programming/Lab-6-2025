package threads;

import functions.basic.Log;
import java.util.Random;

public class SimpleGenerator implements Runnable {
    private Task task;
    private Random random;
    
    public SimpleGenerator(Task task) {
        this.task = task;
        this.random = new Random();
    }
    
    @Override
    public void run() {
        for (int i = 0; i < task.getTasksCount(); i++) {
            try {
                // Генерация случайных данных
                double base = 1.1 + random.nextDouble() * 8.9;
                double left = random.nextDouble() * 100;
                double right = 100 + random.nextDouble() * 100;
                double step = 0.001 + random.nextDouble() * 0.999;
                
                // Корректировка данных
                if (left < 0.001) left = 0.001;
                if (right <= left) right = left + 1.0;
                if (step > (right - left)) step = (right - left) / 10.0;
                
                // Синхронизированная запись данных
                synchronized (task) {
                    task.setFunction(new Log(base));
                    task.setLeft(left);
                    task.setRight(right);
                    task.setStep(step);
                    
                    System.out.printf("Source %.4f %.4f %.4f%n", left, right, step);
                }
                
                Thread.sleep(10); // Имитация работы
                
            } catch (Exception e) {
                System.out.printf("SimpleGenerator error: %s%n", e.getMessage());
            }
        }
    }
}