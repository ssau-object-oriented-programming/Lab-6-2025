import functions.*;
import functions.basic.*;
import threads.*;
import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) {

        System.out.println("задание 1:");
        Function expFunction = new Exp();

        double theoreticValue = Math.E - 1;
        double integralValue = Functions.integrate(expFunction, 0, 1, 0.001);

        System.out.println("теоретическое значение: " + theoreticValue);
        System.out.println("значение полученное при помощи функции: " + integralValue);
        System.out.println("шаг = " + 0.001 + "\n");

        System.out.println("задание 2");
        nonThread();

        System.out.println("\nзадание 3");
        simpleThreads();

        System.out.println("\nзадание 4");
        try {
            complicatedThreads();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void nonThread() {
        Task t = new Task(100);
        for (int i = 0; i < t.getTasks(); i++) {
            t.setFunction(new Log(1 + (Math.random() * 9)));
            t.setLeftX(Math.random() * 100);
            t.setRightX(Math.random() * 100 + 100);
            t.setStep(Math.random());
            System.out.println("Source leftX = " + t.getLeftX() + " rightX = " + t.getRightX() + " step = " + t.getStep());
            double res = Functions.integrate(t.getFunction(), t.getLeftX(), t.getRightX(), t.getStep());
            System.out.println("Result leftX = " + t.getLeftX() + " rightX = " + t.getRightX() + " step = " + t.getStep() + " integrate = " + res);
        }
    }

    public static void simpleThreads() {
        Task task = new Task(100);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        generatorThread.start();
        integratorThread.start();

        integratorThread.setPriority(Thread.MAX_PRIORITY);
        generatorThread.setPriority(Thread.MIN_PRIORITY);

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void complicatedThreads() throws InterruptedException {
        Task task = new Task(1000);

        Semaphore writeSemaphore = new Semaphore(1);
        Semaphore readSemaphore = new Semaphore(0);

        Generator generator = new Generator(task, writeSemaphore, readSemaphore);
        Integrator integrator = new Integrator(task, writeSemaphore, readSemaphore);

        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);

        generator.start();
        integrator.start();

        Thread.sleep(50);

        generator.interrupt();
        integrator.interrupt();
    }
}