package skillgap.service;

import skillgap.model.Role;
import skillgap.model.Student;

/** Strategy interface: different scoring rules can be swapped in without touching callers. */
public interface ReadinessScorer {
    int score(Role role, Student student);
    String label(int score);
}
