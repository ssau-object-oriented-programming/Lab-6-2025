package threads;

import java.util.Random;
import functions.basic.Log;
import functions.Function;

public class Generator extends Thread {
	private final Task task;
	private final OneSlotSemaphore sem;
	private final Random rnd = new Random();

	public Generator(Task task, OneSlotSemaphore sem) {
		this.task = task;
		this.sem = sem;
	}

	@Override
	public void run() {
		int n = task.getTasksCount();
		for (int i = 0; i < n && !Thread.currentThread().isInterrupted(); i++) {
			double base = 1.0 + rnd.nextDouble() * 9.0;
			Function f = new Log(base);
			double left = rnd.nextDouble() * 100.0;
			double right = 100.0 + rnd.nextDouble() * 100.0;
			double step = rnd.nextDouble();
			sem.acquire();
			try {
				task.setTask(f, left, right, step);
				System.out.println("Source " + left + " " + right + " " + step);
			} finally {
				sem.release();
			}
		}
	}
}


