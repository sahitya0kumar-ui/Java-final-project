import java.util.ArrayList;

// Concept: nested loops and conditions. Two slots conflict if their time ranges overlap.
public class ConflictDetector {
    public ArrayList<ScheduleSlot[]> findConflicts(ArrayList<ScheduleSlot> slots) {
        ArrayList<ScheduleSlot[]> conflicts = new ArrayList<ScheduleSlot[]>();
        for (int i = 0; i < slots.size(); i++) {
            for (int j = i + 1; j < slots.size(); j++) {
                ScheduleSlot a = slots.get(i), b = slots.get(j);
                if (a.getStart() < b.getEnd() && b.getStart() < a.getEnd()) {
                    conflicts.add(new ScheduleSlot[] { a, b });
                }
            }
        }
        return conflicts;
    }
}
