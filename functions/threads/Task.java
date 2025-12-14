package functions.threads;

import functions.Function;

public class Task {
    private Function function;
    private double leftX;
    private double rightX;
    private double step;
    private int tasksCount;
    private int currentTask = 0;
    private boolean ready = false;
    
    public Task(int tasksCount) {
        if (tasksCount < 1) {
            throw new IllegalArgumentException("Количество заданий должно быть положительным");
        }
        this.tasksCount = tasksCount;
    }
    
    public synchronized Function getFunction() {
        return function;
    }
    
    public synchronized double getLeftX() {
        return leftX;
    }
    
    public synchronized double getRightX() {
        return rightX;
    }
    
    public synchronized double getStep() {
        return step;
    }
    
    public synchronized int getTasksCount() {
        return tasksCount;
    }
    
    public synchronized int getCurrentTask() {
        return currentTask;
    }
    
    public synchronized boolean isReady() {
        return ready;
    }
    
    public synchronized void setFunction(Function function) {
        this.function = function;
    }
    
    public synchronized void setLeftX(double leftX) {
        this.leftX = leftX;
    }
    
    public synchronized void setRightX(double rightX) {
        this.rightX = rightX;
    }
    
    public synchronized void setStep(double step) {
        this.step = step;
    }
    
    public synchronized void setCurrentTask(int currentTask) {
        this.currentTask = currentTask;
    }
    
    public synchronized void setReady(boolean ready) {
        this.ready = ready;
    }
}