import java.time.LocalDateTime;

// Concept: inheritance + method overriding
public class StudyTask extends Task {
    private static final long serialVersionUID = 1L;
    public StudyTask(int id, String title, String description, int duration,
                     LocalDateTime deadline, Priority priority) throws InvalidTaskException {
        super(id, title, description, duration, deadline, priority);
    }
    public String getCategory() { return "Study"; }
}
