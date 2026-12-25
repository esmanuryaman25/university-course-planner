package courseplanner;

/** A very small test framework: runs tests, prints PASS or FAIL, and counts failures. */
public class TestRunner {

    /** The body of one test. It fails by throwing anything. */
    public interface Test {
        void run() throws Exception;
    }

    private int passed = 0;
    private int failed = 0;

    public void test(String id, String description, Test body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + id + "  " + description);
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL  " + id + "  " + description + "  [" + e + "]");
        }
    }

    public boolean finish() {
        System.out.println();
        System.out.println("Total: " + (passed + failed) + ", passed: " + passed + ", failed: " + failed);
        return failed == 0;
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void checkEquals(Object expected, Object actual) {
        check(expected.equals(actual), "expected <" + expected + "> but got <" + actual + ">");
    }

    /** Checks that the body throws the expected exception with a message containing the text. */
    public static void checkThrows(Class<? extends Exception> type, String text, Test body) {
        try {
            body.run();
        } catch (Exception e) {
            check(type.isInstance(e), "wrong exception: " + e);
            check(e.getMessage().contains(text), "wrong message: " + e.getMessage());
            return;
        }
        throw new AssertionError("expected an exception containing: " + text);
    }
}
