package threads;

import functions.Functions;
import threads.Task.TaskData;

public class SimpleIntegrator implements Runnable {
	private final Task task;

	public SimpleIntegrator(Task task) {
		this.task = task;
	}

	@Override
	public void run() {
		int n = task.getTasksCount();
		for (int i = 0; i < n; i++) {
			TaskData data = task.getTask();
			if (data == null) return;
			double result = Functions.integrate(data.function, data.left, data.right, data.step);
			System.out.println("Result " + data.left + " " + data.right + " " + data.step + " " + result);
		}
	}
}


