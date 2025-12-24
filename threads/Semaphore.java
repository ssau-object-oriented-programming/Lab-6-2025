package threads;

public class Semaphore {
    private boolean canWrite = true;
    private boolean dataReady = false; // Флаг что данные готовы для чтения
    private boolean allDataWritten = false; // Флаг что все данные записаны
    public synchronized void beginWrite() throws InterruptedException {
        while (!canWrite) {
            wait();
        }
        canWrite = false;
    }

    public synchronized void endWrite() {
        dataReady = true;
        notifyAll();
    }

    public synchronized void beginRead() throws InterruptedException {
        while (!dataReady && !allDataWritten) {
            wait();
        }
        if (dataReady) {
            canWrite = false; //блок записи пока читаем
        }
    }

    public synchronized void endRead() {
        canWrite = true;
        dataReady = false;
        canWrite = true;   // разрешаем новую запись
        notifyAll();
    }
    public synchronized void setAllDataWritten() {
        allDataWritten = true;
        notifyAll();
    }

    public synchronized boolean isAllDataWritten() {
        return allDataWritten;
    }

    public synchronized boolean hasDataToRead() {
        return dataReady;
    }
}