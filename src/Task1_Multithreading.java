public class Task1_Multithreading {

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

        t1.join();
        t2.join();
        System.out.println("Both threads finished.");
    }
}
