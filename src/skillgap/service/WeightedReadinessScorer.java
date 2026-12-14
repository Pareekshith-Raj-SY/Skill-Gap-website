package skillgap.service;

import skillgap.model.Role;
import skillgap.model.Skill;
import skillgap.model.Student;

/** Each skill counts by its priority weight; surplus above the target earns nothing extra. */
public class WeightedReadinessScorer implements ReadinessScorer {

    @Override
    public int score(Role role, Student student) {
        double earned = 0, possible = 0;
        for (Skill sk : role.getSkills()) {
            int w = sk.getImportance().weight();
            int have = Math.min(student.rating(sk.getName()), sk.getTargetLevel());
            earned += w * ((double) have / sk.getTargetLevel());
            possible += w;
        }
        return possible == 0 ? 0 : (int) Math.round(100 * earned / possible);
    }

    @Override
    public String label(int score) {
        if (score < 25) return "Getting Started";
        if (score < 50) return "Building Foundations";
        if (score < 75) return "Making Progress";
        if (score < 90) return "Almost Ready";
        return "Role Ready";
    }
}
