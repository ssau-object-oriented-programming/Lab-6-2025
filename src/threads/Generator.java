package threads;
import functions.basic.Log;
import java.util.Random;

public class Generator extends Thread {
    private final Task task;
    private final Semaphore semaphore;

    public Generator(Task task, Semaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
    }

    @Override
    public void run() {
        Random rand = new Random();
        for (int i = 0; i < task.getTaskCount(); i++) {
            try {
                semaphore.beginWrite();

                // Генерация случайных параметров
                double base = 1 + 9 * rand.nextDouble();             // [1,10]
                double left = 100 * rand.nextDouble();              // [0,100]
                double right = left + 100 * rand.nextDouble();      // [left, left+100]
                double step = 0.01 + 0.99 * rand.nextDouble();      // [0.01,1]

                task.setFunction(new Log(base));
                task.setLeftBound(left);
                task.setRightBound(right);
                task.setDiscretizationStep(step);

                System.out.printf("Generated Task %d - Source: %.6f %.6f %.6f%n", i + 1, left, right, step);

                semaphore.endWrite();

                // Опционально делаем паузу, чтобы интегратор успевал читать
                Thread.sleep(5);

            } catch (InterruptedException e) {
                System.out.println("Generator прерван.");
                break;
            }
        }
    }
}
