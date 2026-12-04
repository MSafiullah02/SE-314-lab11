import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Lab Task 3: Concurrent Data Structures
 * Multiple writer and reader threads share a CopyOnWriteArrayList and a ConcurrentHashMap
 * with no explicit synchronization.
 */
public class Task3_ConcurrentDataStructures {

    public static void main(String[] args) throws InterruptedException {
        final int WRITERS = 3, READERS = 2, ITEMS_PER_WRITER = 5;

        List<String> sharedList = new CopyOnWriteArrayList<>();
        Map<String, Integer> sharedMap = new ConcurrentHashMap<>();

        Thread[] threads = new Thread[WRITERS + READERS];

        // Writer threads: add to list and update map
        for (int w = 0; w < WRITERS; w++) {
            final int id = w + 1;
            threads[w] = new Thread(() -> {
                for (int i = 1; i <= ITEMS_PER_WRITER; i++) {
                    String item = "Writer" + id + "-Item" + i;
                    sharedList.add(item);
                    sharedMap.put(item, i * id);
                    // merge() is atomic on ConcurrentHashMap: shared tally of all writes
                    sharedMap.merge("TOTAL_WRITES", 1, Integer::sum);
                    System.out.println("[Writer-" + id + "] added " + item);
                    sleep(50);
                }
            }, "Writer-" + id);
        }

        // Reader threads: iterate while writers modify (no ConcurrentModificationException)
        for (int r = 0; r < READERS; r++) {
            final int id = r + 1;
            threads[WRITERS + r] = new Thread(() -> {
                for (int i = 0; i < 5; i++) {
                    // iteration works on a snapshot of the list
                    int seen = 0;
                    for (String s : sharedList) seen++;
                    System.out.println("[Reader-" + id + "] sees " + seen + " items, map size = " + sharedMap.size());
                    sleep(70);
                }
            }, "Reader-" + id);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("\n--- Final State ---");
        System.out.println("List size        : " + sharedList.size() + " (expected " + (WRITERS * ITEMS_PER_WRITER) + ")");
        System.out.println("TOTAL_WRITES     : " + sharedMap.get("TOTAL_WRITES") + " (expected " + (WRITERS * ITEMS_PER_WRITER) + ")");
        System.out.println("Map size         : " + sharedMap.size() + " (expected " + (WRITERS * ITEMS_PER_WRITER + 1) + ")");
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
