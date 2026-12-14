package skillgap.model;

public enum GapLevel {
    MET("Met", "met"), SMALL("Small gap", "small"), CRITICAL("Critical gap", "critical");

    private final String label, css;
    GapLevel(String label, String css) { this.label = label; this.css = css; }
    public String label() { return label; }
    public String css() { return css; }

    public static GapLevel of(int gap) {
        if (gap <= 0) return MET;
        return gap == 1 ? SMALL : CRITICAL;
    }
}
