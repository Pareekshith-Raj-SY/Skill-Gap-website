package skillgap.model;

public enum Status {
    TODO("To Do"), IN_PROGRESS("In Progress"), DONE("Completed");

    private final String label;
    Status(String label) { this.label = label; }
    public String label() { return label; }

    /** To Do -> In Progress -> Completed -> To Do */
    public Status next() { return values()[(ordinal() + 1) % values().length]; }
}
