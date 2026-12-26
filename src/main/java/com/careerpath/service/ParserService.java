
package com.careerpath.service;

import com.careerpath.model.AcademicResult;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParserService {

    private static final Pattern PART_PATTERN =
            Pattern.compile(
                    "\\b(?:PART|SEMESTER)\\s*(\\d+)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private static final String COURSE_CODE =
            "[A-Z]{2,5}\\d{2,4}[A-Z]?";

    private static final String GRADE =
            "A[+-]?|B[+-]?|C[+-]?|D[+-]?|F|L";

    private static final Pattern COURSE_START_PATTERN =
            Pattern.compile(
                    "^(" + COURSE_CODE + ")\\s+(.+)$",
                    Pattern.CASE_INSENSITIVE
            );

    // Existing format: course name, grade point, credit, grade
    private static final Pattern GRADE_POINT_PATTERN =
        Pattern.compile(
                "^(.*?)\\s+(\\d+(?:\\.\\d+)?)\\s+(\\d+(?:\\.\\d+)?)\\s+("
                + GRADE + ")(?:\\s+[A-Z]{1,5})?$",
                Pattern.CASE_INSENSITIVE
        );

    // New format: course name, credit, grade
    private static final Pattern CREDIT_GRADE_PATTERN =
            Pattern.compile(
                    "^(.*?)\\s+(\\d+(?:\\.\\d+)?)\\s+(" + GRADE + ")$",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern CGPA_PATTERN =
            Pattern.compile(
                    "\\b(?:FINAL\\s+CGPA|OVERALL\\s+CGPA)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern CGPA_VALUE_PATTERN =
            Pattern.compile("\\b([0-4](?:\\.\\d{1,2})?)\\b");

    public List<AcademicResult> parseAcademicResults(String text) {

        List<AcademicResult> results = new ArrayList<>();

        if (text == null || text.trim().isEmpty()) {
            System.out.println("Transcript text is empty.");
            return results;
        }

        String[] lines = text.split("\\R");

        int currentSemester = 0;
        StringBuilder courseBuffer = null;
        String currentCourseCode = null;

        for (String rawLine : lines) {

            String line = cleanLine(rawLine);

            if (line.isEmpty()) {
                continue;
            }

            Matcher semesterMatcher = PART_PATTERN.matcher(line);

            if (semesterMatcher.find()) {

                if (courseBuffer != null) {
                    parseCourse(
                            currentCourseCode,
                            courseBuffer.toString(),
                            currentSemester,
                            results
                    );
                }

                currentCourseCode = null;
                courseBuffer = null;

                int detectedSemester =
        Integer.parseInt(semesterMatcher.group(1));

if (detectedSemester < 1 || detectedSemester > 8) {
    currentSemester = 0;
    continue;
}

currentSemester = detectedSemester;

                System.out.println(
                        "Detected semester: " + currentSemester
                );

                continue;
            }

            if (currentSemester < 1 || currentSemester > 8) {
                continue;
            }

            String upper = line.toUpperCase();

            // Detect transcript summary and footer information.
boolean summaryLine =
        upper.contains("THIS IS COMPUTER GENERATED")
        || upper.startsWith("GPA :")
        || upper.startsWith("GPA:")
        || upper.startsWith("UNITS OBTAINED")
        || upper.contains("AD DATE")
        || upper.contains("OVERALL SUMMARY")
        || upper.contains("OVERALL CGPA")
        || upper.contains("CAREER INTEREST")
        || upper.contains("DOCUMENT TYPE")
        || upper.contains("IMPORTANT:");

if (summaryLine) {

    // Process the previous course before skipping the summary.
    if (courseBuffer != null) {

        parseCourse(
                currentCourseCode,
                courseBuffer.toString(),
                currentSemester,
                results
        );

        courseBuffer = null;
        currentCourseCode = null;
    }

    continue;
}

// Ignore ordinary table headers and irrelevant document information.
if (upper.contains("COURSE CODE")
        || upper.contains("COURSE TITLE")
        || upper.contains("COURSE NAME")
        || upper.contains("CREDIT")
        || upper.contains("ACADEMIC RESULTS")
        || upper.contains("SEMESTER GPA")
        || upper.contains("FICTIONAL")
        || upper.contains("NOT AN OFFICIAL")
        || upper.contains("NOT VALID")) {

    continue;
}

            Matcher courseMatcher =
                    COURSE_START_PATTERN.matcher(line);

            if (courseMatcher.matches()) {

                if (courseBuffer != null) {
                    parseCourse(
                            currentCourseCode,
                            courseBuffer.toString(),
                            currentSemester,
                            results
                    );
                }

                currentCourseCode =
                        courseMatcher.group(1).toUpperCase();

                courseBuffer = new StringBuilder(
                        courseMatcher.group(2)
                );

            } else if (courseBuffer != null) {

                courseBuffer.append(" ").append(line);
            }
        }

        if (courseBuffer != null) {
            parseCourse(
                    currentCourseCode,
                    courseBuffer.toString(),
                    currentSemester,
                    results
            );
        }

        System.out.println(
                "Total academic results parsed: " + results.size()
        );

        return results;
    }

    private boolean parseCourse(
            String courseCode,
            String courseText,
            int semester,
            List<AcademicResult> results) {

        if (courseCode == null
                || courseText == null
                || semester < 1
                || semester > 8) {
            return false;
        }

        String content = cleanLine(courseText);

// Remove transcript summary information that may
// accidentally be appended to the final course.
content = content.replaceAll(
    "(?i)\\s*(OVERALL SUMMARY|OVERALL CGPA|"
    + "CAREER INTEREST|ACADEMIC RECORD|"
    + "DOCUMENT TYPE|IMPORTANT:).*",
    ""
).trim();

        Double gradePoint = null;
        String grade;
        String courseName;

        Matcher gradePointMatcher =
                GRADE_POINT_PATTERN.matcher(content);

        if (gradePointMatcher.matches()) {

            courseName = gradePointMatcher.group(1).trim();

            gradePoint = Double.parseDouble(
        gradePointMatcher.group(3)
);

            grade = gradePointMatcher.group(4).toUpperCase();

        } else {

            Matcher creditGradeMatcher =
                    CREDIT_GRADE_PATTERN.matcher(content);

            if (!creditGradeMatcher.matches()) {

                System.out.println(
                        "UNPARSED COURSE: "
                        + courseCode + " | " + content
                );

                return false;
            }

            courseName =
                    creditGradeMatcher.group(1).trim();

            grade =
                    creditGradeMatcher.group(3).toUpperCase();

            // No numeric grade point was supplied.
            gradePoint = null;
        }

        courseName = cleanLine(courseName);

        if (courseName.isEmpty()) {
            return false;
        }

        if (gradePoint != null
                && (gradePoint < 0 || gradePoint > 4.0)) {
            return false;
        }

        return addCourse(
                results,
                courseCode,
                courseName,
                gradePoint,
                grade,
                semester
        );
    }

    private boolean addCourse(
            List<AcademicResult> results,
            String courseCode,
            String courseName,
            Double gradePoint,
            String grade,
            int semester) {

        for (AcademicResult existing : results) {

            if (existing.getCourseCode() != null
                    && existing.getCourseCode()
                    .equalsIgnoreCase(courseCode)
                    && existing.getSemester() == semester) {

                System.out.println(
                        "DUPLICATE COURSE SKIPPED: " + courseCode
                );

                return true;
            }
        }

        AcademicResult result = new AcademicResult();

        result.setCourseCode(courseCode);
        result.setCourseName(courseName);
        result.setGrade(grade);
        result.setGradePoint(gradePoint);
        result.setSemester(semester);

        results.add(result);

        System.out.println(
                "PARSED COURSE: "
                + courseCode
                + " | "
                + courseName
                + " | Grade point: "
                + gradePoint
                + " | Grade: "
                + grade
                + " | Semester: "
                + semester
        );

        return true;
    }

    private String cleanLine(String line) {

        if (line == null) {
            return "";
        }

        return line
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    public Double parseFinalCgpa(String text) {

        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        Matcher headingMatcher =
                CGPA_PATTERN.matcher(text);

        if (!headingMatcher.find()) {

            System.out.println("CGPA heading not found.");

            return null;
        }

        String afterHeading =
                text.substring(headingMatcher.end());

        Matcher valueMatcher =
                CGPA_VALUE_PATTERN.matcher(afterHeading);

        if (valueMatcher.find()) {

            double cgpa =
                    Double.parseDouble(valueMatcher.group(1));

            if (cgpa >= 0.0 && cgpa <= 4.0) {

                System.out.println(
                        "Detected final CGPA: " + cgpa
                );

                return cgpa;
            }
        }

        System.out.println(
                "CGPA heading found, but value was not detected."
        );

        return null;
    }
}
