package threads;

public class OneSlotSemaphore {
	private boolean available = true;

	public synchronized void acquire() {
		while (!available) {
			try {
				wait();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
		available = false;
	}

	public synchronized void release() {
		available = true;
		notifyAll();
	}
}


