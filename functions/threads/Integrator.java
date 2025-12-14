package functions.threads;

import functions.Functions;

public class Integrator extends Thread {
    private Task task;
    private Semaphore semaphore;
    private volatile boolean running = true;
    
    public Integrator(Task task, Semaphore semaphore) {
        super("Интегратор-Поток");
        this.task = task;
        this.semaphore = semaphore;
    }
    
    @Override
    public void run() {
        System.out.println(getName() + ": начал работу");
        int completedTasks = 0;
        
        try {
            while (completedTasks < task.getTasksCount() && running) {
                // Проверяем прерывание
                if (isInterrupted()) {
                    throw new InterruptedException();
                }
                
                // Захватываем семафор для чтения
                semaphore.startRead();
                
                try {
                    // Проверяем, есть ли новое задание
                    if (task.getCurrentTask() > completedTasks) {
                        // Получаем параметры
                        double leftX = task.getLeftX();
                        double rightX = task.getRightX();
                        double step = task.getStep();
                        
                        // Вычисляем интеграл
                        try {
                            double result = Functions.integrate(
                                task.getFunction(),
                                leftX,
                                rightX,
                                step
                            );
                            
                            System.out.printf("Result %.6f %.6f %.6f %.8f%n",
                                leftX, rightX, step, result);
                                
                        } catch (IllegalArgumentException e) {
                            System.out.printf("Result %.6f %.6f %.6f ОШИБКА: %s%n",
                                leftX, rightX, step, e.getMessage());
                        }
                        
                        completedTasks++;
                    }
                } finally {
                    // Всегда освобождаем семафор
                    semaphore.endRead();
                }
                
                // Небольшая пауза
                Thread.sleep(1);
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + ": прерван");
            running = false;
        } catch (Exception e) {
            System.out.println(getName() + ": ошибка - " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println(getName() + ": завершил работу. Выполнено: " + completedTasks + " заданий");
    }
    
    public void stopIntegrator() {
        running = false;
        interrupt();
    }
}