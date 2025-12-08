import functions.*;
import functions.basic.*;
import threads.*;
import java.util.Random;

public class Main {

    public static void nonThread() {
        Task task = new Task(100);
        Random random = new Random();

        for (int i = 0; i < task.getTasksCount(); i++) {
            int iteration = i + 1;
            System.out.println("\nИтерация " + iteration);

            try {
                double base = 1 + random.nextDouble() * 9;
                Function logFunction = new Log(base);
                task.setFunction(logFunction);

                double left = random.nextDouble() * 100;
                task.setLeftBorder(left);

                double right = 100 + random.nextDouble() * 100;
                task.setRightBorder(right);

                double step = random.nextDouble();
                task.setDiscretizationStep(step);

                System.out.println("Source " + left + " " + right + " " + step);

                double result = Functions.integrate(task.getFunction(),
                        task.getLeftBorder(),
                        task.getRightBorder(),
                        task.getDiscretizationStep());

                System.out.println("Result " + left + " " + right + " " + step + " " + result);

            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Неизвестная ошибка: " + e.getMessage());
            }

            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                // Игнорируем
            }
        }
    }

    public static void simpleThreads() {
        Task task = new Task(100);

        // Просто передаем task в потоки
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        generatorThread.setPriority(Thread.NORM_PRIORITY);
        integratorThread.setPriority(Thread.NORM_PRIORITY);

        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван: " + e.getMessage());
        }
    }

    public static void complicatedThreads() {
        // Создаем задание на 100 итераций
        Task task = new Task(2000);

        // Создаем семафор
        Semaphore semaphore = new Semaphore();

        // Создаем потоки
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        // Меняем приоритеты (для теста)
        generator.setPriority(Thread.NORM_PRIORITY);
        integrator.setPriority(Thread.NORM_PRIORITY);

        // Запускаем потоки
        generator.start();
        integrator.start();

        // Ждем 50 мс
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            System.out.println("Основной поток прерван");
        }

        // Прерываем потоки
        generator.interrupt();
        integrator.interrupt();

        // Ждем завершения
        try {
            generator.join();
            integrator.join();
        } catch (InterruptedException e) {
            System.out.println("Ожидание прервано");
        }
    }

    public static void main(String[] args) {

        Function exp = new Exp();

        double theoretical = Math.exp(1) - 1;
        double step = 0.001;

        double calculated = Functions.integrate(exp, 0, 1, step);

        System.out.println("Теоретическое значение " + theoretical);
        System.out.println("Вычисленное значение " + calculated + "шаг " + step);

        //  nonThread();

       // simpleThreads();

       // complicatedThreads();
    }
}