package simulator;

public class Counter {
    private volatile int threadCounter = 0;

    public void incrementCounter() {
    	synchronized (this) {
    		threadCounter++;
    		}
    	}

    public void incrementByValue(int value) {
    	synchronized (this) {
    		threadCounter+=value;
    		}
    	}

    public synchronized int getCounter() {
        return threadCounter;
    }
}
