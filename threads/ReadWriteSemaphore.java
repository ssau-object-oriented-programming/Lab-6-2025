package threads;

/**
 * Одноместный семафор, различающий операции чтения и записи.
 * Позволяет одному потоку писать и одному потоку читать,
 * но не одновременно.
 */
public class ReadWriteSemaphore {
    private boolean canWrite = true;   // Можно писать (изначально можно)
    private boolean canRead = false;   // Можно читать (изначально нельзя)
    
    /**
     * Начать операцию записи.
     * Блокирует поток, если в данный момент нельзя писать.
     */
    public synchronized void startWrite() throws InterruptedException {
        while (!canWrite) {
            wait();
        }
        canWrite = false; // Захватываем право на запись
    }
    
    /**
     * Завершить операцию записи и разрешить чтение.
     */
    public synchronized void endWrite() {
        canRead = true; // Разрешаем чтение
        notifyAll();    // Будим потоки, ожидающие чтения
    }
    
    /**
     * Начать операцию чтения.
     * Блокирует поток, если в данный момент нельзя читать.
     */
    public synchronized void startRead() throws InterruptedException {
        while (!canRead) {
            wait();
        }
        canRead = false; // Захватываем право на чтение
    }
    
    /**
     * Завершить операцию чтения и разрешить запись.
     */
    public synchronized void endRead() {
        canWrite = true; // Разрешаем запись
        notifyAll();     // Будим потоки, ожидающие записи
    }
}