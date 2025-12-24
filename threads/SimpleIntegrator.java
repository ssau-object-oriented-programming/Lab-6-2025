package threads;

import functions.Functions;

public class SimpleIntegrator implements Runnable {
    private Task task;
    
    public SimpleIntegrator(Task task) {
        this.task = task;
    }
    
    @Override
    public void run() {
        for (int i = 0; i < task.getTasksCount(); i++) {
            try {
                Thread.sleep(5); // Небольшая задержка
                
                // Синхронизированное чтение и вычисление
                synchronized (task) {
                    if (task.getFunction() != null) {
                        double left = task.getLeft();
                        double right = task.getRight();
                        double step = task.getStep();
                        
                        System.out.printf("Processing %.4f %.4f %.4f%n", left, right, step);
                        
                        double result = Functions.integrate(
                            task.getFunction(), left, right, step);
                        
                        System.out.printf("Result %.4f %.4f %.4f %.6f%n", 
                            left, right, step, result);
                    } else {
                        Thread.sleep(20); // Ждем, если данные еще не готовы
                    }
                }
                
            } catch (Exception e) {
                System.out.printf("SimpleIntegrator error: %s%n", e.getMessage());
            }
        }
    }
}