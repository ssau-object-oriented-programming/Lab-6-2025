package threads;

import functions.Functions;

public class Integrator extends Thread {
    private final Task task;
    private final Semaphore semaphore;
    private int processedCount = 0; // Счётчик обработанных заданий
    
    public Integrator(Task task, Semaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
    }

    @Override
    public void run(){
        processedCount = 0;
        try {
            while (processedCount < task.getTaskCount()) {

                if (Thread.interrupted()) {
                    System.out.println("Integrator: interrupted");
                    return;
                }

                double left, right, step;
                boolean shouldProcess = false;

                semaphore.beginRead();
                try {
                    if (task.getFunction() == null || !task.isNewDataAvailable()) { // Нет новых данных для обработки
                        continue;
                    }
                    left = task.getLeftBorder();
                    right = task.getRightBorder();
                    step = task.getStep();
                    shouldProcess = true;
                } finally {
                    semaphore.endRead();
                }

                if (!shouldProcess) {
                    Thread.sleep(10); // Короткая пауза перед повторной проверкой
                    continue;
                }

                double integral;
                try {
                    integral = Functions.integrate(task.getFunction(), left, right, step);
                } catch (IllegalArgumentException e) {
                    System.out.printf("Integrator %d: Error - %s%n", processedCount, e.getMessage());
                    processedCount++;
                    continue;
                } 
                System.out.printf("Integrator %d: left=%.4f, right=%.4f, step=%.4f, result=%.8f%n", + processedCount, left, right, step, integral);
                
                // Сбрасываем флаг после обработки
                semaphore.beginWrite();
                try {
                    task.setNewDataAvailable(false);
                } finally {
                    semaphore.endWrite();
                }
                
                processedCount++;
                Thread.sleep(100);
                
            }
        } catch (InterruptedException e) {
            System.out.println("Integrator: interrupted");
        }
    }
}
