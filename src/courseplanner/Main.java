package courseplanner;

import courseplanner.ui.ConsoleMenu;

import java.util.Locale;
import java.util.Scanner;

/** Starts the application. Optional argument: the catalog folder to load. */
public class Main {

    private static final long STACK_SIZE = 512L * 1024 * 1024;

    private Main() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);   // decimal point in every country
        String folder = args.length > 0 ? args[0] : "data/curriculum";
        ConsoleMenu menu = new ConsoleMenu(new Scanner(System.in));
        // The algs4 DFS classes are recursive, so large catalogs need a large stack.
        new Thread(null, () -> menu.run(folder), "planner", STACK_SIZE).start();
    }
}
