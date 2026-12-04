import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lab Task 4: Bank Transaction System Simulation
 * Multiple client threads perform random deposits/withdrawals on one account.
 * Thread safety: AtomicInteger + compareAndSet loop (withdrawals never overdraw).
 * The final balance is verified against the sum of all successful transactions.
 */
public class Task4_BankSimulation {

    static class BankAccount {
        private final AtomicInteger balance;
        private final AtomicInteger totalDeposited = new AtomicInteger(0);
        private final AtomicInteger totalWithdrawn = new AtomicInteger(0);
        private final AtomicInteger failedWithdrawals = new AtomicInteger(0);

        BankAccount(int initial) { balance = new AtomicInteger(initial); }

        void deposit(int amount) {
            balance.addAndGet(amount);
            totalDeposited.addAndGet(amount);
        }

        boolean withdraw(int amount) {
            while (true) {
                int current = balance.get();
                if (current < amount) {           // insufficient funds
                    failedWithdrawals.incrementAndGet();
                    return false;
                }
                if (balance.compareAndSet(current, current - amount)) {
                    totalWithdrawn.addAndGet(amount);
                    return true;
                }
                // another thread changed the balance first -> retry
            }
        }

        int getBalance() { return balance.get(); }
    }

    static class Client extends Thread {
        private final BankAccount account;
        private final int transactions;
        private final Random random = new Random();

        Client(String name, BankAccount account, int transactions) {
            super(name);
            this.account = account;
            this.transactions = transactions;
        }

        @Override
        public void run() {
            for (int i = 0; i < transactions; i++) {
                int amount = random.nextInt(500) + 1;       // 1..500
                if (random.nextBoolean()) {
                    account.deposit(amount);
                    System.out.printf("%-9s deposited  %4d%n", getName(), amount);
                } else if (account.withdraw(amount)) {
                    System.out.printf("%-9s withdrew   %4d%n", getName(), amount);
                } else {
                    System.out.printf("%-9s withdraw %4d FAILED (insufficient funds)%n", getName(), amount);
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int INITIAL = 1000, CLIENTS = 5, TX_PER_CLIENT = 20;
        BankAccount account = new BankAccount(INITIAL);

        Client[] clients = new Client[CLIENTS];
        for (int i = 0; i < CLIENTS; i++) {
            clients[i] = new Client("Client-" + (i + 1), account, TX_PER_CLIENT);
            clients[i].start();
        }
        for (Client c : clients) c.join();

        int expected = INITIAL + account.totalDeposited.get() - account.totalWithdrawn.get();
        System.out.println("\n--- Summary ---");
        System.out.println("Initial balance    : " + INITIAL);
        System.out.println("Total deposited    : " + account.totalDeposited.get());
        System.out.println("Total withdrawn    : " + account.totalWithdrawn.get());
        System.out.println("Failed withdrawals : " + account.failedWithdrawals.get());
        System.out.println("Expected balance   : " + expected);
        System.out.println("Actual balance     : " + account.getBalance());
        System.out.println(expected == account.getBalance() ? "RESULT: Balance is accurate (thread-safe)." : "RESULT: MISMATCH!");
    }
}
