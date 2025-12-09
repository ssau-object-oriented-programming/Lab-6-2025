import functions.*;
import functions.basic.*;
import java.util.Random;
import threads.*;



public class Main {
    public static void main(String[] args) {
        Function exp = new Exp();
        double leftX = 0.0;
        double rightX = 1.0;
        double step = 0.1;

        double integral = Functions.integrate(exp, leftX, rightX, step);
        double theoreticalIntegral = Math.exp(1.0) - Math.exp(0.0);

        System.out.println("Integral for step " + step + ":" + integral);
        System.out.println("Teoretical integral: " + theoreticalIntegral);
        System.out.println("Difference: " + Math.abs(integral - theoreticalIntegral));

        double delta = 1e-7;
        double currentStep = step;
        boolean fit = false;
        for (int i = 0; i < 100; i++) {
            integral = Functions.integrate(exp, leftX, rightX, currentStep);
            double difference = Math.abs(integral - theoreticalIntegral);
            System.out.printf("\nStep = %e, Integral = %.8f, Difference = %e", currentStep, integral, difference);

            if(difference < delta) {
                System.out.println("\nDelta = 1e-7 with step " + currentStep);
                fit = true;
                break;
            }

            currentStep /= 2.0;

        }

        if (!fit) {
            System.out.println("\nAccuracy isn't achieved with step " + step);
        }
        System.out.println();
        nonThread();
        System.out.println();
        simpleThreads();
        System.out.println();
        complicatedThreads();
    }

    public static void nonThread() {
        Task task = new Task();
        Random random = new Random();

        int taskCount = 100 + random.nextInt(100);
        task.setTaskCount(taskCount);
        System.out.println("task count: " + taskCount);

        for (int i = 0; i < taskCount; i++) {
            //функция логарифма с основанием (1;10)
            double base = 1.0 + 9 * random.nextDouble();
            Function log = new Log(base);
            task.setFunction(log);

            //Левая граница (0; 100)
            double left = 100 * random.nextDouble();
            task.setLeftBorder(left);

            //Правая граница (100; 200)
            double right = 100 + 100 * random.nextDouble();
            task.setRightBorder(right);

            //Шаг дискретизации (0; 1)
            double step = random.nextDouble();
            task.setStep(step);
            System.out.printf("Source %d: left=%.4f, right=%.4f, step=%.4f%n", i, left, right, step);

            try {
                double integral = Functions.integrate(log, left, right, step);
                System.out.printf("Source %d: left=%.4f, right=%.4f, step=%.4f, result=%.8f%n", i, left, right, step, integral);
            } catch (IllegalArgumentException e) {
                System.out.printf("Sourse %d: Ошибка - %s%n", i, e.getMessage());
            }
        }
    }

    public static void simpleThreads() {
        Task task = new Task();
        Random random = new Random();
        int taskCount = 100 + random.nextInt(100);
        task.setTaskCount(taskCount);

        System.out.println("__Simple Threads__");
        System.out.println("task count: " + taskCount);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        generatorThread.setPriority(Thread.NORM_PRIORITY); //приоритеты
        integratorThread.setPriority(Thread.NORM_PRIORITY);

        // Запуск потоков
        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted");
        }
    }

    public static void complicatedThreads() {
        System.out.println("__Complicated Threads__");
        Task task = new Task();
        Random random = new Random();
        Semaphore semaphore = new Semaphore();

        int taskCount = 100 + random.nextInt(100);
        task.setTaskCount(taskCount);
        System.out.println("task count: " + taskCount);

        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        generator.setPriority(Thread.NORM_PRIORITY); //приоритеты
        integrator.setPriority(Thread.NORM_PRIORITY);

        generator.start();
        integrator.start();

        try {
            // Ждём завершения потоков
            generator.join();
            integrator.join();
            System.out.println("Both threads completed normally");
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted while waiting");
            // Прерываем потоки, если главный поток прервали
            generator.interrupt();
            integrator.interrupt();
            
            // Ждём завершения после прерывания
            try {
                generator.join(1000);
                integrator.join(1000);
            } catch (InterruptedException e2) {
                System.out.println("Main thread interrupted while joining after interrupt");
            }
        }
    }
}