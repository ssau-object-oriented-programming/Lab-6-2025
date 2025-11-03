import functions.*;
import functions.basic.*;
import java.util.concurrent.Semaphore;
import threads.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Интергал от експоненты:");
        System.out.println(Functions.integrate(new Exp(), 0, 1, 1e-4));
        System.out.println();
        nonThread();
        simpleThreads();
        complicateThreads();
    }

    private static void nonThread() {
        System.out.println("nonThread:");
        Task t = new Task(100);
        for (int i = 0; i < t.getTasksCount(); ++i) {
            t.setFunction(new Log(Math.random() * 10 + 1));
            t.setLeftX(Math.random() * 101);
            t.setRightX(Math.random() * 101 + 100);
            t.setStep(Math.random());
            System.out.printf("Source левая граница: %f правая граница: %f шаг дискретизации: %f\n", t.getLeftX(), t.getRightX(), t.getStep());
            System.out.printf("Result левая граница: %f правая граница: %f шаг дискретизации: %f результат интегрирования: %f\n", t.getLeftX(), t.getRightX(), t.getStep(), Functions.integrate(t.getFunction(), t.getLeftX(), t.getRightX(), t.getStep()));
        }
    }

    private static void simpleThreads() {
        System.out.println("simpleThreads:");
        Task t = new Task(100);
        Thread generatorThread = new Thread(new SimpleGenerator(t));
        Thread integratorThread = new Thread(new SimpleIntegrator(t));
        generatorThread.start();
        integratorThread.start();
    }

    private static void complicateThreads() {
        System.out.println("comlicateThreads:");
        Task task = new Task(100);
        Semaphore writeSemaphore = new Semaphore(1, true);
        Semaphore readSemaphore = new Semaphore(0, false);
        Generator generator = new Generator(task, writeSemaphore, readSemaphore);
        Integrator integrator = new Integrator(task, writeSemaphore, readSemaphore);
        generator.start();
        integrator.start();
    }
}