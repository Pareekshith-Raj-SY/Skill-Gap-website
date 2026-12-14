package skillgap.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import skillgap.model.Priority;
import skillgap.model.Role;
import skillgap.model.Skill;
import skillgap.model.Student;
import skillgap.model.Task;
import skillgap.service.GapAnalysis;
import skillgap.service.ReadinessScorer;
import skillgap.service.RoadmapGenerator;
import skillgap.service.RoleRepository;
import skillgap.service.StudentStore;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Routes requests to actions. Collaborators are injected through the constructor. */
public class SkillGapController implements HttpHandler {
    private final RoleRepository roles;
    private final ReadinessScorer scorer;
    private final RoadmapGenerator generator;
    private final StudentStore store;
    private final PageRenderer renderer = new PageRenderer();
    private final Student student;

    public SkillGapController(RoleRepository roles, ReadinessScorer scorer,
                              RoadmapGenerator generator, StudentStore store) {
        this.roles = roles;
        this.scorer = scorer;
        this.generator = generator;
        this.store = store;
        this.student = store.load();
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            Request req = new Request(ex);
            synchronized (student) { route(ex, req); }
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, "text/plain; charset=utf-8", "Something went wrong: " + e.getMessage());
        } finally {
            ex.close();
        }
    }

    private void route(HttpExchange ex, Request req) throws IOException {
        String path = req.path();
        if (path.equals("/health") || path.equals("/healthz")) {
            send(ex, 200, "text/plain; charset=utf-8", "ok");
            return;
        }
        if (path.equals("/static/style.css")) {
            send(ex, 200, "text/css; charset=utf-8", PageRenderer.loadResource("style.css"));
            return;
        }
        if (path.equals("/") || path.equals("/skill-gap")) {
            if (req.isPost()) { send(ex, 405, "text/plain", "Method not allowed"); return; }
            showPage(ex, req);
            return;
        }
        if (!req.isPost() || !path.startsWith("/skill-gap/")) {
            send(ex, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }
        String message = switch (path) {
            case "/skill-gap/ratings" -> saveRatings(req);
            case "/skill-gap/sample" -> loadSample();
            case "/skill-gap/reset" -> { student.resetRatings(); yield "Ratings reset."; }
            case "/skill-gap/save" -> saveToDisk();
            case "/skill-gap/notes" -> { student.setNotes(req.param("notes")); yield "Notes saved."; }
            case "/skill-gap/generate" -> generateRoadmap();
            case "/skill-gap/role" -> createRole(req);
            case "/skill-gap/task" -> updateTask(req);
            case "/skill-gap/task/add" -> addTask(req);
            default -> null;
        };
        if (message == null) { send(ex, 404, "text/plain; charset=utf-8", "Not found"); return; }
        redirect(ex, message);
    }

    private void showPage(HttpExchange ex, Request req) throws IOException {
        int roleParam = req.intParam("role", -1);
        if (roleParam > 0 && roles.findById(roleParam).isPresent()) student.setSelectedRoleId(roleParam);
        String filter = req.param("filter").isEmpty() ? "all" : req.param("filter").toLowerCase();
        GapAnalysis analysis = analysis();
        String html = renderer.render(roles.findAll(), analysis, student, filter, req.param("msg"));
        send(ex, 200, "text/html; charset=utf-8", html);
    }

    private Role currentRole() {
        return roles.findById(student.getSelectedRoleId()).orElse(roles.findAll().get(0));
    }

    private GapAnalysis analysis() { return new GapAnalysis(currentRole(), student, scorer); }

    // ---- actions: each returns a short message shown to the user ----

    private String saveRatings(Request req) {
        List<Skill> skills = currentRole().getSkills();
        for (int i = 0; i < skills.size(); i++) {
            student.rate(skills.get(i).getName(), req.intParam("r" + i, 0));
        }
        return "Ratings updated.";
    }

    private String loadSample() {
        Role role = currentRole();
        Random rnd = new Random(42L + role.getId());
        for (Skill sk : role.getSkills()) {
            student.rate(sk.getName(), sk.getTargetLevel() - rnd.nextInt(4));
        }
        return "Sample student loaded for " + role.getTitle() + ".";
    }

    private String saveToDisk() throws IOException {
        store.save(student);
        return "Progress saved.";
    }

    private String generateRoadmap() {
        int added = generator.generate(analysis(), student);
        return added == 0 ? "Roadmap already covers every gap." : "Added " + added + " tasks to your roadmap.";
    }

    private String createRole(Request req) {
        String title = req.param("title").trim();
        List<Skill> skills = new ArrayList<>();
        for (String line : req.param("skills").split("\\R")) {
            String[] p = line.split("\\|");
            if (p[0].isBlank()) continue;
            int target = p.length > 1 ? parseInt(p[1].trim(), 3) : 3;
            Priority pr = p.length > 2 ? Priority.parse(p[2].trim()) : Priority.MEDIUM;
            skills.add(new Skill(p[0], "Custom", target, pr));
        }
        if (title.isEmpty() || skills.size() < 3) return "Add a title and at least 3 skills to save a role.";
        Role r = roles.create(title, req.param("category"), req.param("summary"), skills);
        student.setSelectedRoleId(r.getId());
        return "Saved role: " + r.getTitle() + ".";
    }

    private String updateTask(Request req) {
        int id = req.intParam("id", -1);
        if (req.param("op").equals("delete")) student.removeTask(id);
        else student.findTask(id).ifPresent(Task::advance);
        return "Roadmap updated.";
    }

    private String addTask(Request req) {
        String title = req.param("title").trim();
        if (title.isEmpty()) return "Task title is required.";
        student.addTask(title, req.param("skill"), req.intParam("hours", 4),
                Priority.parse(req.param("priority")), req.param("url"));
        return "Task added.";
    }

    private int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return fallback; }
    }

    // ---- response helpers ----

    private void redirect(HttpExchange ex, String message) throws IOException {
        ex.getResponseHeaders().set("Location", "/skill-gap?msg=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
        ex.sendResponseHeaders(303, -1);
    }

    private void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }
}
