package courseplanner.service;

import courseplanner.algorithm.DfsSorter;
import courseplanner.algorithm.KahnSorter;
import courseplanner.algorithm.TopologicalSorter;
import courseplanner.graph.PrerequisiteGraph;
import courseplanner.model.CourseCatalog;
import courseplanner.model.PlannerException;
import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SET;

/** Answers planning questions about a catalog. It never changes the catalog. */
public class CoursePlanner {

    private final CourseCatalog catalog;
    private final PrerequisiteGraph graph;

    /** Builds the graph once; create a new planner after the catalog changes. */
    public CoursePlanner(CourseCatalog catalog) {
        this.catalog = catalog;
        this.graph = new PrerequisiteGraph(catalog);
    }

    /** A valid course order from Kahn's algorithm. */
    public Iterable<String> kahnOrder() {
        return orderFrom(new KahnSorter(graph.getDigraph()));
    }

    /** A valid course order from the DFS-based algs4 sort. */
    public Iterable<String> dfsOrder() {
        return orderFrom(new DfsSorter(graph.getDigraph()));
    }

    private Iterable<String> orderFrom(TopologicalSorter sorter) {
        if (!sorter.hasOrder()) {
            throw new PlannerException("No valid order exists. Circular prerequisites: "
                    + String.join(" -> ", findCycle()));
        }
        return graph.toCodes(sorter.order());
    }

    /** One cycle, first course repeated at the end; empty if there is none. */
    public Iterable<String> findCycle() {
        DirectedCycle finder = new DirectedCycle(graph.getDigraph());
        if (!finder.hasCycle()) {
            return new Queue<>();
        }
        return graph.toCodes(finder.cycle());
    }

    public boolean hasCycle() {
        return new DirectedCycle(graph.getDigraph()).hasCycle();
    }

    /** Courses that Kahn's algorithm cannot place because of a cycle. */
    public Iterable<String> blockedCourses() {
        return graph.toCodes(new KahnSorter(graph.getDigraph()).blockedVertices());
    }

    /** Courses not yet completed whose direct prerequisites are all completed. */
    public Iterable<String> eligibleCourses(Iterable<String> completedCodes) {
        SET<String> completed = new SET<>();
        for (String code : completedCodes) {
            completed.add(catalog.requireCourse(code));
        }
        Queue<String> eligible = new Queue<>();
        for (String code : catalog.courseCodes()) {
            if (!completed.contains(code) && allCompleted(catalog.prerequisitesOf(code), completed)) {
                eligible.enqueue(code);
            }
        }
        return eligible;
    }

    private boolean allCompleted(SET<String> required, SET<String> completed) {
        for (String code : required) {
            if (!completed.contains(code)) {
                return false;
            }
        }
        return true;
    }

    public PrerequisiteGraph getGraph() {
        return graph;
    }
}
