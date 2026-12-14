import java.io.IOException;

// Concept: basic multithreading. Saves tasks in the background every 60 seconds.
public class AutoSaver extends Thread {
    private TaskManager manager;
    private String fileName;
    private volatile boolean running = true;

    public AutoSaver(TaskManager manager, String fileName) {
        this.manager = manager;
        this.fileName = fileName;
        setDaemon(true);
    }
    public void stopSaving() { running = false; }

    public void run() {
        while (running) {
            try {
                Thread.sleep(60000);
                manager.save(fileName);
            } catch (InterruptedException e) {
                return;
            } catch (IOException e) {
                System.out.println("Auto-save failed: " + e.getMessage());
            }
        }
    }
}
