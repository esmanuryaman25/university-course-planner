package courseplanner.algorithm;

/** Common view of the two topological sorting methods. */
public interface TopologicalSorter {

    /** True if every vertex could be ordered, i.e. the graph has no cycle. */
    boolean hasOrder();

    /** The vertices in topological order. Throws if there is a cycle. */
    Iterable<Integer> order();
}
