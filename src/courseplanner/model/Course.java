package courseplanner.model;

/** One university course. Objects are immutable and always valid. */
public class Course {

    private final String code;
    private final String name;
    private final int credits;

    public Course(String code, String name, int credits) {
        this.code = normalizeCode(code);
        if (name == null || name.trim().isEmpty()) {
            throw new PlannerException("Course name must not be empty.");
        }
        if (name.contains(",")) {
            throw new PlannerException("Course name must not contain a comma (the data files are CSV).");
        }
        if (credits < 1 || credits > 30) {
            throw new PlannerException("Credits must be between 1 and 30.");
        }
        this.name = name.trim();
        this.credits = credits;
    }

    /** Makes " cs101 " and "CS101" the same key, and rejects malformed codes. */
    public static String normalizeCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new PlannerException("Course code must not be empty.");
        }
        String result = code.trim().toUpperCase(java.util.Locale.ROOT);
        if (!result.matches("[A-Z0-9]+")) {
            throw new PlannerException("Course code may contain only letters and digits: " + code.trim());
        }
        return result;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-36s %2d credits", code, name, credits);
    }
}
