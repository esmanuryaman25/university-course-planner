package courseplanner.graph;

import courseplanner.model.CourseCatalog;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.princeton.cs.algs4.Queue;

/**
 * A snapshot of the catalog as an algs4 Digraph.
 * Edge v -> w means: course v must be completed before course w.
 */
public class PrerequisiteGraph {

    // Hash table: course code -> vertex number. algs4.jar has no class named HashST;
    // SeparateChainingHashST is the hash table from the same book section (3.4).
    private final SeparateChainingHashST<String, Integer> indexOf = new SeparateChainingHashST<>();
    private final String[] codeOf;
    private final Digraph digraph;

    public PrerequisiteGraph(CourseCatalog catalog) {
        codeOf = new String[catalog.courseCount()];
        int next = 0;
        for (String code : catalog.courseCodes()) {
            codeOf[next] = code;
            indexOf.put(code, next);
            next++;
        }
        digraph = new Digraph(codeOf.length);
        for (String course : codeOf) {
            for (String required : catalog.prerequisitesOf(course)) {
                digraph.addEdge(indexOf.get(required), indexOf.get(course));
            }
        }
    }

    public Digraph getDigraph() {
        return digraph;
    }

    /** Translates vertex numbers back to course codes, keeping their order. */
    public Iterable<String> toCodes(Iterable<Integer> vertices) {
        Queue<String> codes = new Queue<>();
        for (int v : vertices) {
            codes.enqueue(codeOf[v]);
        }
        return codes;
    }

    /** Courses that directly require the given course. */
    public Iterable<String> dependentsOf(String code) {
        return toCodes(digraph.adj(indexOf.get(code)));
    }
}
