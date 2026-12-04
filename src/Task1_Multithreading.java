/**
 * Lab Task 1: Introduction to Multithreading
 * Thread 1 (extends Thread)      -> prints numbers 1..10
 * Thread 2 (implements Runnable) -> prints squares of 1..10
 */
public class Task1_Multithreading {

    // Approach 1: extending the Thread class
    static class NumberThread extends Thread {
        NumberThread() { super("Number-Thread"); }

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[" + getName() + "] Number: " + i);
                try { Thread.sleep(100); } catch (InterruptedException e) { return; }
            }
        }
    }

    // Approach 2: implementing the Runnable interface
    static class SquareTask implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[" + Thread.currentThread().getName() + "] Square of " + i + " = " + (i * i));
                try { Thread.sleep(100); } catch (InterruptedException e) { return; }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new NumberThread();
        Thread t2 = new Thread(new SquareTask(), "Square-Thread");

        t1.start();
        t2.start();

        // wait for both threads to finish
        t1.join();
        t2.join();
        System.out.println("Both threads finished.");
    }
}
