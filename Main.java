import functions.*;
import functions.basic.*;
import threads.*;
import java.util.concurrent.Semaphore;

public class Main {
    private static long startTime;
    public static void main(String[] args) {
        /*System.out.println("Task 1");
        testIntegral();*/

        /*System.out.println("\n\nTask 2");
        nonThread();*/

        /*System.out.println("\n\nTask 3");
        simpleThreads();*/

        startTime = System.currentTimeMillis();
        System.out.println("Task 4");

        complicatedThreads();
        System.out.println("It took " + getElapsedSeconds() + " ms");

        System.out.println("Done!");

    }
    public static double getElapsedSeconds() {
        long elapsedMillis = System.currentTimeMillis() - startTime;
        return elapsedMillis;
    }
    public static void testIntegral(){

        Exp exponenta = new Exp();
        double exact = Math.E - 1;
        double diff = 0;
        double nonExact = 0;
        double step = 1;
        double lastValidStep = step;
        do {
            nonExact = Functions.integrate(exponenta, 0,1, step);
            System.out.println("Integral: " + nonExact + " step: " + step);
            diff = Math.abs(exact - nonExact);
            lastValidStep = step;
            step /= 2;
        } while (diff >= 1e-7);

        System.out.printf("Difference is 1e-7 at step " + lastValidStep + " diff: " + diff);
    }
    public static void nonThread(){
        Task task1 = new Task();
        task1.setTaskCount(100);
        for (int i = 0; i < task1.getTaskCount(); i++){
            Function func = (new Log(Math.random()*10 + 1));
            double a = Math.random()*100+1;
            double b = 100 + Math.random() * 100;
            double step = Math.random();
            System.out.printf("Source: left border: %f, \n        right border: %f, \n        step: %f\n\n",
                    a, b, step);

            double res = Functions.integrate(func, a, b, step);
            System.out.printf("Result: left border: %f \n        right border: %f \n        step: %f \n        integration result: %.2f\n\n\n",
                    a, b, step, res);

        }
    }
    public static void simpleThreads() {
        Task task = new Task();
        task.setTaskCount(100);

        SimpleGenerator generator = new SimpleGenerator(task);
        SimpleIntegrator integrator = new SimpleIntegrator(task);

        Thread generatorThread = new Thread(generator);
        Thread integratorThread = new Thread(integrator);

        /*generatorThread.setPriority(10);
        integratorThread.setPriority(1); */
        /*System.out.println("Generator priority: " + generatorThread.getPriority());
        System.out.println("Integrator priority: " + integratorThread.getPriority());*/

        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted");
        }
    }
    public static void complicatedThreads(){
        Task task = new Task();
        task.setTaskCount(100);
        Semaphore semaphore = new Semaphore(1);
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);
        //generator.setPriority(10);
        //integrator.setPriority(1);
        /*System.out.println("generator prioritry: " + generator.getPriority());
        System.out.println("integrator priority: " + integrator.getPriority());*/
        //generator.setName("lupa");
        //integrator.setName("pupa");
        generator.start();
        integrator.start();

        // System.out.println("now is working thread" + Thread.currentThread().getName());

        try {
            System.out.println("Waiting fo 50 ms");
            Thread.sleep(50);
        } catch (InterruptedException e) {
            System.out.println("General thread was interrupted");
            return;

        }
        //System.out.println("now is working thread" + Thread.currentThread().getName());
        System.out.println("Threads will be interrupted in 50 ms");

        generator.interrupt();
        System.out.println("Generator.INTERRUPT()!!!!!!");
        System.out.println("Time since start: " + getElapsedSeconds() + " ms");
        // System.out.println("now is working thread" + Thread.currentThread().getName());
        System.out.println("Generator state: " + generator.getState());
        integrator.interrupt();
        System.out.println("Integrator.INTERRUPT()!!!!!!");
        System.out.println("Time since start: " + getElapsedSeconds() + " ms");
        System.out.println("Integrator state: " + integrator.getState());
        try {
            System.out.println("Please wait for thread's finish");

            generator.join(2000);
            integrator.join(2000);

            if (generator.isAlive()) {
                System.out.println("Generator was not done in 2 sec");
            }
            if (integrator.isAlive()) {
                System.out.println("Integrator was not done in 2 sec");
            }

        } catch (InterruptedException e) {
            System.out.println("General thread was interrupted");
        }

    }

}
