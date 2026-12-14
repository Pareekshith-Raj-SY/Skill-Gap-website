package skillgap.service;

import skillgap.model.Priority;
import skillgap.model.Role;
import skillgap.model.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryRoleRepository implements RoleRepository {
    private final List<Role> roles = new ArrayList<>();
    private int nextId = 1;

    public InMemoryRoleRepository() { seed(); }

    @Override public synchronized List<Role> findAll() { return List.copyOf(roles); }

    @Override public synchronized Optional<Role> findById(int id) {
        return roles.stream().filter(r -> r.getId() == id).findFirst();
    }

    @Override public synchronized Role create(String title, String category, String summary, List<Skill> skills) {
        Role r = new Role(nextId++, title, category, "Custom", "Your own benchmark", summary, skills);
        roles.add(r);
        return r;
    }

    private static Skill s(String n, String g, int t, Priority p) { return new Skill(n, g, t, p); }

    private void add(String title, String cat, String level, String pay, String summary, Skill... skills) {
        roles.add(new Role(nextId++, title, cat, level, pay, summary, List.of(skills)));
    }

    private void seed() {
        Priority C = Priority.CRITICAL, H = Priority.HIGH, M = Priority.MEDIUM;

        add("Frontend Engineer", "Engineering", "Junior / Entry", "$75k - $115k",
            "Builds the screens people use: layout, interaction, accessibility and performance.",
            s("HTML & CSS", "Core Web", 4, C), s("JavaScript", "Core Web", 4, C),
            s("React", "Frameworks", 3, H), s("TypeScript", "Core Web", 3, H),
            s("Accessibility", "Quality", 3, M), s("Git", "Tooling", 3, M),
            s("Testing", "Quality", 2, M));

        add("Backend Engineer", "Engineering", "Junior / Entry", "$80k - $120k",
            "Designs services, APIs and data storage that the rest of a product depends on.",
            s("Java", "Languages", 4, C), s("Object-Oriented Design", "Languages", 4, C),
            s("SQL", "Data", 4, C), s("REST APIs", "Services", 3, H),
            s("Data Structures", "Fundamentals", 4, H), s("Git", "Tooling", 3, M),
            s("Testing", "Quality", 3, M), s("Docker", "Tooling", 2, M));

        add("Data Analyst", "Data & AI", "Junior / Entry", "$65k - $100k",
            "Turns raw data into answers: queries, cleaning, visualization and clear reporting.",
            s("SQL", "Data", 4, C), s("Python", "Languages", 3, H),
            s("Statistics", "Analysis", 3, C), s("Data Visualization", "Analysis", 3, H),
            s("Excel", "Tooling", 3, M), s("Communication", "Soft Skills", 3, M));

        add("Machine Learning Engineer", "Data & AI", "Junior / Entry", "$95k - $140k",
            "Trains, evaluates and ships models into real products.",
            s("Python", "Languages", 4, C), s("Linear Algebra", "Math", 3, H),
            s("Statistics", "Math", 4, C), s("Machine Learning", "ML", 4, C),
            s("Data Wrangling", "Data", 3, H), s("MLOps", "Tooling", 2, M));

        add("Cloud / DevOps Engineer", "Cloud & DevOps", "Junior / Entry", "$85k - $125k",
            "Keeps software building, deploying and running reliably.",
            s("Linux", "Systems", 4, C), s("Networking", "Systems", 3, H),
            s("Docker", "Containers", 4, C), s("Kubernetes", "Containers", 2, M),
            s("CI/CD", "Automation", 3, H), s("Cloud Platforms", "Cloud", 3, H),
            s("Scripting", "Automation", 3, M));

        add("Security Analyst", "Security", "Junior / Entry", "$75k - $110k",
            "Finds weaknesses and watches for attacks before they cause damage.",
            s("Networking", "Systems", 4, C), s("Linux", "Systems", 3, H),
            s("Threat Modeling", "Security", 3, C), s("Cryptography Basics", "Security", 3, H),
            s("Incident Response", "Security", 3, H), s("Scripting", "Automation", 2, M));

        add("Product Designer", "Product & Design", "Junior / Entry", "$70k - $105k",
            "Shapes how a product looks, feels and flows for real users.",
            s("User Research", "Research", 3, C), s("Wireframing", "Craft", 4, H),
            s("Visual Design", "Craft", 4, C), s("Prototyping", "Craft", 3, H),
            s("Design Systems", "Craft", 2, M), s("Communication", "Soft Skills", 3, M));
    }
}
