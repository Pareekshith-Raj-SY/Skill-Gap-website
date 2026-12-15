# Skill GAP (Java)

Student skill-gap analysis and learning roadmap, written only in Java (JDK 17+).
No frameworks, no JavaScript, no external libraries: the JDK's built-in `HttpServer` renders every page on the server.

## Run
    ./run.sh          (Windows: run.bat)
Then open http://localhost:8080/skill-gap  (pass a port: `./run.sh 9000` or set `PORT`)

## Deploy on Vercel
This repository includes a `Dockerfile` and `vercel.json` (`"framework": "container"`) so Vercel builds and runs the pure-Java OOP `HttpServer` via Vercel's Container Runtime.
1. Import the GitHub repository in Vercel (or run `vercel --prod`).
2. Vercel detects `vercel.json` and `Dockerfile`, builds the JDK 21 image, and routes traffic to `PORT=80`.

## OOP concepts used
- Encapsulation: private fields with getters (Skill, Student, Task, Role)
- Inheritance and abstraction: Role and Task extend abstract BaseEntity
- Interfaces and polymorphism: RoleRepository -> InMemoryRoleRepository; ReadinessScorer -> WeightedReadinessScorer
- Enums with behaviour: Priority, Status (next()), GapLevel
- Composition and dependency injection: SkillGapController receives its collaborators in the constructor
- Nested classes: GapAnalysis.Row
- Serialization: StudentStore saves progress to data/student.ser
- Collections and streams, exceptions, switch expressions

## Layout
    src/skillgap/model    entities and enums
    src/skillgap/service  scoring, roadmap generation, storage
    src/skillgap/web      controller, HTML renderer, SVG radar chart, CSS
    src/skillgap/Main.java

## Languages
| Language | Files | Bytes | Percentage |
| :--- | ---: | ---: | ---: |
| Java | 22 | 49,178 | 85.56% |
| CSS | 1 | 5,600 | 9.74% |
| Markdown | 1 | 1,556 | 2.71% |
| Dockerfile | 1 | 437 | 0.76% |
| Batchfile | 1 | 274 | 0.48% |
| Shell | 1 | 232 | 0.40% |
| JSON | 1 | 85 | 0.15% |
| Other (`.gitignore`, `.dockerignore`) | 2 | 118 | 0.20% |
