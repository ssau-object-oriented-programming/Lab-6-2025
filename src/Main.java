import functions.*;
import functions.basic.*;
import functions.meta.*;
import threads.*;
import java.util.Random;
import java.io.*;

public class Main {

    public static void main(String[] args) {
        complicatedThreads();
    }

    public static void complicatedThreads() {
        Task task = new Task();
        task.setTaskCount(100);
        Semaphore semaphore = new Semaphore();

        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);

        generator.start();
        integrator.start();

        try {
            Thread.sleep(50);

            System.out.println("\nПрерывание потоков после 50мс...");
            generator.interrupt();
            integrator.interrupt();

            generator.join();
            integrator.join();

            System.out.println("Все потоки завершены корректно");

        } catch (InterruptedException e) {
            System.out.println("Основной поток был прерван");
        }
    }

    public static void simpleThreads() {
        Task task = new Task();
        task.setTaskCount(100);

        Thread generator = new Thread(new SimpleGenerator(task));
        Thread integrator = new Thread(new SimpleIntegrator(task));

        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);

        generator.start();
        integrator.start();
    }




    private static void nonThread() {
        Task task = new Task();
        task.setTaskCount(100);
        Random random = new Random();
        for (int i = 0; i < task.getTaskCount(); i++) {
            double base = 1 + 9 * random.nextDouble();
            double leftX = 100 * random.nextDouble();
            double rightX = 100 + 100 * random.nextDouble();
            double step = random.nextDouble();
            if (step < 1e-6) {
                step = 1e-6;
            }
            task.setFunction(new Log(base));
            task.setLeftX(leftX);
            task.setRightX(rightX);
            task.setStep(step);

            System.out.printf("Source %.5f %.5f %.5f%n", task.getLeftX(), task.getRightX(), task.getStep());
            double result = Functions.integrate(task.getFunction(), task.getLeftX(), task.getRightX(), task.getStep());
            System.out.printf("Result %.5f %.5f %.5f %.10f%n", task.getLeftX(), task.getRightX(), task.getStep(), result);
        }
    }

    private static void testIntegration() {
        Function f = new Exp();
        double exactValue = 1.718281828;
        double step = 1;
        double numericValue;

        System.out.println("Интервал интегрирования: [" + 0 + "; " + 1 + "]");
        System.out.println("Теоретическое значение интеграла: " + exactValue);
        System.out.println();

        while (true) {
            numericValue = Functions.integrate(f, 0, 1, step);
            double error = Math.abs(numericValue - exactValue);

            System.out.printf(
                    "Шаг = %.10f | Численное значение = %.10f | Погрешность = %.10f%n", step, numericValue, error
            );
            if (error < 1e-7) {
                break;
            }
            step /= 10.0;
        }

        System.out.println();
        System.out.println("Итоговый шаг интегрирования: " + step);
        System.out.println("Итоговое значение интеграла: " + numericValue);
    }
}
