import java.time.LocalDateTime;

public class PersonalTask extends Task {
    private static final long serialVersionUID = 1L;
    public PersonalTask(int id, String title, String description, int duration,
                        LocalDateTime deadline, Priority priority) throws InvalidTaskException {
        super(id, title, description, duration, deadline, priority);
    }
    public String getCategory() { return "Personal"; }
}
