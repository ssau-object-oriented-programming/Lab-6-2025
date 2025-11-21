import functions.Function;
import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;
import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) { // главный метод программы
        System.out.println("=== Task 1: Exponential function integration ==="); // выводим заголовок первого задания

        Function expFunction = new Exp(); // создаем экспоненциальную функцию

        double left = 0; // задаем левую границу интегрирования
        double right = 1; // задаем правую границу интегрирования
        double theoreticalValue = Math.E - 1; // вычисляем теоретическое значение интеграла

        System.out.println("Theoretical value: " + theoreticalValue); // выводим теоретическое значение

        double step = 1.0; // начинаем с шага 1.0
        double calculatedValue; // переменная для вычисленного значения
        double difference; // переменная для разницы

        do { // начинаем цикл подбора шага
            step /= 2; // уменьшаем шаг в два раза
            calculatedValue = Functions.integral(expFunction, left, right, step); // вычисляем интеграл
            difference = Math.abs(calculatedValue - theoreticalValue); // вычисляем разницу
            System.out.printf("Step: %.10f, Calculated: %.10f, Difference: %.10f%n",
                    step, calculatedValue, difference); // выводим информацию о текущем шаге
        } while (difference > 1e-7); // продолжаем пока разница больше 1e-7

        System.out.printf("Required step for 1e-7 accuracy: %.10f%n%n", step); // выводим найденный шаг

        System.out.println("=== Task 2: nonThread ==="); // выводим заголовок второго задания
        nonThread(); // вызываем метод последовательного выполнения

        System.out.println("\n=== Task 3: SimpleThreads ==="); // выводим заголовок третьего задания
        simpleThreads(); // вызываем метод с простыми потоками

        System.out.println("\n=== Task 4: ComplicatedThreads ==="); // выводим заголовок четвертого задания
        complicatedThreads(); // вызываем метод со сложными потоками
    }

    public static void nonThread() { // метод последовательного выполнения
        Task task = new Task(null, 0, 0, 0, 100); // создаем задание на 100 итераций

        for (int i = 0; i < task.getCount(); i++) { // цикл по количеству заданий
            final double base = 1 + Math.random() * 9; // генерируем основание логарифма
            Log logFunction = new Log(base); // создаем логарифмическую функцию

            double leftBorder = Math.random() * 100; // генерируем левую границу
            double rightBorder = 100 + Math.random() * 100; // генерируем правую границу
            double step = Math.random(); // генерируем шаг

            task.setFunc(logFunction); // устанавливаем функцию в задание
            task.setLeftBorder(leftBorder); // устанавливаем левую границу
            task.setRightBorder(rightBorder); // устанавливаем правую границу
            task.setStep(step); // устанавливаем шаг

            System.out.printf("Source %.4f %.4f %.4f%n",
                    task.getLeftBorder(), task.getRightBorder(), task.getStep()); // выводим исходные данные

            try { // пробуем вычислить интеграл
                double result = Functions.integral(task.getFunc(), // вычисляем интеграл
                        task.getLeftBorder(),
                        task.getRightBorder(),
                        task.getStep());

                System.out.printf("Result %.4f %.4f %.4f %.4f%n", // выводим результат
                        task.getLeftBorder(), task.getRightBorder(),
                        task.getStep(), result);
            } catch (IllegalArgumentException e) { // если ошибка в аргументах
                System.out.printf("Error: %s%n", e.getMessage()); // выводим сообщение об ошибке
            }
        }
    }

    public static void simpleThreads() { // метод с простыми потоками
        Task task = new Task(null, 0, 0, 0, 100); // создаем задание на 100 итераций

        Thread generatorThread = new Thread(new SimpleGenerator(task)); // создаем поток генератора
        Thread integratorThread = new Thread(new SimpleIntegrator(task)); // создаем поток интегратора

        generatorThread.setPriority(Thread.MAX_PRIORITY); // устанавливаем высокий приоритет генератору
        integratorThread.setPriority(Thread.MIN_PRIORITY); // устанавливаем низкий приоритет интегратору

        generatorThread.start(); // запускаем поток генератора
        integratorThread.start(); // запускаем поток интегратора

        try { // ждем завершения потоков
            generatorThread.join(); // ждем завершения генератора
            integratorThread.join(); // ждем завершения интегратора
        } catch (InterruptedException e) { // если главный поток прервали
            System.out.println("Main thread was interrupted"); // сообщаем о прерывании
        }
    }

    public static void complicatedThreads() { // метод со сложными потоками
        Task task = new Task(null, 0, 0, 0, 100); // создаем задание на 100 итераций
        Semaphore semaphore = new Semaphore(1); // создаем семафор с одним разрешением

        Generator generator = new Generator(task, semaphore); // создаем генератор с семафором
        Integrator integrator = new Integrator(task, semaphore); // создаем интегратор с семафором

        generator.setPriority(Thread.MAX_PRIORITY); // устанавливаем высокий приоритет генератору
        integrator.setPriority(Thread.MIN_PRIORITY); // устанавливаем низкий приоритет интегратору

        System.out.println("Starting threads with MAX/MIN priorities..."); // сообщаем о запуске
        generator.start(); // запускаем генератор
        integrator.start(); // запускаем интегратор

        try { // ждем 50 миллисекунд
            Thread.sleep(50); // пауза 50 мс
        } catch (InterruptedException e) { // если прервали во время сна
            System.out.println("Main thread sleep interrupted"); // сообщаем
        }

        System.out.println("Interrupting threads after 50ms..."); // сообщаем о прерывании
        generator.interrupt(); // прерываем генератор
        integrator.interrupt(); // прерываем интегратор

        try { // ждем завершения потоков
            generator.join(1000); // ждем генератор не более 1 секунды
            integrator.join(1000); // ждем интегратор не более 1 секунды

            if (generator.isAlive()) { // если генератор еще жив
                System.out.println("Generator did not finish in time"); // сообщаем
            }
            if (integrator.isAlive()) { // если интегратор еще жив
                System.out.println("Integrator did not finish in time"); // сообщаем
            }
        } catch (InterruptedException e) { // если прервали во время ожидания
            System.out.println("Main thread interrupted while joining"); // сообщаем
        }

        System.out.println("complicatedThreads completed"); // сообщаем о завершении
    }
}