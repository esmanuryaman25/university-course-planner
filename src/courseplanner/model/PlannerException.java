package courseplanner.model;

/** Signals a problem the user can fix, such as an unknown course code. */
public class PlannerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PlannerException(String message) {
        super(message);
    }
}
