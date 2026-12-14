import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

// Concepts: ArrayList, HashMap, file handling + serialization, synchronization
public class TaskManager {
    private ArrayList<Task> tasks = new ArrayList<Task>();
    private HashMap<Integer, Task> byId = new HashMap<Integer, Task>();  // quick lookup by id
    private int nextId = 1;

    public synchronized int nextId() { return nextId++; }

    public synchronized void add(Task t) {
        tasks.add(t);
        byId.put(t.getId(), t);
    }
    public synchronized Task find(int id) { return byId.get(id); }
    public synchronized boolean delete(int id) {
        Task t = byId.remove(id);
        return t != null && tasks.remove(t);
    }
    public synchronized ArrayList<Task> getAll() { return new ArrayList<Task>(tasks); }

    // Persistence without JDBC: write the list of tasks to a binary file
    public synchronized void save(String fileName) throws IOException {
        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName));
        try { out.writeObject(tasks); } finally { out.close(); }
    }

    @SuppressWarnings("unchecked")
    public synchronized boolean load(String fileName) {
        File f = new File(fileName);
        if (!f.exists()) return false;
        try {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(f));
            try { tasks = (ArrayList<Task>) in.readObject(); } finally { in.close(); }
        } catch (IOException e) {
            System.out.println("Could not read save file: " + e.getMessage());
            return false;
        } catch (ClassNotFoundException e) {
            System.out.println("Save file is from a different version.");
            return false;
        }
        byId.clear();
        for (Task t : tasks) {
            byId.put(t.getId(), t);
            if (t.getId() >= nextId) nextId = t.getId() + 1;
        }
        return true;
    }
}
