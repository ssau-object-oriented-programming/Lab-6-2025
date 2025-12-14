package functions.threads;

import functions.Function;
import functions.basic.Log;

public class SimpleGenerator implements Runnable {
    private Task task;
    
    public SimpleGenerator(Task task) {
        this.task = task;
    }
    
    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName() + ": начал работу");
        
        try {
            for (int i = 0; i < task.getTasksCount(); i++) {
                synchronized (task) {
                    // Ждем, пока интегратор обработает предыдущее задание
                    while (task.getCurrentTask() > i) {
                        task.wait();
                    }
                    
                    // Генерация нового задания
                    double base = 1 + Math.random() * 9;
                    Function log = new Log(base);
                    
                    double leftX = Math.random() * 100;
                    double rightX = 100 + Math.random() * 100;
                    double step = Math.random();
                    
                    // Устанавливаем параметры задания
                    task.setFunction(log);
                    task.setLeftX(leftX);
                    task.setRightX(rightX);
                    task.setStep(step);
                    task.setCurrentTask(i + 1);
                    
                    // Выводим сообщение
                    System.out.printf("Source %.6f %.6f %.6f%n", leftX, rightX, step);
                    
                    // Уведомляем интегратор
                    task.notifyAll();
                }
                
                Thread.sleep(1);
            }
        } catch (InterruptedException e) {
            System.out.println(Thread.currentThread().getName() + ": прерван");
            Thread.currentThread().interrupt();
        }
        
        System.out.println(Thread.currentThread().getName() + ": завершил работу");
    }
}