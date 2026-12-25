package courseplanner.algorithm;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Topological;

/**
 * DFS-based topological sort. The algorithm itself is algs4 library code:
 * Topological runs DirectedCycle and then takes the reverse postorder of DepthFirstOrder.
 */
public class DfsSorter implements TopologicalSorter {

    private final Topological topological;

    public DfsSorter(Digraph graph) {
        topological = new Topological(graph);
    }

    @Override
    public boolean hasOrder() {
        return topological.hasOrder();
    }

    @Override
    public Iterable<Integer> order() {
        if (!hasOrder()) {
            throw new IllegalStateException("The graph has a cycle, so no topological order exists.");
        }
        return topological.order();
    }
}
