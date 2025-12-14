package functions.threads;

import functions.Function;
import functions.basic.Log;

public class Generator extends Thread {
    private Task task;
    private Semaphore semaphore;
    private volatile boolean running = true;
    
    public Generator(Task task, Semaphore semaphore) {
        super("Генератор-Поток");
        this.task = task;
        this.semaphore = semaphore;
    }
    
    @Override
    public void run() {
        System.out.println(getName() + ": начал работу (всего заданий: " + task.getTasksCount() + ")");
        
        try {
            for (int i = 0; i < task.getTasksCount() && running; i++) {
                // Проверяем прерывание
                if (isInterrupted()) {
                    throw new InterruptedException();
                }
                
                // Захватываем семафор для записи
                semaphore.startWrite();
                
                try {
                    // Генерация задания
                    double base = 1 + Math.random() * 9;
                    Function log = new Log(base);
                    
                    double leftX = Math.random() * 100;
                    double rightX = 100 + Math.random() * 100;
                    double step = Math.random();
                    
                    // Устанавливаем параметры
                    task.setFunction(log);
                    task.setLeftX(leftX);
                    task.setRightX(rightX);
                    task.setStep(step);
                    task.setCurrentTask(i + 1);
                    
                    // Вывод
                    System.out.printf("Source %.6f %.6f %.6f%n", leftX, rightX, step);
                        
                } finally {
                    // Всегда освобождаем семафор
                    semaphore.endWrite();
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
        
        System.out.println(getName() + ": завершил работу");
    }
    
    public void stopGenerator() {
        running = false;
        interrupt();
    }
}