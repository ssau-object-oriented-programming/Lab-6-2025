package threads;

import functions.Function;
import functions.basic.Log;
import java.util.Random;

public class Generator extends Thread {
    private final Task task;
    private final Semaphore semaphore;
    private final Random random = new Random();

    public Generator(Task task, Semaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < task.getTaskCount(); i++) {
                if (Thread.interrupted()) {           //если поток прерывается
                    System.out.println("Generator: interrupted");
                    return;
                }
                //функция логарифма с основанием (1;10)
                double base = 1.0 + 9 * random.nextDouble();
                Function log = new Log(base);
                //Левая граница (0; 100)
                double left = 100 * random.nextDouble();
                //Правая граница (100; 200)
                double right = 100 + 100 * random.nextDouble();
                //Шаг дискретизации (0; 1)
                double step = random.nextDouble();

                semaphore.beginWrite();
                try {
                    task.setFunction(log);
                    task.setLeftBorder(left);
                    task.setRightBorder(right);
                    task.setStep(step);
                    task.setNewDataAvailable(true);
                } finally {
                    semaphore.endWrite();
                }
                System.out.printf("Generator %d: left=%.4f, right=%.4f, step=%.4f%n", i, left, right, step);
                // Имитация времени на генерацию
                Thread.sleep(100);
            }
            semaphore.beginWrite();
            try {
                task.setNewDataAvailable(false);
            } finally {
                semaphore.endWrite();
            }
        } catch(InterruptedException e) {
            System.out.println("Generator interrupted");
        }
        
    }
}
