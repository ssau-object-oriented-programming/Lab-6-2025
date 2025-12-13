import functions.*;

public class Main {
    public static void main(String[] args) {

        // Подготовка данных
        double[] values = { 1.0, 2.0, 3.0, 4.0, 5.0 }; // y = x + 1 на интервале [0, 4]

        // Создание объектов функций
        ArrayTabulatedFunction fArray = new ArrayTabulatedFunction(0, 4, values);
        LinkedListTabulatedFunction fList = new LinkedListTabulatedFunction(0, 4, values);

        // 1. Проверка метода toString()
        System.out.println(" 1. Тест toString() ");
        System.out.println("ArrayTabulatedFunction: " + fArray.toString());
        System.out.println("LinkedListTabulatedFunction: " + fList.toString());

        // 2. Проверка метода equals()
        System.out.println("\n 2. Тест equals() ");

        // Создаем копию для сравнения
        ArrayTabulatedFunction fArraySame = new ArrayTabulatedFunction(0, 4, values);
        // Создаем функцию с другими значениями
        double[] valuesDiff = { 1.0, 2.0, 3.0, 4.0, 99.0 };
        LinkedListTabulatedFunction fListDiff = new LinkedListTabulatedFunction(0, 4, valuesDiff);

        System.out.println("Сравнение одинаковых объектов одного класса (Array vs Array): " +
                fArray.equals(fArraySame)); // Ожидается true

        System.out.println("Сравнение одинаковых объектов разных классов (Array vs List): " +
                fArray.equals(fList)); // Ожидается true

        System.out.println("Сравнение разных объектов (Array vs ListDiff): " +
                fArray.equals(fListDiff)); // Ожидается false

        // 3. Проверка метода hashCode()
        System.out.println("\n 3. Тест hashCode() ");

        System.out.println("Hash Array: " + fArray.hashCode());
        System.out.println("Hash List:  " + fList.hashCode());
        System.out.println("Согласованность (Hash Array == Hash List): " +
                (fArray.hashCode() == fList.hashCode()));

        // Изменение объекта и проверка изменения хэш-кода
        System.out.println("Изменение координаты Y у точки с индексом 0 (на 0.001)");
        fArraySame.setPointY(0, fArraySame.getPointY(0) + 0.001);

        System.out.println("Исходный Hash:  " + fArray.hashCode());
        System.out.println("Измененный Hash:" + fArraySame.hashCode());
        System.out.println("Хэш-коды различаются: " + (fArray.hashCode() != fArraySame.hashCode()));

        // 4. Проверка метода clone()
        System.out.println("\n 4. Тест clone() ");

        // Клонирование массива
        TabulatedFunction fArrayClone = (TabulatedFunction) fArray.clone();
        // Клонирование списка
        TabulatedFunction fListClone = (TabulatedFunction) fList.clone();

        System.out.println("Клон Array создан: " + fArrayClone.toString());
        System.out.println("Клон List создан:  " + fListClone.toString());

        // Проверка глубокого клонирования (изменяем оригинал, клон не должен меняться)
        System.out.println("Изменяем оригинальные объекты");

        // Меняем значение в оригиналах
        fArray.setPointY(2, 100.0);
        fList.setPointY(2, 100.0);

        System.out.printf("Оригинал Array (index 2): %.1f | Клон Array (index 2): %.1f%n",
                fArray.getPointY(2), fArrayClone.getPointY(2));

        System.out.printf("Оригинал List  (index 2): %.1f | Клон List  (index 2): %.1f%n",
                fList.getPointY(2), fListClone.getPointY(2));

        if (fArray.getPointY(2) != fArrayClone.getPointY(2) && fList.getPointY(2) != fListClone.getPointY(2)) {
            System.out.println(">> Клонирование является глубоким (изменение оригинала не затронуло клон).");
        } else {
            System.out.println(">> Ошибка: клонирование не глубокое!");
        }
    }
}