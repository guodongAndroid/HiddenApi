package rikka.hidden.compat.util;

public final class RunSuspend<T> {

    public static final long DEFAULT_AWAIT_TIMEOUT_DURATION = 3_000L;

    private T result;

    public synchronized void resumeWith(T result) {
        this.result = result;
        notifyAll();
    }

    public synchronized T await() {
        while (result == null) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for result", e);
            }
        }
        return result;
    }

    public synchronized T await(long timeout) {
        if (timeout <= 0L) {
            throw new IllegalArgumentException("timeout <= 0L");
        }

        while (result == null) {
            try {
                wait(timeout);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for result", e);
            }
            break;
        }

        return result;
    }
}
