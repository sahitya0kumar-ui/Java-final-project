import java.io.Serializable;
import java.time.LocalDateTime;

// Concepts: abstract class, encapsulation (private fields), constructor, interface implementation
public abstract class Task implements Schedulable, Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String description;
    private int duration;          // minutes
    private LocalDateTime deadline;
    private Priority priority;
    private Status status;

    public Task(int id, String title, String description, int duration,
                LocalDateTime deadline, Priority priority) throws InvalidTaskException {
        setTitle(title);
        setDuration(duration);
        if (deadline == null) throw new InvalidTaskException("Deadline is required.");
        this.id = id;
        this.description = description;
        this.deadline = deadline;
        this.priority = priority;
        this.status = Status.PENDING;
    }

    // Polymorphism: each subclass gives its own category
    public abstract String getCategory();

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getDuration() { return duration; }
    public LocalDateTime getDeadline() { return deadline; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }

    public void setTitle(String title) throws InvalidTaskException {
        if (title == null || title.trim().isEmpty()) throw new InvalidTaskException("Title cannot be empty.");
        this.title = title.trim();
    }
    public void setDuration(int duration) throws InvalidTaskException {
        if (duration < 5 || duration > 480) throw new InvalidTaskException("Duration must be 5 to 480 minutes.");
        this.duration = duration;
    }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public void setStatus(Status status) { this.status = status; }

    public String toString() {
        return "#" + id + " [" + getCategory() + "] " + title + " | " + duration + " min | due " + deadline
                + " | " + priority + " | " + status;
    }
}
