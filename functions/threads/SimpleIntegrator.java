package functions.threads;

import functions.Functions;

public class SimpleIntegrator implements Runnable {
    private Task task;
    
    public SimpleIntegrator(Task task) {
        this.task = task;
    }
    
    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName() + ": начал работу");
        int completedTasks = 0;
        
        try {
            while (completedTasks < task.getTasksCount()) {
                synchronized (task) {
                    // Ждем, пока генератор подготовит новое задание
                    // Сравниваем с номером текущего задания в Task
                    while (task.getCurrentTask() <= completedTasks) {
                        task.wait();
                    }
                    
                    // Если все задания обработаны, выходим
                    if (completedTasks >= task.getTasksCount()) {
                        break;
                    }
                    
                    // Получаем параметры задания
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
                    
                    // Уведомляем генератор
                    task.notifyAll();
                }
                
                Thread.sleep(1); // Уменьшим паузу
            }
        } catch (InterruptedException e) {
            System.out.println(Thread.currentThread().getName() + ": прерван");
            Thread.currentThread().interrupt();
        }
        
        System.out.println(Thread.currentThread().getName() + ": завершил. Выполнено: " + completedTasks);
    }
}