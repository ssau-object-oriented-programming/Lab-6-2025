import functions.*;
import threads.*;
import functions.basic.*;
import java.io.*;

public class Main {
	public static void main(String[] args) {
		// ----- Задание 1 -----
		System.out.println("----- Задание 1 -----");

		// Создаем экспоненту
		TabulatedFunction expFunction = TabulatedFunctions.tabulate(new Exp(), 0, 1, 1000);

		// Теоретическое значение (e**1 - e**0)
		double theoretical = Math.E - 1;
		System.out.printf("Теоретическое значение: %.10f%n", theoretical);

		// Проверяем с разными шагами
		double[] steps = {0.5, 0.1, 0.01, 0.001, 0.0001};

		for (double step : steps) {
			double computed = Functions.integrate(expFunction, 0, 1, step);
			double error = Math.abs(computed - theoretical);
			System.out.printf("Шаг %.4f: %.10f (погрешность: %.10f)", step, computed, error);
			System.out.println();
		}


		// ----- Задание 2 -----
		System.out.println("\n\n");
		System.out.println("----- Задание 2 -----");
		//nonThread(); // Последовательная версия

		// ----- Задание 3 -----
		System.out.println("\n\n");
		System.out.println("----- Задание 3 -----");
		//simpleThreads(); // Многопоточная версия

		// ----- Задание 4 -----
		System.out.println("\n\n");
		System.out.println("----- Задание 4 -----");
		complicatedThreads();
	}


	public static void nonThread() {
		Task task = new Task();
		task.setTasksCount(100); // Устанавливаем количество заданий

		for (int i = 0; i < task.getTasksCount(); i++) {
			try {
				// 1. Создаем логарифмическую функцию со случайным основанием от 1 до 10
				// Основание должно быть > 0 и != 1, поэтому используем диапазон [1.001, 10]
				double base = 1.001 + Math.random() * 8.999;
				Function logFunction = new Log(base);
				task.setFunction(logFunction);

				// 2-3. Устанавливаем случайные границы
				// Для логарифма x должен быть > 0, поэтому левая граница от 0.001 до 100
				task.setLeftX(0.001 + Math.random() * 99.999);    // [0.001, 100)
				task.setRightX(100 + Math.random() * 100);        // [100, 200)

				// 4. Устанавливаем случайный шаг дискретизации
				task.setStep(Math.random());                      // [0, 1)

				// 5. Выводим информацию о задании
				System.out.printf("Source %.6f %.6f %.6f%n", task.getLeftX(), task.getRightX(), task.getStep());

				// 5. Вычисляем интеграл
				double result = Functions.integrate(task.getFunction(),	task.getLeftX(), task.getRightX(), task.getStep());

				// 7. Выводим результат
				System.out.printf("Result %.6f %.6f %.6f %.6f%n",
						task.getLeftX(), task.getRightX(), task.getStep(), result);

			} catch (Exception e) {
				System.out.println("Ошибка при вычислении интеграла: " + e.getMessage());
				i++; // Пропускаем это задание
			}
		}
	}

	public static void simpleThreads() {
		Task task = new Task();
		task.setTasksCount(100); // Для теста возьмем 100 заданий

		// Создаем потоки
		Thread generatorThread = new Thread(new SimpleGenerator(task));
		Thread integratorThread = new Thread(new SimpleIntegrator(task));

		// Устанавливаем приоритеты
		generatorThread.setPriority(Thread.MIN_PRIORITY);
		integratorThread.setPriority(Thread.MAX_PRIORITY);

		// Запускаем потоки
		generatorThread.start();
		integratorThread.start();

		try {
			generatorThread.join();
			integratorThread.join();

		} catch (InterruptedException e) {
			System.out.println("Главный поток был прерван");
		}

		System.out.println("Многопоточная версия завершена");
	}

	public static void complicatedThreads() {
		Task task = new Task();
		task.setTasksCount(1000);

		Synchronizer synchronizer = new Synchronizer();

		// Создаем потоки
		Generator generator = new Generator(task, synchronizer);
		Integrator integrator = new Integrator(task, synchronizer);

		// Устанавливаем приоритеты
		generator.setPriority(Thread.NORM_PRIORITY);
		integrator.setPriority(Thread.NORM_PRIORITY);

		// Запускаем потоки
		generator.start();
		integrator.start();

		// Ждем 50 миллисекунд
		try {
			Thread.sleep(50);
		} catch (InterruptedException e) {
			System.out.println("Главный поток был прерван во время ожидания");
		}

		// Прерываем потоки
		System.out.println("Прерываем потоки...");
		generator.interrupt();
		integrator.interrupt();

		// Ждем завершения потоков
		try {
			generator.join(1000);
			integrator.join(1000);

			if (generator.isAlive()) {
				System.out.println("Generator все еще работает после таймаута");
			}
			if (integrator.isAlive()) {
				System.out.println("Integrator все еще работает после таймаута");
			}
		} catch (InterruptedException e) {
			System.out.println("Главный поток был прерван во время ожидания завершения потоков");
		}

		System.out.println("Многопоточная версия с семафорами завершена");
	}
}