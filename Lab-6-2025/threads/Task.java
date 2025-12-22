package threads;

import functions.Function;

public class Task {
	private Function function;
	private double left;
	private double right;
	private double step;
	private int tasksCount;
	private boolean hasTask = false;

	public Task(int tasksCount) {
		this.tasksCount = tasksCount;
	}

	public synchronized void setTask(Function function, double left, double right, double step) {
		this.function = function;
		this.left = left;
		this.right = right;
		this.step = step;
		this.hasTask = true;
		notifyAll();
	}

	public synchronized TaskData getTask() {
		while (!hasTask) {
			try {
				wait();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return null;
			}
		}
		TaskData data = new TaskData(function, left, right, step);
		this.hasTask = false;
		return data;
	}

	public int getTasksCount() {
		return tasksCount;
	}

	public static class TaskData {
		public final Function function;
		public final double left;
		public final double right;
		public final double step;

		public TaskData(Function function, double left, double right, double step) {
			this.function = function;
			this.left = left;
			this.right = right;
			this.step = step;
		}
	}
}


