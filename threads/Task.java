package threads;

import functions.Function;

public class Task {
    public Function function;
    public double leftX;
    public double rightX;
    public double step;
    public int tasksCount;
    
    public Task(int tasksCount) {
        this.tasksCount = tasksCount;
    }
    
    // Геттеры для совместимости
    public Function getFunction() { return function; }
    public double getLeft() { return leftX; }
    public double getRight() { return rightX; }
    public double getStep() { return step; }
    public int getTasksCount() { return tasksCount; }
    
    // Сеттеры для совместимости
    public void setFunction(Function f) { this.function = f; }
    public void setLeft(double left) { this.leftX = left; }
    public void setRight(double right) { this.rightX = right; }
    public void setStep(double step) { this.step = step; }
    
    // Дополнительный метод для установки всех данных сразу
    public void setTaskData(Function f, double left, double right, double step) {
        this.function = f;
        this.leftX = left;
        this.rightX = right;
        this.step = step;
    }
}