package skillgap.model;

/** One step on the learning roadmap. */
public class Task extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String skillName;
    private final int hours;
    private final Priority priority;
    private final String resourceUrl;
    private Status status = Status.TODO;

    public Task(int id, String title, String skillName, int hours, Priority priority, String resourceUrl) {
        super(id);
        this.title = title;
        this.skillName = skillName;
        this.hours = Math.max(1, hours);
        this.priority = priority;
        this.resourceUrl = resourceUrl == null ? "" : resourceUrl.trim();
    }

    public String getTitle() { return title; }
    public String getSkillName() { return skillName; }
    public int getHours() { return hours; }
    public Priority getPriority() { return priority; }
    public String getResourceUrl() { return resourceUrl; }
    public Status getStatus() { return status; }
    public void advance() { status = status.next(); }
}
