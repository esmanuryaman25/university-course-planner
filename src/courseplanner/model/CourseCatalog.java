package courseplanner.model;

import edu.princeton.cs.algs4.SET;
import edu.princeton.cs.algs4.ST;

/**
 * The editable list of courses and prerequisites.
 * algs4 Digraph cannot delete vertices or edges, so all changes are made here
 * and a new graph is built from this catalog when one is needed.
 */
public class CourseCatalog {

    // Ordered tables: listings come out in alphabetical order.
    private final ST<String, Course> courses = new ST<>();
    private final ST<String, SET<String>> prerequisites = new ST<>();
    private int prerequisiteCount = 0;

    public void addCourse(Course course) {
        if (courses.contains(course.getCode())) {
            throw new PlannerException("Course already exists: " + course.getCode());
        }
        courses.put(course.getCode(), course);
        prerequisites.put(course.getCode(), new SET<>());
    }

    /** Removes a course and every prerequisite relationship that mentions it. */
    public void removeCourse(String code) {
        String key = requireCourse(code);
        prerequisiteCount -= prerequisites.get(key).size();
        prerequisites.delete(key);
        courses.delete(key);
        for (String other : prerequisites.keys()) {
            SET<String> required = prerequisites.get(other);
            if (required.contains(key)) {
                required.delete(key);
                prerequisiteCount--;
            }
        }
    }

    /** Records that "before" must be completed before "after". */
    public void addPrerequisite(String before, String after) {
        String from = requireCourse(before);
        String to = requireCourse(after);
        if (from.equals(to)) {
            throw new PlannerException("A course cannot be its own prerequisite: " + from);
        }
        if (prerequisites.get(to).contains(from)) {
            throw new PlannerException("Prerequisite already exists: " + from + " -> " + to);
        }
        prerequisites.get(to).add(from);
        prerequisiteCount++;
    }

    public void removePrerequisite(String before, String after) {
        String from = requireCourse(before);
        String to = requireCourse(after);
        if (!prerequisites.get(to).contains(from)) {
            throw new PlannerException("No such prerequisite: " + from + " -> " + to);
        }
        prerequisites.get(to).delete(from);
        prerequisiteCount--;
    }

    /** Returns the normalized code, or throws if the course is unknown. */
    public String requireCourse(String code) {
        String key = Course.normalizeCode(code);
        if (!courses.contains(key)) {
            throw new PlannerException("Unknown course: " + key);
        }
        return key;
    }

    public Course getCourse(String code) {
        return courses.get(requireCourse(code));
    }

    /** All course codes in alphabetical order. */
    public Iterable<String> courseCodes() {
        return courses.keys();
    }

    /** Direct prerequisites of a course; a copy, so callers cannot change the catalog. */
    public SET<String> prerequisitesOf(String code) {
        return new SET<>(prerequisites.get(requireCourse(code)));
    }

    public int courseCount() {
        return courses.size();
    }

    public int prerequisiteCount() {
        return prerequisiteCount;
    }
}
