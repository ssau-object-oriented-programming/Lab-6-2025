package threads;

import functions.Functions;

public class SimpleIntegrator implements Runnable {
    private final Task task;
    
    public SimpleIntegrator(Task task) {
        this.task = task;
    }

    @Override
    public void run(){
        for (int i = 0; i < task.getTaskCount(); i++) {
            try {
                double left, right, step;
                synchronized (task) {
                    if (task.getFunction() == null) {
                        System.out.println("Integrator: waiting for data...");
                        task.wait(100); // Кратковременное ожидание
                        continue;
                    }
                    left = task.getLeftBorder();
                    right = task.getRightBorder();
                    step = task.getStep();                
                }

                double integral = Functions.integrate(task.getFunction(), left, right, step);
                System.out.printf("Integrator %d: left=%.4f, right=%.4f, step=%.4f, result=%.8f%n", +  i, left, right, step, integral);
                Thread.sleep(50);
            } catch (InterruptedException e) {
                System.out.println("Integrator interrupted");
                return;
            } catch (IllegalArgumentException e) {
                System.out.printf("Integrator %d: Error - %s%n", i, e.getMessage());;
            }
        }
    }
}
