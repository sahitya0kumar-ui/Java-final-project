// Concepts: synchronization, composition (uses TaskManager and Scheduler)
public class Rescheduler {
    private TaskManager manager;
    private Scheduler scheduler;

    public Rescheduler(TaskManager manager, Scheduler scheduler) {
        this.manager = manager;
        this.scheduler = scheduler;
    }

    // synchronized: the auto-save thread and the menu must not change data at the same moment
    public synchronized boolean delay(int taskId, int dayStart, int dayEnd) {
        Task t = manager.find(taskId);
        if (t == null || t.getStatus() == Status.COMPLETED) return false;
        t.setStatus(Status.DELAYED);
        scheduler.generate(manager.getAll(), dayStart, dayEnd);
        return true;
    }
}
