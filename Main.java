import functions.*;
import functions.basic.*;
import functions.meta.*;
import threads.*;
import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        System.out.println("Задание 1:");
        testIntegration();

        System.out.println("Задание 2");
        nonThread();

        System.out.println("Задание 3");
        simpleThreads();

        Thread.sleep(1000);


        System.out.println("Задание 4");
        complicatedThreads();
    }


    public static void testIntegration() {
        Function expFunction = new Exp();
        double theoreticalValue = Math.E - 1;

        double step = 0.1;

        while (step > 1e-10) {
            double result = Functions.integrate(expFunction, 0, 1, step);
            double error = Math.abs(result - theoreticalValue);

            if (error < 1e-7) {
                System.out.println("Требуемый шаг: " + step);
                break;
            }
            step /= 2;
        }
    }

    // Задание 2
    public static void nonThread() {
        Task task = new Task(100);

        for (int i = 0; i < task.getTasks(); i++) {
            task.setFunction(new Log(1 + (Math.random() * 9)));
            task.setLeftX(Math.random() * 100);
            task.setRightX(Math.random() * 100 + 100);
            task.setStep(Math.random());

            System.out.println("Source " + task.getLeftX() + " " + task.getRightX() + " " + task.getStep());

            try {
                double result = Functions.integrate(task.getFunction(), task.getLeftX(), task.getRightX(), task.getStep());
                System.out.println("Result " + task.getLeftX() + " " + task.getRightX() + " " + task.getStep() + " " + result);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println();
    }

    // Задание 3
    public static void simpleThreads() {
        Task task = new Task(100);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Прервано");
        }
        System.out.println();
    }

    // Задание 4
    public static void complicatedThreads() throws InterruptedException {
        Task task = new Task(100);
        Semaphore semaphore = new Semaphore(1);

        Thread generatorThread = new Generator(task, semaphore);
        Thread integratorThread = new Integrator(task, semaphore);

        generatorThread.start();
        integratorThread.start();

        Thread.sleep(1000); // Увеличить до 1000 мс (1 секунда)
        generatorThread.interrupt();
        integratorThread.interrupt();

        generatorThread.join();
        integratorThread.join();
        System.out.println();
    }
}