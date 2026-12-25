package courseplanner.benchmark;

import courseplanner.algorithm.DfsSorter;
import courseplanner.algorithm.KahnSorter;
import courseplanner.generator.CurriculumGenerator;
import courseplanner.graph.PrerequisiteGraph;
import courseplanner.model.CourseCatalog;
import courseplanner.service.CoursePlanner;
import edu.princeton.cs.algs4.DepthFirstOrder;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Measures running times and writes them to a CSV file. */
public class Benchmark {

    private static final int RUNS = 21;
    private static final long SEED = 2026;
    private static final long STACK_SIZE = 1024L * 1024 * 1024;   // DFS in algs4 is recursive

    private final List<String> rows = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        Path output = Paths.get(args.length > 0 ? args[0] : "results/benchmark.csv");
        Thread thread = new Thread(null, () -> new Benchmark().run(output), "benchmark", STACK_SIZE);
        thread.start();
        thread.join();
    }

    private void run(Path output) {
        // Warm-up: lets the JVM compile the code before the measured runs.
        for (int i = 0; i < 20; i++) {
            compareSorters("warmup", "acyclic", CurriculumGenerator.randomDag(20000, 80000, i));
        }
        rows.clear();
        rows.add("experiment,graph,vertices,edges,method,runs,median_ms,min_ms,max_ms");

        // Experiment 1: growing graphs with E = 4V, without and with a cycle.
        for (int v : new int[] {1000, 5000, 10000, 50000, 100000, 200000, 400000}) {
            Digraph dag = CurriculumGenerator.randomDag(v, 4 * v, SEED);
            // A copied graph has its edges in neat order in memory, which makes every method
            // faster. withCycle returns a copy, so the acyclic graph is copied too: a fair pair.
            compareSorters("size", "acyclic", new Digraph(dag));
            compareSorters("size", "cyclic", CurriculumGenerator.withCycle(dag, SEED));
            // The same graph with its edges in the random order in which they were created.
            compareSorters("layout", "not copied", dag);
        }
        // Experiment 2: fixed V, growing E.
        for (int factor : new int[] {1, 2, 4, 8, 16}) {
            Digraph dag = CurriculumGenerator.randomDag(50000, factor * 50000, SEED);
            compareSorters("density", "acyclic", new Digraph(dag));
        }
        // Experiment 3: operations of the application itself.
        for (int v : new int[] {100, 1000, 5000, 10000, 50000}) {
            measureOperations(CurriculumGenerator.randomCatalog(v, 4 * v, SEED));
        }

        try {
            Files.write(output, rows);
            System.out.println("Results written to " + output);
        } catch (IOException e) {
            System.out.println("Could not write " + output + ": " + e.getMessage());
        }
    }

    private void compareSorters(String experiment, String type, Digraph g) {
        measure(experiment, type, g.V(), g.E(), new String[] {"Kahn", "DFS (Topological)", "DepthFirstOrder only"},
                () -> new KahnSorter(g).hasOrder(),
                () -> new DfsSorter(g).hasOrder(),
                () -> new DepthFirstOrder(g).post(0) >= 0);
    }

    private void measureOperations(CourseCatalog catalog) {
        CoursePlanner planner = new CoursePlanner(catalog);
        Queue<String> firstHalf = new Queue<>();
        for (String code : planner.kahnOrder()) {
            if (firstHalf.size() < catalog.courseCount() / 2) {
                firstHalf.enqueue(code);
            }
        }
        measure("operations", "acyclic", catalog.courseCount(), catalog.prerequisiteCount(),
                new String[] {"Rebuild graph", "Eligible courses"},
                () -> new PrerequisiteGraph(catalog).getDigraph().V() > 0,
                () -> planner.eligibleCourses(firstHalf).iterator().hasNext());
    }

    /** A piece of work to time. The result is used so the JVM cannot skip the work. */
    private interface Task {
        boolean run();
    }

    /** Runs the tasks in turns, so that slow moments of the computer affect all of them. */
    private void measure(String experiment, String type, int v, int e, String[] names, Task... tasks) {
        long[][] times = new long[tasks.length][RUNS];
        int trueResults = 0;
        System.gc();
        for (int run = 0; run < RUNS; run++) {
            for (int t = 0; t < tasks.length; t++) {
                long start = System.nanoTime();
                boolean result = tasks[t].run();
                times[t][run] = System.nanoTime() - start;
                if (result) {
                    trueResults++;
                }
            }
        }
        for (int t = 0; t < tasks.length; t++) {
            Arrays.sort(times[t]);
            String row = String.format(Locale.US, "%s,%s,%d,%d,%s,%d,%.4f,%.4f,%.4f", experiment, type, v, e,
                    names[t], RUNS, times[t][RUNS / 2] / 1e6, times[t][0] / 1e6, times[t][RUNS - 1] / 1e6);
            rows.add(row);
            if (!experiment.equals("warmup")) {
                System.out.println(row);
            }
        }
        if (trueResults == 0) {
            System.out.println("Unexpected: no task returned true.");
        }
    }
}
