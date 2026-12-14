package skillgap.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The learner: ratings, roadmap tasks and notes. Fields are private (encapsulation). */
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Integer> ratings = new HashMap<>();
    private final List<Task> tasks = new ArrayList<>();
    private int selectedRoleId = 1;
    private int nextTaskId = 1;
    private String notes = "";

    public int rating(String skillName) { return ratings.getOrDefault(skillName, 0); }

    public void rate(String skillName, int level) {
        ratings.put(skillName, Math.max(0, Math.min(Skill.MAX_LEVEL, level)));
    }

    public void resetRatings() { ratings.clear(); }

    public Task addTask(String title, String skill, int hours, Priority priority, String url) {
        Task t = new Task(nextTaskId++, title, skill, hours, priority, url);
        tasks.add(t);
        return t;
    }

    public boolean hasTaskTitled(String title) {
        return tasks.stream().anyMatch(t -> t.getTitle().equalsIgnoreCase(title));
    }

    public Optional<Task> findTask(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst();
    }

    public void removeTask(int id) { tasks.removeIf(t -> t.getId() == id); }

    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }
    public int getSelectedRoleId() { return selectedRoleId; }
    public void setSelectedRoleId(int id) { this.selectedRoleId = id; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }
}
