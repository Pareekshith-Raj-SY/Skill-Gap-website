package skillgap.service;

import skillgap.model.GapLevel;
import skillgap.model.Role;
import skillgap.model.Skill;
import skillgap.model.Status;
import skillgap.model.Student;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Immutable result of comparing one student against one role. */
public class GapAnalysis {
    public static final int HOURS_PER_LEVEL = 6;

    /** One row of the proficiency matrix. */
    public static class Row {
        private final Skill skill;
        private final int current;

        Row(Skill skill, int current) { this.skill = skill; this.current = current; }

        public Skill skill() { return skill; }
        public int current() { return current; }
        public int gap() { return Math.max(0, skill.getTargetLevel() - current); }
        public GapLevel level() { return GapLevel.of(gap()); }
    }

    private final Role role;
    private final List<Row> rows = new ArrayList<>();
    private final int readiness;
    private final String readinessLabel;
    private final int gapCount;
    private final int criticalCount;
    private final int estimatedHours;
    private final int tasksDone;
    private final int tasksTotal;
    private final Map<String, Integer> groupMastery = new LinkedHashMap<>();

    public GapAnalysis(Role role, Student student, ReadinessScorer scorer) {
        this.role = role;
        Map<String, int[]> groups = new LinkedHashMap<>();
        int gaps = 0, critical = 0, hours = 0;

        for (Skill sk : role.getSkills()) {
            Row row = new Row(sk, student.rating(sk.getName()));
            rows.add(row);
            if (row.gap() > 0) {
                gaps++;
                hours += row.gap() * HOURS_PER_LEVEL;
            }
            if (row.level() == GapLevel.CRITICAL) critical++;
            int[] g = groups.computeIfAbsent(sk.getGroup(), k -> new int[2]);
            g[0] += Math.min(row.current(), sk.getTargetLevel());
            g[1] += sk.getTargetLevel();
        }
        groups.forEach((name, g) -> groupMastery.put(name, (int) Math.round(100.0 * g[0] / g[1])));

        this.readiness = scorer.score(role, student);
        this.readinessLabel = scorer.label(readiness);
        this.gapCount = gaps;
        this.criticalCount = critical;
        this.estimatedHours = hours;
        this.tasksTotal = student.getTasks().size();
        this.tasksDone = (int) student.getTasks().stream().filter(t -> t.getStatus() == Status.DONE).count();
    }

    public Role role() { return role; }
    public List<Row> rows() { return rows; }
    public int readiness() { return readiness; }
    public String readinessLabel() { return readinessLabel; }
    public int gapCount() { return gapCount; }
    public int criticalCount() { return criticalCount; }
    public int estimatedHours() { return estimatedHours; }
    public int tasksDone() { return tasksDone; }
    public int tasksTotal() { return tasksTotal; }
    public Map<String, Integer> groupMastery() { return groupMastery; }
}
