package skillgap.model;

import java.io.Serializable;

/** A skill a role requires: encapsulates its name, group, target level (1-5) and importance. */
public class Skill implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MAX_LEVEL = 5;

    private final String name;
    private final String group;
    private final int targetLevel;
    private final Priority importance;

    public Skill(String name, String group, int targetLevel, Priority importance) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Skill name is required");
        this.name = name.trim();
        this.group = group == null || group.isBlank() ? "General" : group.trim();
        this.targetLevel = Math.max(1, Math.min(MAX_LEVEL, targetLevel));
        this.importance = importance;
    }

    public String getName() { return name; }
    public String getGroup() { return group; }
    public int getTargetLevel() { return targetLevel; }
    public Priority getImportance() { return importance; }
}
