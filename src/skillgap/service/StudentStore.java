package skillgap.service;

import skillgap.model.Student;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves and loads the student with Java serialization (replaces the cloud sync). */
public class StudentStore {
    private final Path file;

    public StudentStore(Path file) { this.file = file; }

    public Student load() {
        if (Files.exists(file)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
                return (Student) in.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Could not read " + file + ": " + e.getMessage());
            }
        }
        return new Student();
    }

    public void save(Student student) throws IOException {
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(student);
        }
    }
}
