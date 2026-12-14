import java.time.LocalDateTime;

// Concept: interface (abstraction). Anything the Scheduler can place in a time slot.
public interface Schedulable {
    int getDuration();
    LocalDateTime getDeadline();
    Priority getPriority();
}
