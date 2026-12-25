package courseplanner.algorithm;

import edu.princeton.cs.algs4.Digraph;

/** Checks an order independently of the algorithm that produced it. */
public class OrderChecker {

    private OrderChecker() {
    }

    /** True if every vertex appears exactly once and every edge points forward. */
    public static boolean isValid(Digraph graph, Iterable<Integer> order) {
        int[] position = new int[graph.V()];   // 0 means "not seen yet"
        int count = 0;
        for (int v : order) {
            if (v < 0 || v >= graph.V() || position[v] != 0) {
                return false;
            }
            count++;
            position[v] = count;
        }
        if (count != graph.V()) {
            return false;
        }
        for (int v = 0; v < graph.V(); v++) {
            for (int w : graph.adj(v)) {
                if (position[v] >= position[w]) {
                    return false;
                }
            }
        }
        return true;
    }
}
