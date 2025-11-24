import functions.Function;
import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;

import java.util.concurrent.Semaphore;

public class Main
{
    public static void main(String[] args)
    {
        Function exp = new Exp();
        double expIntValue = Math.E - 1;
        double discStep = 1;
        double error;

        System.out.println("Вычисление интеграла с помощью функции:");

        do
        {
            double currentExpValue = Functions.definiteIntegralCalculation(exp, 0, 1, discStep);
            error = Math.abs(currentExpValue - expIntValue);

            System.out.printf("Значение интеграла\t|\tЗначение функции\t|\tШаг Дискретизации\t|\tПогрешность" +
                    "\n%.7f\t\t\t\t%.7f\t\t\t\t%.7f\t\t\t\t%.9f\n",expIntValue, currentExpValue, discStep, error);

            discStep /= 10;

            if(error < 1e-7)
                System.out.println("Точность достигнута\n\n");
        } while (error > 1e-7);

        nonThread();
        simpleThreads();
        complicatedThreads();

    }

    public static void nonThread()
    {
        Task task = new Task(100);

        System.out.println("Начало работы nonThread");

        for(int i = 0; i < task.getTaskCount(); i++)
        {
            task.setFunc(new Log(Math.random() * 9 + 1));
            task.setLeftBorderX(Math.random() * 100);
            task.setRightBorderX(Math.random() * 100 + 100);
            task.setDiscretizationStep(Math.random());

            System.out.printf("Source <%f> <%f> <%f>\n",
                    task.getLeftBorderX(), task.getRightBorderX(), task.getDiscretizationStep());

            try
            {
                System.out.printf("Result <%f> <%f> <%f> <%f>\n",
                        task.getLeftBorderX(), task.getRightBorderX(), task.getDiscretizationStep(),
                        Functions.definiteIntegralCalculation(task.getFunc(), task.getLeftBorderX(), task.getRightBorderX(), task.getDiscretizationStep()));
            } catch (Exception e)
            {
                System.out.println("Произошла ошибка при интегрировании: " + e.getMessage());
            }
        }

        System.out.println("nonThread успешно выполнен");
    }

    public static void simpleThreads()
    {
        System.out.println("\n\nТест простых потоков");

        // создаем общий объект задания
        Task task = new Task(100);

        // создаем потоки
        Thread simpleGeneratorThread = new Thread(new SimpleGenerator(task), "Generator");
        Thread simpleIntegratorThread = new Thread(new SimpleIntegrator(task), "Integrator");

        // Запускаем потоки
        simpleGeneratorThread.start();
        simpleIntegratorThread.start();

        // ждем завершения потоков
        try
        {
            simpleGeneratorThread.join();
            simpleIntegratorThread.join();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }

        System.out.println("Тест завершен");
    }

    public static void complicatedThreads()
    {
        System.out.println("\n\nТест сложных потоков");

        Semaphore sem = new Semaphore(1);
        Task task = new Task(100);

        Thread generatorThread = new Thread(new Generator(task, sem), "Generator");
        Thread integratorThread = new Thread(new Integrator(task, sem), "Integrator");

        generatorThread.setPriority(Thread.MAX_PRIORITY);
        integratorThread.setPriority(Thread.MIN_PRIORITY);

        System.out.println("Приоритет Generator: " + generatorThread.getPriority());
        System.out.println("Приоритет Integrator: " + integratorThread.getPriority());

        generatorThread.start();
        integratorThread.start();

        try
        {
            Thread.sleep(50);
        }
        catch (InterruptedException e)
        {
            System.out.println(e.getMessage());
        }

        integratorThread.interrupt();
        generatorThread.interrupt();
        System.out.println("Прерываем после 50мс");

        try
        {
            generatorThread.join(100);
            integratorThread.join(100);
        } catch (InterruptedException e)
        {
            System.out.println("Поток прерван");
        }

        System.out.println("Generator: " + (generatorThread.isAlive() ? "не завершен" : "завершен"));
        System.out.println("Integrator: " + (integratorThread.isAlive() ? "не завершен" : "завершен"));

        System.out.println("Тест завершен");

    }
}
