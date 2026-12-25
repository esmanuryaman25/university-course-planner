package courseplanner.generator;

import courseplanner.io.CatalogFiles;
import courseplanner.model.Course;
import courseplanner.model.CourseCatalog;
import courseplanner.model.PlannerException;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.SET;
import edu.princeton.cs.algs4.StdRandom;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Creates random curricula. The same seed always gives the same result. */
public class CurriculumGenerator {

    private CurriculumGenerator() {
    }

    /**
     * Random graph without cycles: the vertices get a hidden random order and
     * every edge points from an earlier vertex to a later one.
     */
    public static Digraph randomDag(int vertices, int edges, long seed) {
        if (vertices < 1) {
            throw new PlannerException("The number of courses must be at least 1.");
        }
        long maxEdges = (long) vertices * (vertices - 1) / 2;
        if (edges < 0 || edges > maxEdges) {
            throw new PlannerException("The number of prerequisites must be between 0 and " + maxEdges + ".");
        }
        StdRandom.setSeed(seed);
        int[] hidden = StdRandom.permutation(vertices);
        Digraph graph = new Digraph(vertices);
        SET<Long> used = new SET<>();
        while (graph.E() < edges) {
            int a = StdRandom.uniformInt(vertices);
            int b = StdRandom.uniformInt(vertices);
            if (a == b) {
                continue;
            }
            int first = Math.min(a, b);
            int second = Math.max(a, b);
            long key = (long) first * vertices + second;   // one number per possible edge
            if (!used.contains(key)) {
                used.add(key);
                graph.addEdge(hidden[first], hidden[second]);
            }
        }
        return graph;
    }

    /** Copies a graph and adds one edge w -> v for an existing edge v -> w, which creates a cycle. */
    public static Digraph withCycle(Digraph graph, long seed) {
        if (graph.E() == 0) {
            throw new PlannerException("A graph without edges cannot be given a cycle this way.");
        }
        StdRandom.setSeed(seed);
        int v = StdRandom.uniformInt(graph.V());
        while (graph.outdegree(v) == 0) {
            v = StdRandom.uniformInt(graph.V());
        }
        int w = graph.adj(v).iterator().next();
        Digraph copy = new Digraph(graph);
        copy.addEdge(w, v);
        return copy;
    }

    /** The same random graph as a catalog with invented course codes and names. */
    public static CourseCatalog randomCatalog(int vertices, int edges, long seed) {
        Digraph graph = randomDag(vertices, edges, seed);
        CourseCatalog catalog = new CourseCatalog();
        for (int v = 0; v < vertices; v++) {
            catalog.addCourse(new Course(code(v), "Generated Course " + v, 6));
        }
        for (int v = 0; v < vertices; v++) {
            for (int w : graph.adj(v)) {
                catalog.addPrerequisite(code(v), code(w));
            }
        }
        return catalog;
    }

    private static String code(int v) {
        return String.format("G%06d", v);
    }

    /** Command line use: vertices edges seed output-folder */
    public static void main(String[] args) throws IOException {
        if (args.length != 4) {
            System.out.println("Usage: CurriculumGenerator <courses> <prerequisites> <seed> <output folder>");
            return;
        }
        try {
            CourseCatalog catalog = randomCatalog(Integer.parseInt(args[0]),
                    Integer.parseInt(args[1]), Long.parseLong(args[2]));
            Path folder = Paths.get(args[3]);
            CatalogFiles.save(catalog, folder);
            System.out.println("Wrote " + catalog.courseCount() + " courses and "
                    + catalog.prerequisiteCount() + " prerequisites to " + folder);
        } catch (NumberFormatException e) {
            System.out.println("Error: the first three arguments must be whole numbers.");
        } catch (PlannerException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
