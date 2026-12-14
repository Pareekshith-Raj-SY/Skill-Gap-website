package skillgap.model;

public enum Priority {
    CRITICAL("Critical", 3), HIGH("High", 2), MEDIUM("Medium", 1);

    private final String label;
    private final int weight;

    Priority(String label, int weight) { this.label = label; this.weight = weight; }

    public String label() { return label; }
    public int weight() { return weight; }

    public static Priority parse(String s) {
        for (Priority p : values()) {
            if (p.name().equalsIgnoreCase(s) || p.label.equalsIgnoreCase(s)) return p;
        }
        return MEDIUM;
    }
}
