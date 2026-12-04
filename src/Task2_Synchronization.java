public class Task2_Synchronization {

    static class UnsafeCounter {
        private int count = 0;
        void increment() {
            int temp = count;
            Thread.yield();
            count = temp + 1;
        }
        int get() { return count; }
    }

    static class SafeCounter {
        private int count = 0;
        synchronized void increment() { count++; }
        synchronized int get() { return count; }
    }

    interface Counter { void increment(); int get(); }

    static int run(Counter counter, int threads, int perThread) throws InterruptedException {
        Thread[] workers = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < perThread; j++) counter.increment();
            }, "Worker-" + (i + 1));
            workers[i].start();
        }
        for (Thread t : workers) t.join();
        return counter.get();
    }

    public static void main(String[] args) throws InterruptedException {
        final int THREADS = 3, PER_THREAD = 100;

        UnsafeCounter unsafe = new UnsafeCounter();
        int unsafeResult = run(new Counter() {
            public void increment() { unsafe.increment(); }
            public int get() { return unsafe.get(); }
        }, THREADS, PER_THREAD);
        System.out.println("Unsynchronized (3 x 100, expected 300): " + unsafeResult);

        SafeCounter safe = new SafeCounter();
        int safeResult = run(new Counter() {
            public void increment() { safe.increment(); }
            public int get() { return safe.get(); }
        }, THREADS, PER_THREAD);
        System.out.println("Synchronized   (3 x 100, expected 300): " + safeResult);
    }
}
