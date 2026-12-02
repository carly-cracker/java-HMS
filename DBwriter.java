import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class DBwriter implements Runnable {
    private static final BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();
    private static final Runnable STOP = () -> {};

    public static void submit(Runnable task) {
        if (Database.isAvailable()) queue.add(task);
    }

    public static void stop() { queue.add(STOP); }

    @Override
    public void run() {
        try {
            while (true) {
                Runnable task = queue.take();
                if (task == STOP) break;
                try {
                    task.run();
                } catch (RuntimeException e) {
                    System.out.println("DB write failed: " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}