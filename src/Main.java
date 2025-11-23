import functions.*;
import functions.basic.*;
import threads.*;

import static functions.Functions.integrate;
import java.io.*;
import java.util.concurrent.Semaphore;

public class Main {

    public void nonThread() {
        Task task = new Task(null, 0, 0, 0, 100);
        for (int i = 0; i < task.getTaskCount(); i++) {
            double base = 1 + Math.random() * 9;
            task.setFunction(new Log(base));
            task.setRightDomainBorder(100 + Math.random() * 100);
            task.setLeftDomainBorder(Math.random() * 100);
            task.setStep(0.1 + Math.random() * 0.9);
            System.out.println("Source: " + task.getLeftDomainBorder() + " " + task.getRightDomainBorder() + " " + task.getStep());
            double integrated = integrate(task.getFunction(), task.getLeftDomainBorder(), task.getRightDomainBorder(), task.getStep());
            System.out.println("Result: " + task.getLeftDomainBorder() + " " + task.getRightDomainBorder() + " " + task.getStep() + " " + integrated);
        }
    }

    public void simpleThread() throws InterruptedException {
        Task task = new Task(null, 0, 0, 0, 100);
        SimpleGenerator generator = new SimpleGenerator(task);
        SimpleIntegrator integrator = new SimpleIntegrator(task);
        Thread generatorThread = new Thread(generator);
        Thread integratorThread = new Thread(integrator);
        generatorThread.setPriority(Thread.MAX_PRIORITY);
        integratorThread.setPriority(Thread.MIN_PRIORITY);
        generatorThread.start();
        integratorThread.start();
        generatorThread.join();
        integratorThread.join();
    }

    public void complicatedThreads() throws InterruptedException {
        Task task = new Task(null, 0, 0, 0, 100);
        Semaphore writeSem = new Semaphore(1);
        Semaphore readSem = new Semaphore(0);
        Generator generator = new Generator(task, writeSem, readSem);
        Integrator integrator = new Integrator(task, writeSem, readSem);
        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);
        generator.start();
        integrator.start();
        Thread.sleep(50);
        generator.interrupt();
        integrator.interrupt();
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        double EPS = 1e-9;

        System.out.println("Проверка метода интегрирования:");
        Function exp = new Exp();
        double leftDomainBorder = 0;
        double rightDomainBorder = 1;
        double step = 0.1;
        double exact = Math.E - 1;
        double integrated = integrate(exp, leftDomainBorder, rightDomainBorder, step);
        while (Math.abs(integrated - exact) > EPS) {
            step /= 2;
            integrated = integrate(exp, leftDomainBorder, rightDomainBorder, step);
        }
        System.out.println("integratedExp = " + integrated + " при шаге: " + step);
        System.out.println();

        Main m = new Main();
        System.out.println("Проверка работы nonThread:");
        m.nonThread();
        System.out.println();

        System.out.println("Проверка работы simpleThread:");
        try {
            m.simpleThread();
        }
        catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println();

        System.out.println("Проверка работы complicatedThreads:");
        m.complicatedThreads();
    }
}
