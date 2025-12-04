package threads;

import functions.Functions;

public class Integrator extends Thread {
    private final Task task;
    private final Semaphore semaphore;

    public Integrator(Task task, Semaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
    }

    @Override
    public void run() {
        for (int i = 0; i < task.getTaskCount(); i++) {
            try {
                semaphore.beginRead();

                double left = task.getLeftBound();
                double right = task.getRightBound();
                double step = task.getDiscretizationStep();

                // Проверка, что функция задана
                if (task.getFunction() != null) {
                    double result = Functions.integrate(task.getFunction(), left, right, step);
                    System.out.printf("Integrator Task %d - Result: %.6f %.6f %.6f %.6f%n", i + 1, left, right, step, result);
                }

                semaphore.endRead();

                // Опционально пауза
                Thread.sleep(5);

            } catch (InterruptedException e) {
                System.out.println("Integrator прерван.");
                break;
            }
        }
    }
}
