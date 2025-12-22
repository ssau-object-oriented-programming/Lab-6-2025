import functions.*;
import functions.basic.Log;
import threads.*;

import java.util.Random;

public class Main {
	public static void main(String[] args) {
		System.out.println("nonThread() test");
		nonThread();
		System.out.println("\nsimpleThreads() test");
		simpleThreads();
		System.out.println("\ncomplicatedThreads() test");
		complicatedThreads();
	}

	public static void nonThread() {
		Function exp = new Function() {
			@Override public double getLeftDomainBorder() { return Double.NEGATIVE_INFINITY; }
			@Override public double getRightDomainBorder() { return Double.POSITIVE_INFINITY; }
			@Override public double getFunctionValue(double x) { return Math.exp(x); }
		};
		double exact = Math.exp(1.0) - 1.0;
		double step = 1.0;
		double val;
		int iter = 0;
		do {
			val = Functions.integrate(exp, 0.0, 1.0, step);
			step /= 2.0;
			iter++;
		} while (Math.abs(val - exact) >= 1e-7 && iter < 60);
		System.out.println("Exact (exp) = " + exact + ", approx = " + val + ", step used ~ " + step*2.0);

		int tasks = 100;
		Task t = new Task(tasks);
		Random rnd = new Random();
		for (int i = 0; i < tasks; i++) {
			double base = 1.0 + rnd.nextDouble() * 9.0;
			Function f = new Log(base);
			double left = rnd.nextDouble() * 100.0;
			double right = 100.0 + rnd.nextDouble() * 100.0;
			double s = rnd.nextDouble();
			t.setTask(f, left, right, s);
			System.out.println("Source " + left + " " + right + " " + s);
			Task.TaskData d = t.getTask();
			double result = Functions.integrate(d.function, d.left, d.right, d.step);
			System.out.println("Result " + d.left + " " + d.right + " " + d.step + " " + result);
		}
	}

	public static void simpleThreads() {
		int tasks = 100;
		Task t = new Task(tasks);
		Thread gen = new Thread(new SimpleGenerator(t));
		Thread intg = new Thread(new SimpleIntegrator(t));
		gen.start();
		intg.start();
		try {
			gen.join();
			intg.join();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	public static void complicatedThreads() {
		int tasks = 100;
		Task t = new Task(tasks);
		OneSlotSemaphore sem = new OneSlotSemaphore();
		Generator g = new Generator(t, sem);
		Integrator in = new Integrator(t, sem);
		g.start();
		in.start();
		try {
			Thread.sleep(50);
			g.interrupt();
			in.interrupt();
			g.join();
			in.join();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}


