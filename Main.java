import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

// Entry point: console menu that ties all classes together
public class Main {
    static final String FILE = "tasks.dat";
    static TaskManager manager = new TaskManager();
    static Scheduler scheduler = new Scheduler();
    static Rescheduler rescheduler = new Rescheduler(manager, scheduler);
    static int dayStart = 9 * 60, dayEnd = 17 * 60;
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        if (!manager.load(FILE)) addSampleTasks();
        AutoSaver saver = new AutoSaver(manager, FILE);
        saver.start();
        regenerate();

        boolean running = true;
        while (running) {
            System.out.println("\n1 Add  2 List  3 Schedule  4 Complete  5 Delay  6 Delete  7 Report  8 Set hours  0 Exit");
            System.out.print("Choice: ");
            String choice = in.nextLine().trim();
            try {
                if (choice.equals("1")) addTask();
                else if (choice.equals("2")) listTasks();
                else if (choice.equals("3")) { regenerate(); showSchedule(); }
                else if (choice.equals("4")) complete();
                else if (choice.equals("5")) delay();
                else if (choice.equals("6")) delete();
                else if (choice.equals("7")) new ReportManager().print(manager.getAll());
                else if (choice.equals("8")) setHours();
                else if (choice.equals("0")) running = false;
                else System.out.println("Please choose a number from the menu.");
            } catch (InvalidTaskException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error: please type a number.");
            } catch (DateTimeParseException e) {
                System.out.println("Error: use the format yyyy-MM-ddTHH:mm, for example 2026-12-01T18:00");
            }
        }
        saver.stopSaving();
        try { manager.save(FILE); System.out.println("Saved. Goodbye."); }
        catch (IOException e) { System.out.println("Could not save: " + e.getMessage()); }
    }

    static void regenerate() { scheduler.generate(manager.getAll(), dayStart, dayEnd); }

    static void addTask() throws InvalidTaskException {
        System.out.print("Type (1 Study, 2 Personal): "); String type = in.nextLine().trim();
        System.out.print("Title: "); String title = in.nextLine();
        System.out.print("Description (optional): "); String desc = in.nextLine();
        System.out.print("Duration in minutes: "); int duration = Integer.parseInt(in.nextLine().trim());
        System.out.print("Deadline (yyyy-MM-ddTHH:mm): "); LocalDateTime deadline = LocalDateTime.parse(in.nextLine().trim());
        System.out.print("Priority (HIGH/MEDIUM/LOW): ");
        Priority p;
        try { p = Priority.valueOf(in.nextLine().trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new InvalidTaskException("Priority must be HIGH, MEDIUM or LOW."); }
        Task t = type.equals("1") ? new StudyTask(manager.nextId(), title, desc, duration, deadline, p)
                                  : new PersonalTask(manager.nextId(), title, desc, duration, deadline, p);
        manager.add(t);
        regenerate();
        System.out.println("Added: " + t);
    }

    static void listTasks() {
        ArrayList<Task> all = manager.getAll();
        if (all.isEmpty()) System.out.println("No tasks yet.");
        for (Task t : all) System.out.println(t);   // polymorphism: toString uses getCategory()
    }

    static void showSchedule() {
        System.out.println("Available hours: " + ScheduleSlot.formatTime(dayStart) + " - " + ScheduleSlot.formatTime(dayEnd));
        for (ScheduleSlot s : scheduler.getSlots()) {
            Task t = manager.find(s.getTaskId());
            System.out.println(s + "  " + t.getTitle() + " (" + t.getPriority() + (t.getStatus() == Status.COMPLETED ? ", done" : "") + ")");
        }
        ArrayList<ScheduleSlot[]> conflicts = new ConflictDetector().findConflicts(scheduler.getSlots());
        System.out.println(conflicts.isEmpty() ? "No overlapping slots." : conflicts.size() + " conflict(s) found!");
        if (!scheduler.getUnscheduled().isEmpty()) System.out.println("Could not be scheduled:");
        for (Task t : scheduler.getUnscheduled()) System.out.println("  " + t.getTitle() + " - " + scheduler.getReason(t.getId()));
    }

    static void complete() {
        Task t = manager.find(askId());
        if (t == null) { System.out.println("No task with that id."); return; }
        t.setStatus(Status.COMPLETED);
        regenerate();
        System.out.println("Marked completed.");
    }
    static void delay() {
        boolean ok = rescheduler.delay(askId(), dayStart, dayEnd);
        System.out.println(ok ? "Task delayed. Schedule updated." : "Task not found or already completed.");
        if (ok) showSchedule();
    }
    static void delete() {
        System.out.println(manager.delete(askId()) ? "Deleted." : "No task with that id.");
        regenerate();
    }
    static int askId() { System.out.print("Task id: "); return Integer.parseInt(in.nextLine().trim()); }

    static void setHours() {
        System.out.print("Start hour (0-23): "); int s = Integer.parseInt(in.nextLine().trim());
        System.out.print("End hour (1-24): "); int e = Integer.parseInt(in.nextLine().trim());
        if (s < 0 || e > 24 || e <= s) { System.out.println("End hour must be after start hour."); return; }
        dayStart = s * 60; dayEnd = e * 60;
        regenerate();
    }

    static void addSampleTasks() {
        LocalDate today = LocalDate.now();
        try {
            manager.add(new StudyTask(manager.nextId(), "Finish DSA assignment", "", 90, today.atTime(15, 0), Priority.HIGH));
            manager.add(new StudyTask(manager.nextId(), "Revise Java OOP notes", "", 60, today.atTime(18, 0), Priority.HIGH));
            manager.add(new StudyTask(manager.nextId(), "Physics tutorial", "", 75, today.atTime(16, 30), Priority.MEDIUM));
            manager.add(new PersonalTask(manager.nextId(), "Email project mentor", "", 15, today.atTime(17, 0), Priority.LOW));
            manager.add(new PersonalTask(manager.nextId(), "Gym session", "", 60, today.atTime(20, 0), Priority.LOW));
        } catch (InvalidTaskException e) {
            System.out.println("Sample data error: " + e.getMessage());
        }
    }
}
