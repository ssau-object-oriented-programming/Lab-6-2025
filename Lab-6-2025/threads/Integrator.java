package threads;

import functions.Functions;
import threads.Task.TaskData;

public class Integrator extends Thread {
	private final Task task;
	private final OneSlotSemaphore sem;

	public Integrator(Task task, OneSlotSemaphore sem) {
		this.task = task;
		this.sem = sem;
	}

	@Override
	public void run() {
		int n = task.getTasksCount();
		for (int i = 0; i < n && !Thread.currentThread().isInterrupted(); i++) {
			sem.acquire();
			try {
				TaskData data = task.getTask();
				if (data == null) return;
				double result = Functions.integrate(data.function, data.left, data.right, data.step);
				System.out.println("Result " + data.left + " " + data.right + " " + data.step + " " + result);
			} finally {
				sem.release();
			}
		}
	}
}


