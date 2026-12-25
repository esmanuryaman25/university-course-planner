package courseplanner;

import static courseplanner.TestRunner.check;
import static courseplanner.TestRunner.checkEquals;
import static courseplanner.TestRunner.checkThrows;

import courseplanner.algorithm.DfsSorter;
import courseplanner.algorithm.KahnSorter;
import courseplanner.algorithm.OrderChecker;
import courseplanner.generator.CurriculumGenerator;
import courseplanner.graph.PrerequisiteGraph;
import courseplanner.io.CatalogFiles;
import courseplanner.model.Course;
import courseplanner.model.CourseCatalog;
import courseplanner.model.PlannerException;
import courseplanner.service.CoursePlanner;
import courseplanner.ui.ConsoleMenu;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;

/** All automatic tests. Run from the project folder, because the tests read data/. */
public class AllTests {

    private static final Path CURRICULUM = Paths.get("data/curriculum");
    private static final Path CYCLIC = Paths.get("data/cyclic");
    private static final Path GENERATED = Paths.get("data/generated");

    public static void main(String[] args) throws InterruptedException {
        // Large stack for the recursive DFS classes of algs4, as in Main.
        Thread thread = new Thread(null, AllTests::runAll, "tests", 512L * 1024 * 1024);
        thread.start();
        thread.join();
    }

    private static void runAll() {
        TestRunner t = new TestRunner();
        t.test("T01", "Main dataset loads and meets the minimum size", AllTests::datasetSize);
        t.test("T02", "Add and remove a course, including its relationships", AllTests::removeCourse);
        t.test("T03", "Direct prerequisites and dependents are correct", AllTests::directPrerequisites);
        t.test("T04", "Kahn and DFS give valid orders for the main dataset", AllTests::validOrders);
        t.test("T05", "Order checker rejects wrong orders", AllTests::checkerRejects);
        t.test("T06", "Cycle is detected by both methods and named", AllTests::cycleDetected);
        t.test("T07", "Removing one prerequisite repairs the cycle", AllTests::cycleRepaired);
        t.test("T08", "Eligible courses for typical completed lists", AllTests::eligibility);
        t.test("T09", "Empty catalog", AllTests::emptyCatalog);
        t.test("T10", "Single course and courses without relationships", AllTests::isolatedCourses);
        t.test("T11", "Unknown courses are rejected", AllTests::unknownCourses);
        t.test("T12", "Duplicate courses and prerequisites are rejected", AllTests::duplicates);
        t.test("T13", "Self-prerequisite and invalid course data are rejected", AllTests::invalidInput);
        t.test("T14", "Damaged and missing files give clear errors", AllTests::damagedFiles);
        t.test("T15", "Save and load returns the same catalog", AllTests::saveAndLoad);
        t.test("T16", "Generator: size, no cycle, same seed gives same graph", AllTests::generator);
        t.test("T17", "Kahn agrees with algs4 on 1000 random graphs", AllTests::randomGraphs);
        t.test("T18", "Different sizes: 10 to 100000 courses", AllTests::differentSizes);
        t.test("T19", "Chain of 100000 courses", AllTests::longChain);
        t.test("T20", "Menu survives wrong input and end of input", AllTests::menu);
        if (!t.finish()) {
            System.exit(1);
        }
    }

    // ---------- helpers ----------

    private static CourseCatalog catalogOf(String... codes) {
        CourseCatalog catalog = new CourseCatalog();
        for (String code : codes) {
            catalog.addCourse(new Course(code, "Course " + code, 6));
        }
        return catalog;
    }

    private static String join(Iterable<String> items) {
        return String.join(" ", items);
    }

    private static void checkBothValid(Digraph g) {
        check(OrderChecker.isValid(g, new KahnSorter(g).order()), "Kahn order is wrong");
        check(OrderChecker.isValid(g, new DfsSorter(g).order()), "DFS order is wrong");
    }

    // ---------- tests ----------

    private static void datasetSize() throws Exception {
        CourseCatalog catalog = CatalogFiles.load(CURRICULUM);
        checkEquals(32, catalog.courseCount());
        checkEquals(48, catalog.prerequisiteCount());
        checkEquals("Data Structures", catalog.getCourse("CS201").getName());
        checkEquals(200, CatalogFiles.load(GENERATED).courseCount());
    }

    private static void removeCourse() {
        CourseCatalog catalog = catalogOf("A", "B", "C");
        catalog.addPrerequisite("A", "B");
        catalog.addPrerequisite("B", "C");
        catalog.addPrerequisite("A", "C");
        catalog.removeCourse("B");
        checkEquals("A C", join(catalog.courseCodes()));
        checkEquals(1, catalog.prerequisiteCount());
        checkEquals("A", join(catalog.prerequisitesOf("C")));
        checkEquals("A C", join(new CoursePlanner(catalog).kahnOrder()));
    }

    private static void directPrerequisites() throws Exception {
        CourseCatalog catalog = CatalogFiles.load(CURRICULUM);
        checkEquals("CS102 MATH110", join(catalog.prerequisitesOf("cs201")));
        checkEquals("CS102", join(new PrerequisiteGraph(catalog).dependentsOf("CS101")));
        catalog.prerequisitesOf("CS201").delete("CS102");   // changes only the copy
        checkEquals("CS102 MATH110", join(catalog.prerequisitesOf("CS201")));
    }

    private static void validOrders() throws Exception {
        checkBothValid(new PrerequisiteGraph(CatalogFiles.load(CURRICULUM)).getDigraph());
        checkBothValid(new PrerequisiteGraph(CatalogFiles.load(GENERATED)).getDigraph());
    }

    private static void checkerRejects() {
        Digraph g = new Digraph(3);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        check(OrderChecker.isValid(g, Arrays.asList(0, 1, 2)), "correct order was rejected");
        check(!OrderChecker.isValid(g, Arrays.asList(1, 0, 2)), "edge points backwards");
        check(!OrderChecker.isValid(g, Arrays.asList(0, 1)), "vertex is missing");
        check(!OrderChecker.isValid(g, Arrays.asList(0, 1, 1)), "vertex is repeated");
    }

    private static void cycleDetected() throws Exception {
        CourseCatalog catalog = CatalogFiles.load(CYCLIC);
        CoursePlanner planner = new CoursePlanner(catalog);
        check(planner.hasCycle(), "cycle not found");
        // The first and last course are equal, and every step is a real prerequisite.
        String[] cycle = join(planner.findCycle()).split(" ");
        checkEquals(4, cycle.length);
        checkEquals(cycle[0], cycle[3]);
        for (int i = 0; i < 3; i++) {
            check(catalog.prerequisitesOf(cycle[i + 1]).contains(cycle[i]), "not a real edge");
        }
        // CS401 is not on the cycle, but it depends on it.
        checkEquals("CS102 CS201 CS301 CS401", join(planner.blockedCourses()));
        checkThrows(PlannerException.class, "Circular", planner::kahnOrder);
        checkThrows(PlannerException.class, "Circular", planner::dfsOrder);
    }

    private static void cycleRepaired() throws Exception {
        CourseCatalog catalog = CatalogFiles.load(CYCLIC);
        catalog.removePrerequisite("CS301", "CS102");
        CoursePlanner planner = new CoursePlanner(catalog);
        check(!planner.hasCycle(), "cycle should be gone");
        checkEquals("", join(planner.blockedCourses()));
        checkBothValid(planner.getGraph().getDigraph());
    }

    private static void eligibility() {
        CourseCatalog catalog = catalogOf("A", "B", "C", "D");
        catalog.addPrerequisite("A", "C");
        catalog.addPrerequisite("B", "C");
        catalog.addPrerequisite("C", "D");
        CoursePlanner planner = new CoursePlanner(catalog);
        checkEquals("A B", join(planner.eligibleCourses(Collections.emptyList())));
        checkEquals("B", join(planner.eligibleCourses(Arrays.asList("A"))));
        checkEquals("C", join(planner.eligibleCourses(Arrays.asList(" a ", "B", "B"))));
        checkEquals("", join(planner.eligibleCourses(Arrays.asList("A", "B", "C", "D"))));
    }

    private static void emptyCatalog() {
        CoursePlanner planner = new CoursePlanner(new CourseCatalog());
        checkEquals("", join(planner.kahnOrder()));
        checkEquals("", join(planner.dfsOrder()));
        checkEquals("", join(planner.eligibleCourses(Collections.emptyList())));
        check(!planner.hasCycle(), "an empty graph has no cycle");
    }

    private static void isolatedCourses() {
        checkEquals("A", join(new CoursePlanner(catalogOf("A")).kahnOrder()));
        CoursePlanner planner = new CoursePlanner(catalogOf("A", "B", "C"));
        checkBothValid(planner.getGraph().getDigraph());
        checkEquals("A B C", join(planner.eligibleCourses(Collections.emptyList())));
    }

    private static void unknownCourses() {
        CourseCatalog catalog = catalogOf("A", "B");
        checkThrows(PlannerException.class, "Unknown course: X", () -> catalog.removeCourse("X"));
        checkThrows(PlannerException.class, "Unknown course: X", () -> catalog.addPrerequisite("A", "X"));
        checkThrows(PlannerException.class, "Unknown course: X",
                () -> new CoursePlanner(catalog).eligibleCourses(Arrays.asList("A", "X")));
        checkThrows(PlannerException.class, "No such prerequisite", () -> catalog.removePrerequisite("A", "B"));
    }

    private static void duplicates() {
        CourseCatalog catalog = catalogOf("A", "B");
        catalog.addPrerequisite("A", "B");
        checkThrows(PlannerException.class, "already exists", () -> catalog.addCourse(new Course("a", "Again", 6)));
        checkThrows(PlannerException.class, "already exists", () -> catalog.addPrerequisite("A", "B"));
        checkEquals(2, catalog.courseCount());
        checkEquals(1, catalog.prerequisiteCount());
    }

    private static void invalidInput() {
        checkThrows(PlannerException.class, "own prerequisite", () -> catalogOf("A").addPrerequisite("A", "a"));
        checkThrows(PlannerException.class, "must not be empty", () -> new Course("  ", "Name", 6));
        checkThrows(PlannerException.class, "letters and digits", () -> new Course("CS-1", "Name", 6));
        checkThrows(PlannerException.class, "must not be empty", () -> new Course("CS1", " ", 6));
        checkThrows(PlannerException.class, "comma", () -> new Course("CS1", "A, B", 6));
        checkThrows(PlannerException.class, "between 1 and 30", () -> new Course("CS1", "Name", 0));
        checkThrows(PlannerException.class, "whole number", () -> CatalogFiles.parseCredits("six"));
    }

    private static void damagedFiles() throws Exception {
        Path folder = Files.createTempDirectory("planner-test");
        Path courses = folder.resolve("courses.csv");
        Path prerequisites = folder.resolve("prerequisites.csv");
        try {
            checkThrows(PlannerException.class, "File not found", () -> CatalogFiles.load(folder));
            Files.write(courses, Arrays.asList("wrong header"));
            checkThrows(PlannerException.class, "first line must be", () -> CatalogFiles.load(folder));
            Files.write(courses, Arrays.asList("code,name,credits", "A,Course A,6", "B,Course B"));
            checkThrows(PlannerException.class, "line 3: Expected 3 fields", () -> CatalogFiles.load(folder));
            Files.write(courses, Arrays.asList("code,name,credits", "A,Course A,6"));
            Files.write(prerequisites, Arrays.asList("prerequisite,course", "A,Z"));
            checkThrows(PlannerException.class, "line 2: Unknown course: Z", () -> CatalogFiles.load(folder));
        } finally {
            Files.deleteIfExists(courses);
            Files.deleteIfExists(prerequisites);
            Files.delete(folder);
        }
    }

    private static void saveAndLoad() throws Exception {
        Path folder = Files.createTempDirectory("planner-test");
        try {
            CourseCatalog original = CatalogFiles.load(CURRICULUM);
            CatalogFiles.save(original, folder);
            CourseCatalog copy = CatalogFiles.load(folder);
            checkEquals(join(original.courseCodes()), join(copy.courseCodes()));
            for (String code : original.courseCodes()) {
                checkEquals(original.getCourse(code).toString(), copy.getCourse(code).toString());
                checkEquals(join(original.prerequisitesOf(code)), join(copy.prerequisitesOf(code)));
            }
            checkThrows(PlannerException.class, "already contains", () -> CatalogFiles.save(original, folder));
        } finally {
            Files.deleteIfExists(folder.resolve("courses.csv"));
            Files.deleteIfExists(folder.resolve("prerequisites.csv"));
            Files.delete(folder);
        }
    }

    private static void generator() {
        Digraph g = CurriculumGenerator.randomDag(500, 2000, 7);
        checkEquals(500, g.V());
        checkEquals(2000, g.E());
        check(new KahnSorter(g).hasOrder(), "generated graph has a cycle");
        check(!new KahnSorter(CurriculumGenerator.withCycle(g, 7)).hasOrder(), "cycle was not added");
        checkEquals(g.toString(), CurriculumGenerator.randomDag(500, 2000, 7).toString());
        checkEquals(10, CurriculumGenerator.randomDag(5, 10, 1).E());   // the maximum possible
        checkThrows(PlannerException.class, "between 0 and 10", () -> CurriculumGenerator.randomDag(5, 11, 1));
        checkThrows(PlannerException.class, "at least 1", () -> CurriculumGenerator.randomDag(0, 0, 1));
    }

    /** Edges in any direction, so some graphs have cycles and some do not. */
    private static void randomGraphs() {
        Random random = new Random(42);
        int acyclic = 0;
        for (int i = 0; i < 1000; i++) {
            int n = 2 + random.nextInt(12);
            Digraph g = new Digraph(n);
            for (int e = random.nextInt(2 * n); e > 0; e--) {
                g.addEdge(random.nextInt(n), random.nextInt(n));
            }
            boolean hasCycle = new DirectedCycle(g).hasCycle();
            checkEquals(!hasCycle, new KahnSorter(g).hasOrder());
            if (!hasCycle) {
                checkBothValid(g);
                acyclic++;
            }
        }
        check(acyclic > 100 && acyclic < 900, "the sample should contain both kinds, acyclic = " + acyclic);
    }

    private static void differentSizes() {
        for (int n : new int[] {10, 100, 1000, 10000, 100000}) {
            checkBothValid(CurriculumGenerator.randomDag(n, 4 * n, n));
        }
    }

    private static void longChain() {
        int n = 100000;
        Digraph g = new Digraph(n);
        for (int v = 0; v < n - 1; v++) {
            g.addEdge(v, v + 1);
        }
        checkBothValid(g);
    }

    private static void menu() throws Exception {
        String typed = "abc\n99\n2\nCS999\nNew Course\nsix\n3\nNOPE\n12\nno/such/folder\n1\n";
        PrintStream normalOutput = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, "UTF-8"));
            new ConsoleMenu(new Scanner(typed)).run(CURRICULUM.toString());
        } finally {
            System.setOut(normalOutput);
        }
        String text = captured.toString("UTF-8");
        check(text.contains("Error: please enter a number from 0 to 14."), "wrong choice");
        check(text.contains("Error: Please enter a whole number, not \"six\"."), "wrong number");
        check(text.contains("Error: Unknown course: NOPE"), "unknown course");
        check(text.contains("Error: File not found"), "missing folder");
        check(text.contains("Total: 32"), "the old catalog should still be there");
        check(text.contains("End of input."), "end of input");
    }
}
