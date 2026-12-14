package skillgap.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A target job role with its benchmark skills. */
public class Role extends BaseEntity {
    private final String title;
    private final String category;
    private final String level;
    private final String salaryRange;
    private final String summary;
    private final List<Skill> skills = new ArrayList<>();

    public Role(int id, String title, String category, String level,
                String salaryRange, String summary, List<Skill> skills) {
        super(id);
        this.title = title;
        this.category = category;
        this.level = level;
        this.salaryRange = salaryRange;
        this.summary = summary;
        this.skills.addAll(skills);
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getLevel() { return level; }
    public String getSalaryRange() { return salaryRange; }
    public String getSummary() { return summary; }
    public List<Skill> getSkills() { return Collections.unmodifiableList(skills); }
}
