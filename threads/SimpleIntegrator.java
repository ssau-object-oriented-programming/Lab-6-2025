package threads;

import functions.Functions;

public class SimpleIntegrator implements Runnable {
    private final Task task;

    public SimpleIntegrator(Task task) {
        this.task = task;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < task.getTasksCount(); i++) {
                if (Thread.currentThread().isInterrupted()) {
                    System.out.println("[Simple] Integrator interrupted");
                    return;
                }

                double leftX, rightX, step;
                
                synchronized (task.getSyncObject()) {
                    // Ждем, пока появятся данные для обработки
                    while (!task.isDataReady()) {
                        task.getSyncObject().wait();
                    }

                    // Получаем данные
                    leftX = task.getLeftX();
                    rightX = task.getRightX();
                    step = task.getStep();
                    
                    // Помечаем данные как обработанные
                    task.setDataReady(false);
                    
                    // Уведомляем генератор
                    task.getSyncObject().notifyAll();
                }

                // Вычисляем интеграл (вне synchronized блока)
                double result = Functions.integrate(task.getFunction(), leftX, rightX, step);
                
                System.out.printf("[Simple] Result %.4f %.4f %.4f %.8f%n", 
                    leftX, rightX, step, result);
            }
            System.out.println("[Simple] Integrator completed");
            
        } catch (InterruptedException e) {
            System.out.println("[Simple] Integrator interrupted");
        } catch (Exception e) {
            System.out.println("[Simple] Integration error: " + e.getMessage());
        }
    }
}