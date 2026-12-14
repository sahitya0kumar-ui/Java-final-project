import java.util.Comparator;

// Concept: Comparator. Delayed tasks last, then priority, then earliest deadline.
public class TaskComparator implements Comparator<Task> {
    public int compare(Task a, Task b) {
        boolean aDelayed = a.getStatus() == Status.DELAYED;
        boolean bDelayed = b.getStatus() == Status.DELAYED;
        if (aDelayed != bDelayed) return aDelayed ? 1 : -1;
        int p = a.getPriority().ordinal() - b.getPriority().ordinal();
        if (p != 0) return p;
        return a.getDeadline().compareTo(b.getDeadline());
    }
}
