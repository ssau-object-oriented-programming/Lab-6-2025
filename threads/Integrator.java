package threads;

import functions.Functions;

public class Integrator extends Thread {
    private Task task;
    private Semaphore semaphore;
    public Integrator(Task task, Semaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
    }
    @Override
    public void run() {
        int taskCount = task.getTaskCount();
        int completed = 0;

        while (completed < taskCount && !isInterrupted()) {
            try {
                if (task.isGenerationCompleted() && completed == taskCount - 1) {
                    double left = task.getLeft();
                    double right = task.getRight();
                    double step = task.getStep();
                    if (task.getFunction() != null) {
                        try {
                            double result = Functions.integrate(task.getFunction(),
                                    left, right, step);
                            System.out.printf("Integrator (semaphore): Result %.4f %.4f %.4f %.10f [%d/%d]%n",
                                    left, right, step, result, completed + 1, taskCount);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Integrator (semaphore): Ошибка при интегрировании: " + e.getMessage());
                        }
                    }
                    completed++;
                } else {
                    semaphore.beginRead();
                    if (task.getFunction() != null) {
                        double left = task.getLeft();
                        double right = task.getRight();
                        double step = task.getStep();
                        try {
                            double result = Functions.integrate(task.getFunction(),
                                    left, right, step);
                            System.out.printf("Integrator (semaphore): Result %.4f %.4f %.4f %.10f [%d/%d]%n",
                                    left, right, step, result, completed + 1, taskCount);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Integrator (semaphore): Ошибка при интегрировании: " + e.getMessage());
                        }
                        completed++;
                    }
                    semaphore.endRead();
                }
                Thread.sleep(1);
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
        System.out.println("Integrator: Завершил работу. Обработано " + completed + " из " + taskCount + " заданий");
    }
}