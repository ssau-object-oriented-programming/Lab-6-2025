package threads;

import functions.Function;

public class Task {
    private Function function;
    private double leftX;
    private double rightX; 
    private double step;
    private int tasksCount;
    
    // Один семафор для координации (для задания 4)
    private final Semaphore semaphore = new Semaphore();
    
    // Флаги для синхронизации (для задания 3)
    private boolean dataReady = false;
    private final Object syncObject = new Object();

    public Task(int tasksCount) {
        if (tasksCount <= 0) {
            throw new IllegalArgumentException("Количество заданий должно быть положительным");
        }
        this.tasksCount = tasksCount;
    }

    // Геттеры
    public Function getFunction() {
        return function;
    }

    public double getLeftX() {
        return leftX;
    }

    public double getRightX() {
        return rightX;
    }

    public double getStep() {
        return step;
    }

    public int getTasksCount() {
        return tasksCount;
    }

    // Метод для задания 4 - семафор
    public Semaphore getSemaphore() {
        return semaphore;
    }

    // Методы для задания 3 - синхронизация через wait/notify
    public boolean isDataReady() {
        synchronized (syncObject) {
            return dataReady;
        }
    }

    public Object getSyncObject() {
        return syncObject;
    }

    // Сеттеры
    public void setFunction(Function function) {
        this.function = function;
    }

    public void setLeftX(double leftX) {
        this.leftX = leftX;
    }

    public void setRightX(double rightX) {
        if (rightX <= leftX) {
            throw new IllegalArgumentException("Правая граница должна быть больше левой");
        }
        this.rightX = rightX;
    }

    public void setStep(double step) {
        if (step <= 0) {
            throw new IllegalArgumentException("Шаг должен быть положительным");
        }
        this.step = step;
    }

    public void setDataReady(boolean dataReady) {
        synchronized (syncObject) {
            this.dataReady = dataReady;
        }
    }
}