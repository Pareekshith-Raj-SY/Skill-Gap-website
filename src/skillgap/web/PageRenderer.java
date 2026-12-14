package skillgap.web;

import skillgap.model.Priority;
import skillgap.model.Role;
import skillgap.model.Skill;
import skillgap.model.Status;
import skillgap.model.Student;
import skillgap.model.Task;
import skillgap.service.GapAnalysis;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static skillgap.web.Html.esc;

/** Builds the whole page as HTML on the server. */
public class PageRenderer {
    private final RadarChart radar = new RadarChart();

    public String render(List<Role> roles, GapAnalysis a, Student student, String filter, String flash) {
        Role role = a.role();
        StringBuilder h = new StringBuilder(16_000);
        h.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">")
         .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
         .append("<title>Skill GAP - Student Skill Analysis &amp; Learning Roadmap</title>")
         .append("<link rel=\"stylesheet\" href=\"/static/style.css\"></head><body>");

        header(h);
        h.append("<main>");
        if (!flash.isEmpty()) h.append("<p class=\"flash\" role=\"status\">").append(esc(flash)).append("</p>");
        hero(h);
        roleSection(h, roles, role);
        stats(h, a);
        h.append("<div class=\"split\">");
        matrix(h, a);
        h.append("<div>");
        h.append("<section class=\"panel\"><h2>Competency radar</h2>")
         .append("<p class=\"muted\">Your current skill footprint against the target benchmark.</p>")
         .append(radar.render(a))
         .append("<p class=\"legend\"><span class=\"key target\"></span>Target role <span class=\"key mine\"></span>Your level</p></section>");
        mastery(h, a, student);
        h.append("</div></div>");
        roadmap(h, student, a, filter);
        h.append("</main>");
        h.append("<footer>Skill GAP &middot; Built with plain Java (JDK HttpServer), no frameworks, no JavaScript.</footer>");
        h.append("</body></html>");
        return h.toString();
    }

    private void header(StringBuilder h) {
        h.append("<header class=\"top\"><a class=\"brand\" href=\"/skill-gap\"><b>Skill GAP</b> Student Skill Analysis</a>")
         .append("<details class=\"custom\"><summary>+ Custom role</summary>")
         .append("<form method=\"post\" action=\"/skill-gap/role\" class=\"stack\">")
         .append("<label>Role title<input name=\"title\" required maxlength=\"60\"></label>")
         .append("<label>Category<select name=\"category\"><option>Engineering</option><option>Data &amp; AI</option>")
         .append("<option>Cloud &amp; DevOps</option><option>Security</option><option>Product &amp; Design</option></select></label>")
         .append("<label>Role summary<input name=\"summary\" maxlength=\"160\"></label>")
         .append("<label>Required skills, one per line: name | target 1-5 | critical, high or medium")
         .append("<textarea name=\"skills\" rows=\"5\" placeholder=\"SQL | 4 | critical&#10;Python | 3 | high&#10;Communication | 3 | medium\"></textarea></label>")
         .append("<button>Save target role</button></form></details></header>");
    }

    private void hero(StringBuilder h) {
        h.append("<section class=\"hero\"><h1>Benchmark your skills and close the gap faster.</h1>")
         .append("<p>Pick a target role, rate your current proficiency from 0 to 5, and get a study roadmap built from your biggest gaps.</p>")
         .append("<div class=\"actions\">")
         .append(postButton("/skill-gap/sample", "Try sample student", "ghost"))
         .append(postButton("/skill-gap/reset", "Reset ratings", "ghost"))
         .append(postButton("/skill-gap/save", "Save progress", ""))
         .append("</div></section>");
    }

    private void roleSection(StringBuilder h, List<Role> roles, Role selected) {
        h.append("<section><h2>Select a target role</h2><nav class=\"roles\" aria-label=\"Target roles\">");
        for (Role r : roles) {
            h.append("<a class=\"role").append(r.getId() == selected.getId() ? " on" : "")
             .append("\" href=\"/skill-gap?role=").append(r.getId()).append("\"><strong>").append(esc(r.getTitle()))
             .append("</strong><span>").append(esc(r.getCategory())).append(" &middot; ").append(esc(r.getLevel()))
             .append("</span><span>").append(esc(r.getSalaryRange())).append("</span></a>");
        }
        h.append("</nav><p class=\"muted\">").append(esc(selected.getSummary())).append("</p></section>");
    }

    private void stats(StringBuilder h, GapAnalysis a) {
        h.append("<section class=\"stats\">")
         .append(stat("Readiness score", a.readiness() + "%", a.readinessLabel() + ", weighted by skill priority"))
         .append(stat("Skill gaps found", a.gapCount() + " / " + a.rows().size(), a.criticalCount() + " critical priorities below target"))
         .append(stat("Estimated study time", a.estimatedHours() + "h", "Focused hours to reach the benchmark"))
         .append(stat("Roadmap progress", a.tasksDone() + " / " + a.tasksTotal(), "Tasks completed"))
         .append("</section>");
    }

    private String stat(String label, String value, String note) {
        return "<div class=\"stat\"><span>" + esc(label) + "</span><b>" + esc(value) + "</b><small>" + esc(note) + "</small></div>";
    }

    private void matrix(StringBuilder h, GapAnalysis a) {
        h.append("<section class=\"panel\"><h2>Skill proficiency matrix</h2>")
         .append("<p class=\"muted\">Rate your current mastery (0 = none, 5 = expert) against the role target.</p>")
         .append("<form method=\"post\" action=\"/skill-gap/ratings\"><table><thead><tr><th>Skill</th><th>Target</th><th>You</th><th>Status</th></tr></thead><tbody>");
        int i = 0;
        for (GapAnalysis.Row r : a.rows()) {
            Skill sk = r.skill();
            h.append("<tr class=\"").append(r.level().css()).append("\"><td><b>").append(esc(sk.getName()))
             .append("</b><small>").append(esc(sk.getImportance().label())).append(" priority</small></td><td>")
             .append(sk.getTargetLevel()).append("</td><td><select name=\"r").append(i).append("\" aria-label=\"Your level in ")
             .append(esc(sk.getName())).append("\">");
            for (int lv = 0; lv <= Skill.MAX_LEVEL; lv++) {
                h.append("<option").append(lv == r.current() ? " selected" : "").append(">").append(lv).append("</option>");
            }
            h.append("</select></td><td><span class=\"tag ").append(r.level().css()).append("\">")
             .append(r.level().label()).append("</span></td></tr>");
            i++;
        }
        h.append("</tbody></table><button>Update ratings</button></form></section>");
    }

    private void mastery(StringBuilder h, GapAnalysis a, Student s) {
        h.append("<section class=\"panel\"><h2>Category mastery</h2>");
        for (Map.Entry<String, Integer> e : a.groupMastery().entrySet()) {
            h.append("<div class=\"bar\"><span>").append(esc(e.getKey())).append("</span><div><i style=\"width:")
             .append(e.getValue()).append("%\"></i></div><em>").append(e.getValue()).append("%</em></div>");
        }
        h.append("<form method=\"post\" action=\"/skill-gap/notes\" class=\"stack\"><label>Personal study notes")
         .append("<textarea name=\"notes\" rows=\"4\" maxlength=\"2000\">").append(esc(s.getNotes())).append("</textarea></label>")
         .append("<button class=\"ghost\">Save notes</button></form></section>");
    }

    private void roadmap(StringBuilder h, Student student, GapAnalysis a, String filter) {
        h.append("<section class=\"panel wide\"><h2>Personalized learning roadmap</h2>")
         .append("<p class=\"muted\">A prioritized study plan derived from your largest skill gaps.</p><div class=\"toolbar\"><nav class=\"filters\">");
        filterLink(h, "all", "All", filter);
        for (Status st : Status.values()) filterLink(h, st.name().toLowerCase(), st.label(), filter);
        h.append("</nav>").append(postButton("/skill-gap/generate", "Generate from gaps", "")).append("</div>");

        int shown = 0;
        h.append("<ul class=\"tasks\">");
        for (Task t : student.getTasks()) {
            if (!filter.equals("all") && !t.getStatus().name().equalsIgnoreCase(filter)) continue;
            shown++;
            h.append("<li class=\"").append(t.getStatus() == Status.DONE ? "done" : "").append("\"><div><b>").append(esc(t.getTitle()))
             .append("</b><small>").append(esc(t.getSkillName())).append(" &middot; ").append(t.getHours()).append("h &middot; ")
             .append(t.getPriority().label());
            if (Html.isSafeUrl(t.getResourceUrl())) {
                h.append(" &middot; <a href=\"").append(esc(t.getResourceUrl())).append("\" target=\"_blank\" rel=\"noopener\">Resource</a>");
            }
            h.append("</small></div><form method=\"post\" action=\"/skill-gap/task\"><input type=\"hidden\" name=\"id\" value=\"")
             .append(t.getId()).append("\"><button name=\"op\" value=\"advance\" class=\"tag ").append(t.getStatus().name().toLowerCase())
             .append("\" title=\"Move to the next status\">").append(t.getStatus().label())
             .append("</button><button name=\"op\" value=\"delete\" class=\"x\" aria-label=\"Delete task\">Delete</button></form></li>");
        }
        h.append("</ul>");
        if (shown == 0) h.append("<p class=\"empty\">No tasks here yet. Choose Generate from gaps, or add your own below.</p>");

        h.append("<details class=\"add\"><summary>+ Add task</summary><form method=\"post\" action=\"/skill-gap/task/add\" class=\"grid\">")
         .append("<label>Skill<select name=\"skill\">");
        for (GapAnalysis.Row r : a.rows()) h.append("<option>").append(esc(r.skill().getName())).append("</option>");
        h.append("</select></label><label>Task title<input name=\"title\" required maxlength=\"100\"></label>")
         .append("<label>Estimated hours<input name=\"hours\" type=\"number\" min=\"1\" max=\"200\" value=\"4\"></label>")
         .append("<label>Priority<select name=\"priority\">");
        for (Priority p : Priority.values()) h.append("<option").append(p == Priority.HIGH ? " selected" : "").append(">").append(p.label()).append("</option>");
        h.append("</select></label><label class=\"full\">Resource URL (optional)<input name=\"url\" type=\"url\"></label>")
         .append("<button>Add to roadmap</button></form></details></section>");
    }

    private void filterLink(StringBuilder h, String key, String label, String current) {
        h.append("<a href=\"/skill-gap?filter=").append(key).append("\"").append(key.equals(current) ? " class=\"on\"" : "").append(">").append(label).append("</a>");
    }

    private String postButton(String action, String label, String css) {
        return "<form method=\"post\" action=\"" + action + "\"><button class=\"" + css + "\">" + esc(label) + "</button></form>";
    }

    public static String loadResource(String name) throws IOException {
        try (InputStream in = PageRenderer.class.getResourceAsStream(name)) {
            if (in == null) throw new IOException("Missing resource " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
