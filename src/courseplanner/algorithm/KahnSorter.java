package courseplanner.algorithm;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

/**
 * Kahn's queue-based topological sort, written from scratch for this project.
 * Only the graph (Digraph) comes from algs4; TopologicalX is not used.
 */
public class KahnSorter implements TopologicalSorter {

    private final int[] order;      // order[0..orderedCount-1] holds the result
    private final int[] indegree;   // prerequisites of each vertex not yet removed
    private int orderedCount = 0;

    public KahnSorter(Digraph graph) {
        int n = graph.V();
        order = new int[n];
        indegree = new int[n];

        // Step 1: count the incoming edges of every vertex.
        for (int v = 0; v < n; v++) {
            for (int w : graph.adj(v)) {
                indegree[w]++;
            }
        }

        // Step 2: put every vertex without prerequisites in the queue.
        int[] queue = new int[n];   // each vertex enters at most once, so n places are enough
        int head = 0;               // next place to read
        int tail = 0;               // next place to write
        for (int v = 0; v < n; v++) {
            if (indegree[v] == 0) {
                queue[tail++] = v;
            }
        }

        // Step 3: take a vertex, output it, and remove its outgoing edges.
        while (head < tail) {
            int v = queue[head++];
            order[orderedCount++] = v;
            for (int w : graph.adj(v)) {
                indegree[w]--;
                if (indegree[w] == 0) {
                    queue[tail++] = w;
                }
            }
        }
    }

    /** If a cycle exists, its vertices never reach indegree 0 and are never output. */
    @Override
    public boolean hasOrder() {
        return orderedCount == order.length;
    }

    @Override
    public Iterable<Integer> order() {
        if (!hasOrder()) {
            throw new IllegalStateException("The graph has a cycle, so no topological order exists.");
        }
        Queue<Integer> result = new Queue<>();
        for (int v : order) {
            result.enqueue(v);
        }
        return result;
    }

    /** Vertices that could not be ordered: those on a cycle or reachable from one. */
    public Iterable<Integer> blockedVertices() {
        Queue<Integer> blocked = new Queue<>();
        for (int v = 0; v < indegree.length; v++) {
            if (indegree[v] > 0) {
                blocked.enqueue(v);
            }
        }
        return blocked;
    }
}
