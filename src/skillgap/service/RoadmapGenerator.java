package skillgap.service;

import skillgap.model.Priority;
import skillgap.model.Student;

import java.util.Comparator;
import java.util.List;

/** Turns the biggest skill gaps into ordered study tasks. */
public class RoadmapGenerator {

    /** @return how many new tasks were added (existing titles are skipped). */
    public int generate(GapAnalysis analysis, Student student) {
        List<GapAnalysis.Row> gaps = analysis.rows().stream()
                .filter(r -> r.gap() > 0)
                .sorted(Comparator.comparingInt((GapAnalysis.Row r) -> r.gap() * r.skill().getImportance().weight()).reversed())
                .toList();

        int added = 0;
        for (GapAnalysis.Row r : gaps) {
            String title = "Raise " + r.skill().getName() + " from level " + r.current()
                    + " to " + r.skill().getTargetLevel();
            if (student.hasTaskTitled(title)) continue;
            student.addTask(title, r.skill().getName(), r.gap() * GapAnalysis.HOURS_PER_LEVEL, priorityFor(r), "");
            added++;
        }
        return added;
    }

    private Priority priorityFor(GapAnalysis.Row r) {
        int score = r.gap() * r.skill().getImportance().weight();
        if (score >= 6) return Priority.CRITICAL;
        if (score >= 3) return Priority.HIGH;
        return Priority.MEDIUM;
    }
}
