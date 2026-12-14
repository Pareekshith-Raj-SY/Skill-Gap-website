package skillgap.web;

import skillgap.model.Skill;
import skillgap.service.GapAnalysis;

import java.util.List;
import java.util.Locale;

/** Draws the competency radar as inline SVG, no JavaScript needed. */
public class RadarChart {
    private static final int SIZE = 420, CX = SIZE / 2, CY = SIZE / 2, RADIUS = 140;

    public String render(GapAnalysis analysis) {
        List<GapAnalysis.Row> rows = analysis.rows();
        int n = rows.size();
        StringBuilder sb = new StringBuilder();
        sb.append("<svg viewBox=\"0 0 ").append(SIZE).append(' ').append(SIZE)
          .append("\" role=\"img\" aria-label=\"Radar chart comparing your levels with the role target\">");

        for (int ring = 1; ring <= Skill.MAX_LEVEL; ring++) {
            final int level = ring;
            sb.append("<polygon class=\"ring\" points=\"").append(points(n, i -> level)).append("\"/>");
        }
        for (int i = 0; i < n; i++) {
            double[] p = point(i, n, Skill.MAX_LEVEL);
            sb.append(String.format(Locale.ROOT, "<line class=\"spoke\" x1=\"%d\" y1=\"%d\" x2=\"%.1f\" y2=\"%.1f\"/>", CX, CY, p[0], p[1]));
        }
        sb.append("<polygon class=\"target\" points=\"").append(points(n, i -> rows.get(i).skill().getTargetLevel())).append("\"/>");
        sb.append("<polygon class=\"mine\" points=\"").append(points(n, i -> rows.get(i).current())).append("\"/>");

        for (int i = 0; i < n; i++) {
            double[] p = point(i, n, Skill.MAX_LEVEL + 1.15);
            String anchor = p[0] < CX - 8 ? "end" : (p[0] > CX + 8 ? "start" : "middle");
            sb.append(String.format(Locale.ROOT, "<text class=\"axis\" x=\"%.1f\" y=\"%.1f\" text-anchor=\"%s\">%s</text>",
                    p[0], p[1] + 4, anchor, Html.esc(rows.get(i).skill().getName())));
        }
        return sb.append("</svg>").toString();
    }

    private interface Level { int at(int i); }

    private String points(int n, Level level) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            double[] p = point(i, n, level.at(i));
            sb.append(String.format(Locale.ROOT, "%.1f,%.1f ", p[0], p[1]));
        }
        return sb.toString().trim();
    }

    private double[] point(int i, int n, double level) {
        double angle = -Math.PI / 2 + 2 * Math.PI * i / n;
        double r = RADIUS * level / Skill.MAX_LEVEL;
        return new double[] { CX + r * Math.cos(angle), CY + r * Math.sin(angle) };
    }
}
