package skillgap;

import com.sun.net.httpserver.HttpServer;
import skillgap.service.InMemoryRoleRepository;
import skillgap.service.RoadmapGenerator;
import skillgap.service.StudentStore;
import skillgap.service.WeightedReadinessScorer;
import skillgap.web.SkillGapController;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = resolvePort(args);
        Path storePath = resolveStorePath();

        SkillGapController controller = new SkillGapController(
                new InMemoryRoleRepository(),
                new WeightedReadinessScorer(),
                new RoadmapGenerator(),
                new StudentStore(storePath));

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", controller);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("Skill GAP running at http://localhost:" + port + "/skill-gap");
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0 && !args[0].isBlank()) {
            return Integer.parseInt(args[0].trim());
        }
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            return Integer.parseInt(envPort.trim());
        }
        return 8080;
    }

    private static Path resolveStorePath() {
        String dataDir = System.getenv("DATA_DIR");
        if (dataDir != null && !dataDir.isBlank()) {
            return Path.of(dataDir.trim(), "student.ser");
        }
        Path localDir = Path.of("data");
        if (Files.isWritable(Path.of("."))) {
            return localDir.resolve("student.ser");
        }
        return Path.of(System.getProperty("java.io.tmpdir"), "skill-gap", "student.ser");
    }
}
