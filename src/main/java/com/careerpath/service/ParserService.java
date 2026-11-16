package com.careerpath.service;

import com.careerpath.model.AcademicResult;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParserService {
    
    private static final Pattern SEMESTER_PATTERN =
            Pattern.compile(
                    "^(\\d+)PART\\d+.*$",
                    Pattern.CASE_INSENSITIVE
            );

    /*
     * Example:
     * INTRODUCTION TO ALGORITHMCSC121 3.33 3.00 LUB+
     *
     * Course Name   = INTRODUCTION TO ALGORITHM
     * Course Code   = CSC121
     * Grade Point   = 3.33
     * Credit        = 3.00
     * Grade         = B+
     */
    private static final Pattern COURSE_PATTERN =
            Pattern.compile(
                    "^(.*?)([A-Z]{3}\\d{3})\\s+"
                    + "([0-4](?:\\.\\d+)?)\\s+"
                    + "(\\d+(?:\\.\\d+)?)\\s+"
                    + "LU([A-Z][+-]?|L)$"
            );

    /*
     * Special pass/fail course example:
     * STUDY SKILLSUED102 0.00 LUL
     */
    private static final Pattern PASS_FAIL_PATTERN =
            Pattern.compile(
                    "^(.*?)([A-Z]{3}\\d{3})\\s+"
                    + "([0-4](?:\\.\\d+)?)\\s+"
                    + "LU([A-Z][+-]?|L)$"
            );


    public List<AcademicResult> parseAcademicResults(
            String text) {

        List<AcademicResult> results =
                new ArrayList<>();

        if (text == null
                || text.trim().isEmpty()) {

            return results;
        }

        String[] lines =
                text.split("\\R");

        int currentSemester = 0;

        for (String rawLine : lines) {

            String line =
                    rawLine.trim()
                           .replaceAll("\\s+", " ");

            if (line.isEmpty()) {
                continue;
            }

            /*
             * Detect semester
             */
            Matcher semesterMatcher =
                    SEMESTER_PATTERN.matcher(line);

            if (semesterMatcher.matches()) {

                int semester =
                        Integer.parseInt(
                                semesterMatcher.group(1)
                        );

                /*
                 * Ignore PART 99 accumulated section.
                 */
                if (semester != 99) {
                    currentSemester = semester;
                } else {
                    currentSemester = 0;
                }

                continue;
            }

            /*
             * Do not process courses until
             * a valid semester is found.
             */
            if (currentSemester == 0) {
                continue;
            }

            Matcher courseMatcher =
                    COURSE_PATTERN.matcher(line);

            if (courseMatcher.matches()) {

                String courseName =
                        courseMatcher.group(1).trim();

                String courseCode =
                        courseMatcher.group(2).trim();

                double gradePoint =
                        Double.parseDouble(
                                courseMatcher.group(3)
                        );

                String grade =
                        courseMatcher.group(5).trim();

                AcademicResult result =
                        new AcademicResult();

                result.setCourseCode(
                        courseCode
                );

                result.setCourseName(
                        courseName
                );

                result.setGrade(
                        grade
                );

                result.setGradePoint(
                        gradePoint
                );

                result.setSemester(
                        currentSemester
                );

                results.add(result);

                continue;
            }

            /*
             * Handle non-credit/pass-fail subjects
             * such as UED102.
             */
            Matcher passFailMatcher =
                    PASS_FAIL_PATTERN.matcher(line);

            if (passFailMatcher.matches()) {

                String courseName =
                        passFailMatcher.group(1).trim();

                String courseCode =
                        passFailMatcher.group(2).trim();

                double gradePoint =
                        Double.parseDouble(
                                passFailMatcher.group(3)
                        );

                String grade =
                        passFailMatcher.group(4).trim();

                AcademicResult result =
                        new AcademicResult();

                result.setCourseCode(
                        courseCode
                );

                result.setCourseName(
                        courseName
                );

                result.setGrade(
                        grade
                );

                result.setGradePoint(
                        gradePoint
                );

                result.setSemester(
                        currentSemester
                );

                results.add(result);
            }
        }

        return results;
    }


    public Double parseFinalCgpa(
            String text) {

        if (text == null
                || text.trim().isEmpty()) {

            return null;
        }

        String[] lines =
                text.split("\\R");

        for (int i = 0;
             i < lines.length;
             i++) {

            String line =
                    lines[i].trim();

            if (line.equalsIgnoreCase(
                    "FINAL CGPA")) {

                /*
                 * UiTM PDF extraction places
                 * the CGPA a few lines after
                 * the FINAL CGPA label.
                 */
                for (int j = i + 1;
                     j < lines.length
                     && j <= i + 10;
                     j++) {

                    String possibleCgpa =
                            lines[j].trim();

                    if (possibleCgpa.matches(
                            "[0-4]\\.\\d{1,2}")) {

                        return Double.parseDouble(
                                possibleCgpa
                        );
                    }
                }
            }
        }

        return null;
    }
}
