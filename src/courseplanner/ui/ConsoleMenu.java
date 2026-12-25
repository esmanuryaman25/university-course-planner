package courseplanner.ui;

import courseplanner.algorithm.DfsSorter;
import courseplanner.algorithm.KahnSorter;
import courseplanner.algorithm.OrderChecker;
import courseplanner.generator.CurriculumGenerator;
import courseplanner.io.CatalogFiles;
import courseplanner.model.Course;
import courseplanner.model.CourseCatalog;
import courseplanner.model.PlannerException;
import courseplanner.service.CoursePlanner;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Text menu. It only reads input and prints results; the logic is in other classes. */
public class ConsoleMenu {

    private static final int LONG_LIST = 200;

    private final Scanner input;
    private CourseCatalog catalog = new CourseCatalog();

    public ConsoleMenu(Scanner input) {
        this.input = input;
    }

    public void run(String startFolder) {
        execute(() -> load(startFolder));
        try {
            boolean running = true;
            while (running) {
                printMenu();
                running = handle(ask("Choice"));
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEnd of input.");
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== University Course Planner (" + catalog.courseCount() + " courses, "
                + catalog.prerequisiteCount() + " prerequisites) ===");
        System.out.println(" 1. List courses              8. Show valid course order");
        System.out.println(" 2. Add course                9. Check for circular prerequisites");
        System.out.println(" 3. Remove course            10. Show eligible courses");
        System.out.println(" 4. Add prerequisite         11. Compare Kahn and DFS");
        System.out.println(" 5. Remove prerequisite      12. Load catalog from folder");
        System.out.println(" 6. Show prerequisites       13. Save catalog to folder");
        System.out.println(" 7. Show dependency list     14. Generate random catalog");
        System.out.println(" 0. Exit");
    }

    /** Runs one menu choice. Returns false when the user wants to exit. */
    private boolean handle(String choice) {
        switch (choice) {
            case "0": return false;
            case "1": execute(this::listCourses); break;
            case "2": execute(this::addCourse); break;
            case "3": execute(this::removeCourse); break;
            case "4": execute(this::addPrerequisite); break;
            case "5": execute(this::removePrerequisite); break;
            case "6": execute(this::showPrerequisites); break;
            case "7": execute(this::showDependencies); break;
            case "8": execute(this::showOrder); break;
            case "9": execute(this::checkCycle); break;
            case "10": execute(this::showEligible); break;
            case "11": execute(this::compare); break;
            case "12": execute(() -> load(ask("Folder"))); break;
            case "13": execute(this::save); break;
            case "14": execute(this::generate); break;
            default: System.out.println("Error: please enter a number from 0 to 14.");
        }
        return true;
    }

    /** A menu action that may fail while reading or writing files. */
    private interface Action {
        void run() throws IOException;
    }

    /** One place for error handling: a failed action prints a message and the menu continues. */
    private void execute(Action action) {
        try {
            action.run();
        } catch (PlannerException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        } catch (InvalidPathException e) {
            System.out.println("Error: this is not a valid folder name.");
        }
    }

    private String ask(String question) {
        System.out.print(question + ": ");
        return input.nextLine().trim();
    }

    private int askNumber(String question) {
        String text = ask(question);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new PlannerException("Please enter a whole number, not \"" + text + "\".");
        }
    }

    private void listCourses() {
        for (String code : catalog.courseCodes()) {
            System.out.println(catalog.getCourse(code));
        }
        System.out.println("Total: " + catalog.courseCount());
    }

    private void addCourse() {
        String code = ask("Course code");
        String name = ask("Course name");
        Course course = new Course(code, name, askNumber("Credits"));
        catalog.addCourse(course);
        System.out.println("Added " + course.getCode() + ".");
    }

    private void removeCourse() {
        String code = catalog.requireCourse(ask("Course code"));
        int before = catalog.prerequisiteCount();
        catalog.removeCourse(code);
        System.out.println("Removed " + code + " and "
                + (before - catalog.prerequisiteCount()) + " prerequisite(s) connected to it.");
    }

    private void addPrerequisite() {
        String before = catalog.requireCourse(ask("Prerequisite (taken first)"));
        String after = catalog.requireCourse(ask("Course that requires it"));
        catalog.addPrerequisite(before, after);
        System.out.println("Added " + before + " -> " + after + ".");
        CoursePlanner planner = new CoursePlanner(catalog);
        if (planner.hasCycle()) {
            System.out.println("Warning: circular prerequisites: " + String.join(" -> ", planner.findCycle()));
        }
    }

    private void removePrerequisite() {
        String before = catalog.requireCourse(ask("Prerequisite (taken first)"));
        String after = catalog.requireCourse(ask("Course that requires it"));
        catalog.removePrerequisite(before, after);
        System.out.println("Removed " + before + " -> " + after + ".");
    }

    private void showPrerequisites() {
        String code = catalog.requireCourse(ask("Course code"));
        System.out.println("Direct prerequisites of " + catalog.getCourse(code).getName() + ":");
        if (catalog.prerequisitesOf(code).isEmpty()) {
            System.out.println("  (none)");
        }
        for (String required : catalog.prerequisitesOf(code)) {
            System.out.println("  " + catalog.getCourse(required));
        }
    }

    private void showDependencies() {
        System.out.println("Course -> courses that require it");
        CoursePlanner planner = new CoursePlanner(catalog);
        for (String code : catalog.courseCodes()) {
            System.out.println(code + " -> " + String.join(", ", planner.getGraph().dependentsOf(code)));
        }
    }

    private void showOrder() {
        int number = 1;
        for (String code : new CoursePlanner(catalog).kahnOrder()) {
            System.out.printf("%3d. %s%n", number++, catalog.getCourse(code));
        }
    }

    private void checkCycle() {
        CoursePlanner planner = new CoursePlanner(catalog);
        if (!planner.hasCycle()) {
            System.out.println("No circular prerequisites.");
            return;
        }
        System.out.println("Circular prerequisites: " + String.join(" -> ", planner.findCycle()));
        System.out.println("Courses that cannot be ordered: " + String.join(", ", planner.blockedCourses()));
    }

    private void showEligible() {
        String line = ask("Completed courses, separated by commas (empty for none)");
        Queue<String> completed = new Queue<>();
        if (!line.isEmpty()) {
            for (String code : line.split(",")) {
                completed.enqueue(code);
            }
        }
        Iterable<String> eligible = new CoursePlanner(catalog).eligibleCourses(completed);
        System.out.println("Eligible courses:");
        int count = 0;
        for (String code : eligible) {
            System.out.println("  " + catalog.getCourse(code));
            count++;
        }
        System.out.println("Total: " + count);
    }

    /** Runs both methods once on the current catalog. Careful timing is done by Benchmark. */
    private void compare() {
        CoursePlanner planner = new CoursePlanner(catalog);
        Digraph graph = planner.getGraph().getDigraph();

        long start = System.nanoTime();
        KahnSorter kahn = new KahnSorter(graph);
        long kahnTime = System.nanoTime() - start;

        start = System.nanoTime();
        DfsSorter dfs = new DfsSorter(graph);
        long dfsTime = System.nanoTime() - start;

        System.out.printf("Kahn: %.3f ms, DFS: %.3f ms (one run, only a rough indication)%n",
                kahnTime / 1e6, dfsTime / 1e6);
        if (!kahn.hasOrder() || !dfs.hasOrder()) {
            System.out.println("Kahn found an order: " + kahn.hasOrder());
            System.out.println("DFS found an order:  " + dfs.hasOrder());
            checkCycle();
            return;
        }
        System.out.println("Kahn order valid: " + OrderChecker.isValid(graph, kahn.order()));
        System.out.println("DFS order valid:  " + OrderChecker.isValid(graph, dfs.order()));
        if (catalog.courseCount() <= LONG_LIST) {
            System.out.println("Kahn: " + String.join(" ", planner.kahnOrder()));
            System.out.println("DFS:  " + String.join(" ", planner.dfsOrder()));
        }
    }

    private void load(String folder) throws IOException {
        catalog = CatalogFiles.load(Paths.get(folder));   // if this throws, the old catalog stays
        System.out.println("Loaded " + catalog.courseCount() + " courses and "
                + catalog.prerequisiteCount() + " prerequisites from " + folder);
    }

    private void save() throws IOException {
        String folder = ask("New folder");
        CatalogFiles.save(catalog, Paths.get(folder));
        System.out.println("Saved to " + folder);
    }

    private void generate() {
        int courses = askNumber("Number of courses");
        int prerequisites = askNumber("Number of prerequisites");
        catalog = CurriculumGenerator.randomCatalog(courses, prerequisites, askNumber("Random seed"));
        System.out.println("Generated a random catalog without cycles.");
    }
}
