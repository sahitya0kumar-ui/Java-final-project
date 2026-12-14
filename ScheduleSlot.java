import java.io.Serializable;

// Concept: simple class / object. Times are minutes after midnight.
public class ScheduleSlot implements Serializable {
    private static final long serialVersionUID = 1L;
    private int taskId, start, end;

    public ScheduleSlot(int taskId, int start, int end) { this.taskId = taskId; this.start = start; this.end = end; }
    public int getTaskId() { return taskId; }
    public int getStart() { return start; }
    public int getEnd() { return end; }

    public static String formatTime(int minutes) { return String.format("%02d:%02d", minutes / 60, minutes % 60); }
    public String toString() { return formatTime(start) + " - " + formatTime(end); }
}
