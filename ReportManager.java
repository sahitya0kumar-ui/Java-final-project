import java.util.ArrayList;
import java.util.HashMap;

// Concepts: HashMap for counting, loops, simple calculations
public class ReportManager {
    public void print(ArrayList<Task> tasks) {
        int completed = 0, pending = 0, delayed = 0;
        HashMap<String, Integer> byPriority = new HashMap<String, Integer>();
        for (Task t : tasks) {
            if (t.getStatus() == Status.COMPLETED) completed++;
            else if (t.getStatus() == Status.DELAYED) delayed++;
            else pending++;
            String key = t.getPriority().toString();
            Integer old = byPriority.get(key);
            byPriority.put(key, old == null ? 1 : old + 1);
        }
        int total = tasks.size();
        System.out.println("Total: " + total + " | Completed: " + completed + " | Pending: " + pending + " | Delayed: " + delayed);
        for (Priority p : Priority.values()) {
            Integer n = byPriority.get(p.toString());
            System.out.println("  " + p + ": " + (n == null ? 0 : n));
        }
        System.out.println("Daily completion: " + (total == 0 ? 0 : completed * 100 / total) + "%");
    }
}
