import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;

// Concepts: PriorityQueue, Comparator, ArrayList, HashMap.
// A simple priority-based method. It is NOT a mathematically optimal scheduler.
public class Scheduler {
    private ArrayList<ScheduleSlot> slots = new ArrayList<ScheduleSlot>();
    private ArrayList<Task> unscheduled = new ArrayList<Task>();
    private HashMap<Integer, String> reasons = new HashMap<Integer, String>();

    public ArrayList<ScheduleSlot> getSlots() { return slots; }
    public ArrayList<Task> getUnscheduled() { return unscheduled; }
    public String getReason(int taskId) { return reasons.get(taskId); }

    public synchronized void generate(ArrayList<Task> tasks, int dayStart, int dayEnd) {
        // 1. Completed tasks keep their old slots
        ArrayList<ScheduleSlot> kept = new ArrayList<ScheduleSlot>();
        for (ScheduleSlot s : slots) {
            for (Task t : tasks) {
                if (t.getId() == s.getTaskId() && t.getStatus() == Status.COMPLETED) kept.add(s);
            }
        }
        slots = kept;
        unscheduled.clear();
        reasons.clear();

        // 2. Put the remaining tasks in a PriorityQueue ordered by TaskComparator
        PriorityQueue<Task> queue = new PriorityQueue<Task>(11, new TaskComparator());
        for (Task t : tasks) {
            if (t.getStatus() != Status.COMPLETED) queue.add(t);
        }

        // 3. Take tasks in order and place each in the first free gap
        LocalDateTime midnight = LocalDate.now().atStartOfDay();
        while (!queue.isEmpty()) {
            Task t = queue.poll();
            int start = findFreeStart(t.getDuration(), dayStart);
            int end = start + t.getDuration();
            if (end > dayEnd) {
                unscheduled.add(t);
                reasons.put(t.getId(), "No free time left in the available hours.");
            } else if (midnight.plusMinutes(end).isAfter(t.getDeadline())) {
                unscheduled.add(t);
                reasons.put(t.getId(), "Would finish after its deadline.");
            } else {
                slots.add(new ScheduleSlot(t.getId(), start, end));
            }
        }

        // 4. Keep slots in chronological order
        Collections.sort(slots, new Comparator<ScheduleSlot>() {
            public int compare(ScheduleSlot a, ScheduleSlot b) { return a.getStart() - b.getStart(); }
        });
    }

    // Moves a cursor past busy slots until the gap before the next slot is big enough
    private int findFreeStart(int duration, int dayStart) {
        ArrayList<ScheduleSlot> sorted = new ArrayList<ScheduleSlot>(slots);
        Collections.sort(sorted, new Comparator<ScheduleSlot>() {
            public int compare(ScheduleSlot a, ScheduleSlot b) { return a.getStart() - b.getStart(); }
        });
        int cursor = dayStart;
        for (ScheduleSlot s : sorted) {
            if (s.getStart() - cursor >= duration) break;
            if (s.getEnd() > cursor) cursor = s.getEnd();
        }
        return cursor;
    }
}
