package courseplanner.io;

import courseplanner.model.Course;
import courseplanner.model.CourseCatalog;
import courseplanner.model.PlannerException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes a catalog as two CSV files in one folder:
 * courses.csv (code,name,credits) and prerequisites.csv (prerequisite,course).
 */
public class CatalogFiles {

    private static final String COURSES = "courses.csv";
    private static final String PREREQUISITES = "prerequisites.csv";
    private static final String COURSES_HEADER = "code,name,credits";
    private static final String PREREQUISITES_HEADER = "prerequisite,course";

    private CatalogFiles() {
    }

    public static CourseCatalog load(Path folder) throws IOException {
        CourseCatalog catalog = new CourseCatalog();
        readFile(folder.resolve(COURSES), COURSES_HEADER, 3, fields ->
                catalog.addCourse(new Course(fields[0], fields[1], parseCredits(fields[2]))));
        readFile(folder.resolve(PREREQUISITES), PREREQUISITES_HEADER, 2, fields ->
                catalog.addPrerequisite(fields[0], fields[1]));
        return catalog;
    }

    /** What to do with the fields of one data line. */
    private interface LineHandler {
        void handle(String[] fields);
    }

    private static void readFile(Path file, String header, int fieldCount, LineHandler handler)
            throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new PlannerException("File not found: " + file);
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).trim().equals(header)) {
            throw new PlannerException(file + ": the first line must be \"" + header + "\"");
        }
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                String[] fields = line.split(",", -1);
                if (fields.length != fieldCount) {
                    throw new PlannerException("Expected " + fieldCount + " fields.");
                }
                handler.handle(fields);
            } catch (PlannerException e) {
                throw new PlannerException(file + ", line " + (i + 1) + ": " + e.getMessage());
            }
        }
    }

    public static int parseCredits(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new PlannerException("Credits must be a whole number: " + text.trim());
        }
    }

    /** Saves the catalog. Existing data files are never overwritten. */
    public static void save(CourseCatalog catalog, Path folder) throws IOException {
        Path coursesFile = folder.resolve(COURSES);
        Path prerequisitesFile = folder.resolve(PREREQUISITES);
        if (Files.exists(coursesFile) || Files.exists(prerequisitesFile)) {
            throw new PlannerException("This folder already contains a catalog: " + folder);
        }
        List<String> courseLines = new ArrayList<>();
        List<String> prerequisiteLines = new ArrayList<>();
        courseLines.add(COURSES_HEADER);
        prerequisiteLines.add(PREREQUISITES_HEADER);
        for (String code : catalog.courseCodes()) {
            Course course = catalog.getCourse(code);
            courseLines.add(code + "," + course.getName() + "," + course.getCredits());
            for (String required : catalog.prerequisitesOf(code)) {
                prerequisiteLines.add(required + "," + code);
            }
        }
        Files.createDirectories(folder);
        Files.write(coursesFile, courseLines, StandardCharsets.UTF_8);
        Files.write(prerequisitesFile, prerequisiteLines, StandardCharsets.UTF_8);
    }
}
