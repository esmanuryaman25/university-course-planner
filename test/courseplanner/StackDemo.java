package courseplanner;

import courseplanner.algorithm.DfsSorter;
import courseplanner.algorithm.KahnSorter;
import edu.princeton.cs.algs4.Digraph;

/**
 * Shows why Main uses a large stack: on a long chain of courses the recursive
 * DFS of algs4 overflows the default Java stack, while Kahn's algorithm does not.
 */
public class StackDemo {

    private StackDemo() {
    }

    public static void main(String[] args) {
        for (int n : new int[] {1000, 5000, 10000, 50000, 100000}) {
            Digraph chain = new Digraph(n);
            for (int v = 0; v < n - 1; v++) {
                chain.addEdge(v, v + 1);
            }
            String dfs;
            try {
                dfs = new DfsSorter(chain).hasOrder() ? "ok" : "no order";
            } catch (StackOverflowError e) {
                dfs = "StackOverflowError";
            }
            String kahn = new KahnSorter(chain).hasOrder() ? "ok" : "no order";
            System.out.println("Chain of " + n + " courses: Kahn " + kahn + ", DFS " + dfs);
        }
    }
}
