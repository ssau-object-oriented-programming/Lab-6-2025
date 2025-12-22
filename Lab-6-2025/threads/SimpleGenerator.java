package threads;

import java.util.Random;
import functions.basic.Log;
import functions.Function;

public class SimpleGenerator implements Runnable {
	private final Task task;
	private final Random rnd = new Random();

	public SimpleGenerator(Task task) {
		this.task = task;
	}

	@Override
	public void run() {
		int n = task.getTasksCount();
		for (int i = 0; i < n; i++) {
			double base = 1.0 + rnd.nextDouble() * 9.0;
			Function f = new Log(base);
			double left = rnd.nextDouble() * 100.0;
			double right = 100.0 + rnd.nextDouble() * 100.0;
			double step = rnd.nextDouble();
			task.setTask(f, left, right, step);
			System.out.println("Source " + left + " " + right + " " + step);
		}
	}
}


