package skillgap;

import com.sun.net.httpserver.HttpServer;
import skillgap.model.Priority;
import skillgap.model.Status;
import skillgap.model.Student;
import skillgap.service.GapAnalysis;
import skillgap.service.InMemoryRoleRepository;
import skillgap.service.RoadmapGenerator;
import skillgap.service.StudentStore;
import skillgap.service.WeightedReadinessScorer;
import skillgap.web.SkillGapController;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

/** Pure Java smoke & OOP verification test (no external test framework needed). */
public class SkillGapTest {
    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("skillgap-test-");
        Path storeFile = tempDir.resolve("student.ser");

        InMemoryRoleRepository repo = new InMemoryRoleRepository();
        WeightedReadinessScorer scorer = new WeightedReadinessScorer();
        RoadmapGenerator generator = new RoadmapGenerator();
        StudentStore store = new StudentStore(storeFile);

        assertTrue(repo.findAll().size() == 7, "Expected 7 seeded roles");

        SkillGapController controller = new SkillGapController(repo, scorer, generator, store);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", controller);
        server.start();
        int port = server.getAddress().getPort();

        try {
            HttpClient client = HttpClient.newBuilder()
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();
            String base = "http://127.0.0.1:" + port;

            HttpResponse<String> health = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/health")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertTrue(health.statusCode() == 200 && "ok".equals(health.body()), "Health check failed");

            HttpResponse<String> page = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/skill-gap")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertTrue(page.statusCode() == 200, "GET /skill-gap status=" + page.statusCode());
            assertTrue(page.body().contains("Skill GAP") && page.body().contains("<svg "), "Missing page or SVG radar");

            HttpResponse<String> css = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/static/style.css")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertTrue(css.statusCode() == 200 && css.body().contains("--paper"), "CSS failed");

            HttpResponse<String> sample = postForm(client, base + "/skill-gap/sample", "");
            assertTrue(sample.statusCode() == 303, "POST /skill-gap/sample status=" + sample.statusCode());

            HttpResponse<String> gen = postForm(client, base + "/skill-gap/generate", "");
            assertTrue(gen.statusCode() == 303, "POST /skill-gap/generate status=" + gen.statusCode());

            HttpResponse<String> addTask = postForm(client, base + "/skill-gap/task/add",
                    "skill=Java&title=Practice+OOP&hours=5&priority=High&url=https%3A%2F%2Fexample.com");
            assertTrue(addTask.statusCode() == 303, "POST /skill-gap/task/add status=" + addTask.statusCode());

            HttpResponse<String> save = postForm(client, base + "/skill-gap/save", "");
            assertTrue(save.statusCode() == 303 && Files.exists(storeFile), "Serialization save failed");

            Student reloaded = store.load();
            assertTrue(!reloaded.getTasks().isEmpty(), "Reloaded student should have tasks");
            assertTrue(reloaded.getTasks().get(0).getStatus() == Status.TODO, "Initial task status should be TODO");
            reloaded.getTasks().get(0).advance();
            assertTrue(reloaded.getTasks().get(0).getStatus() == Status.IN_PROGRESS, "Task status should advance");

            GapAnalysis analysis = new GapAnalysis(repo.findAll().get(0), reloaded, scorer);
            assertTrue(analysis.readiness() >= 0 && analysis.readiness() <= 100, "Readiness out of bounds");
            assertTrue(Priority.CRITICAL.weight() > Priority.MEDIUM.weight(), "Priority weights invalid");

            System.out.println("ALL_TESTS_PASSED port=" + port + " tasks=" + reloaded.getTasks().size()
                    + " readiness=" + analysis.readiness() + "%");
        } finally {
            server.stop(0);
        }
    }

    private static HttpResponse<String> postForm(HttpClient client, String url, String body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }
}
