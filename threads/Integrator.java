package threads;

import functions.Functions;

public class Integrator extends Thread {
    private final Task task;

    public Integrator(Task task) {
        this.task = task;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < task.getTasksCount(); i++) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException();
                }

                // Ждем, пока генератор запишет данные
                task.getSemaphore().beginRead();

                // Получаем параметры
                double leftX = task.getLeftX();
                double rightX = task.getRightX();
                double step = task.getStep();

                // Вычисляем интеграл
                double result = Functions.integrate(
                    task.getFunction(), leftX, rightX, step);
                //Thread.sleep(1000);
                System.out.printf("[Complicated] Result %.4f %.4f %.4f %.8f%n", 
                    leftX, rightX, step, result);

                // Завершаем чтение и разрешаем следующую запись
                task.getSemaphore().endRead();
            }
            
            System.out.println("[Complicated] Integrator completed");
            
        } catch (InterruptedException e) {
            System.out.println("[Complicated] Integrator interrupted");
        }
    }
}