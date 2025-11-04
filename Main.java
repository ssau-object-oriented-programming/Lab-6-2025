import functions.*;
import functions.basic.*;
import functions.meta.*;
import threads.*;

import java.io.*;
import java.util.concurrent.Semaphore;

public class Main {
    public static void nonThread() {
        System.out.println("nonThreads");
        int taskCount = 100;
        Task obj = new Task(taskCount);
        for (int i = 0; i < obj.getCount();i++){ //Math.random() возвращает значения от [0;1)
            obj.setF(new Log((Math.random() * 9) + 1)); //[1;10)
            obj.setLeft(Math.random() * 100); //[0;100)
            obj.setRight(Math.random() * 100 + 100); //[100;200)
            obj.setDiskr(Math.random());//[0;1)
            System.out.println("Номер итерации "+i);
            System.out.println("Source <" + obj.getLeft() + "> <" + obj.getRight() + "> <"+ obj.getDiskr()+">");
            try {
                double result = Functions.integral(obj.getF(), obj.getLeft(), obj.getRight(), obj.getDiskr());
                System.out.println("Result <" + obj.getLeft() + "> <" + obj.getRight() + "> <"+ obj.getDiskr()+"> <" + result + ">");
                System.out.println();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        }
    }

    public static void simpleThreads() {
        System.out.println();
        System.out.println("simpleThreads");
        int taskCount = 100;
        Task obj = new Task(taskCount);
        Thread generator = new Thread(new SimpleGenerator(obj)); //в конструктор класса Thread передаем объект класса, реализующего интерфейс Runnable
        Thread integrator = new Thread (new SimpleIntegrator(obj));
        generator.start(); //запускаем потоки
        integrator.start();
        try {
                generator.join(); //ждем пока потоки закончат свое выполнение
                integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Исключение");
        }
        System.out.println();

    }
    public static void complicatedThreads() {
        System.out.println("complicatedThreads");
        int taskCount = 500;
        Task obj = new Task(taskCount);
        Semaphore semaphoreGen = new Semaphore(1);
        Semaphore semaphoreInt = new Semaphore(0);
        Generator generator = new Generator(obj, semaphoreGen, semaphoreInt);
        Integrator integrator = new Integrator(obj, semaphoreGen, semaphoreInt);
        generator.start(); //запускаем потоки
        integrator.start();
        try {
            Thread.sleep(50);
            generator.interrupt(); //прервали поток
            integrator.interrupt();
        } catch (InterruptedException e) {
            System.out.println("Исключение");
        }

        try {
            generator.join(); //ждем пока потоки закончат свое выполнение
            integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Исключение");
        }
    }
    public static void main(String[] s) throws InappropriateFunctionPointException {
        Function exp = new Exp();
        System.out.println("Теоретическое значение интеграла экспоненты: ");
        System.out.println(exp.getFunctionValue(1) - exp.getFunctionValue(0));
        System.out.println("Значение интеграла, вычисленное с помощью метода(шаг дискретизации 0.001): ");
        System.out.println(Functions.integral(exp, 0, 1, 0.001));
//        nonThread();
//        simpleThreads();
        complicatedThreads();

    }
}