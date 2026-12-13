package com.careerpath.service;

import com.careerpath.dao.CareerReportDAO;
import com.careerpath.model.Career;
import com.careerpath.model.CareerReport;
import com.careerpath.model.Student;
import com.careerpath.service.CareerRuleScoringService.RuleOutcome;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashSet;

/**
 * Generates individual and combined career reports from an existing
 * RankingResult. It deliberately does not recalculate recommendation scores.
 *
 * Store report files outside the deployed web application directory.
 */
public class CareerReportService {

    private final CareerReportDAO reportDAO = new CareerReportDAO();

    /**
     * Generates one individual PDF per evaluated career and one combined PDF.
     * The caller must pass the RUN_ID associated with the same recommendation
     * snapshot represented by rankingResult.
     *
     * @return metadata records successfully saved to the database
     */
    public List<CareerReport> generateAllReports(
            Student student,
            CareerRankingService.RankingResult rankingResult,
            long runId,
            Path reportStorageDirectory) throws Exception {

        if (student == null || student.getAccountId() <= 0) {
            throw new IllegalArgumentException("A valid student is required.");
        }
        if (rankingResult == null || !rankingResult.isRankingReady()) {
            throw new IllegalArgumentException(
                    "Career reports require a complete career ranking.");
        }
        if (runId <= 0) {
            throw new IllegalArgumentException("A valid recommendation RUN_ID is required.");
        }
        if (reportStorageDirectory == null) {
            throw new IllegalArgumentException("Report storage directory is required.");
        }

        Files.createDirectories(reportStorageDirectory);
        List<CareerReport> savedReports = new ArrayList<>();
        Map<Long, ScoreReport> scores = rankingResult.getScoresByCareerId();
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        for (Career career : rankingResult.getOrderedCareers()) {
            long careerId = (long) career.getCareerId();
            ScoreReport score = scores.get(careerId);
            if (score == null) {
                continue;
            }

            String safeCareer = safeFilePart(career.getCareerName());
            String fileName = "Career_Report_" + safeCareer + "_" + stamp + ".pdf";
            Path file = reportStorageDirectory.resolve(fileName).normalize();
            ensureInsideDirectory(file, reportStorageDirectory);

            writePdf(file, student, rankingResult, List.of(career), true);

            CareerReport metadata = metadata(student.getAccountId(), runId,
                    "INDIVIDUAL", careerId, file, fileName);
            if (!reportDAO.saveReport(metadata)) {
                Files.deleteIfExists(file);
                throw new IOException("PDF was created but its report record could not be saved: " + fileName);
            }
            savedReports.add(metadata);
        }

        String combinedName = "Career_Report_All_Careers_" + stamp + ".pdf";
        Path combinedFile = reportStorageDirectory.resolve(combinedName).normalize();
        ensureInsideDirectory(combinedFile, reportStorageDirectory);
        writePdf(combinedFile, student, rankingResult,
                rankingResult.getOrderedCareers(), false);

        CareerReport combinedMetadata = metadata(student.getAccountId(), runId,
                "COMBINED", null, combinedFile, combinedName);
        if (!reportDAO.saveReport(combinedMetadata)) {
            Files.deleteIfExists(combinedFile);
            throw new IOException("Combined PDF was created but its report record could not be saved.");
        }
        savedReports.add(combinedMetadata);

        return savedReports;
    }


    /**
     * Generates individual PDFs only for selected careers, and optionally
     * one combined PDF containing exactly those selected careers.
     */
    public List<CareerReport> generateSelectedReports(
            Student student,
            CareerRankingService.RankingResult rankingResult,
            long runId,
            Path reportStorageDirectory,
            List<Long> selectedCareerIds,
            boolean includeCombined) throws Exception {

        if (student == null || student.getAccountId() <= 0) {
            throw new IllegalArgumentException("A valid student is required.");
        }
        if (rankingResult == null || !rankingResult.isRankingReady()) {
            throw new IllegalArgumentException("Career reports require a complete career ranking.");
        }
        if (runId <= 0 || reportStorageDirectory == null
                || selectedCareerIds == null || selectedCareerIds.isEmpty()) {
            throw new IllegalArgumentException("A valid run, storage directory and career selection are required.");
        }

        Files.createDirectories(reportStorageDirectory);
        Map<Long, ScoreReport> scores = rankingResult.getScoresByCareerId();
        List<Career> selectedCareers = new ArrayList<>();
        for (Career career : rankingResult.getOrderedCareers()) {
            if (selectedCareerIds.contains((long) career.getCareerId()) && scores.containsKey((long) career.getCareerId())) {
                selectedCareers.add(career);
            }
        }
        if (selectedCareers.isEmpty() || selectedCareers.size() != new HashSet<>(selectedCareerIds).size()) {
            throw new IllegalArgumentException("The selected careers are not all available in the current ranking.");
        }

        List<CareerReport> savedReports = new ArrayList<>();
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        for (Career career : selectedCareers) {
            long careerId = (long) career.getCareerId();
            String fileName = "Career_Report_" + safeFilePart(career.getCareerName()) + "_" + stamp + ".pdf";
            Path file = reportStorageDirectory.resolve(fileName).normalize();
            ensureInsideDirectory(file, reportStorageDirectory);
            writePdf(file, student, rankingResult, List.of(career), true);

            CareerReport metadata = metadata(student.getAccountId(), runId, "INDIVIDUAL",
                    careerId, file, fileName);
            if (!reportDAO.saveReport(metadata)) {
                Files.deleteIfExists(file);
                throw new IOException("PDF was created but its report record could not be saved: " + fileName);
            }
            savedReports.add(metadata);
        }

        if (includeCombined) {
            String fileName = "Career_Report_Selected_Careers_" + stamp + ".pdf";
            Path file = reportStorageDirectory.resolve(fileName).normalize();
            ensureInsideDirectory(file, reportStorageDirectory);
            writePdf(file, student, rankingResult, selectedCareers, false);
            CareerReport metadata = metadata(student.getAccountId(), runId, "COMBINED",
                    null, file, fileName);
            if (!reportDAO.saveReport(metadata)) {
                Files.deleteIfExists(file);
                throw new IOException("Combined PDF was created but its report record could not be saved.");
            }
            savedReports.add(metadata);
        }
        return savedReports;
    }

    private CareerReport metadata(long userId, long runId, String type,
                                  Long careerId, Path file, String originalName) {
        CareerReport report = new CareerReport();
        report.setUserId(userId);
        report.setRunId(runId);
        report.setReportType(type);
        report.setCareerId(careerId);
        report.setFilePath(file.toAbsolutePath().toString());
        report.setOriginalFileName(originalName);
        return report;
    }

    private void writePdf(Path file, Student student,
                          CareerRankingService.RankingResult ranking,
                          List<Career> careers, boolean individual) throws Exception {
        Document document = new Document(PageSize.A4, 48, 48, 48, 48);
        try (OutputStream out = Files.newOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();

            Font title = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font heading = new Font(Font.HELVETICA, 13, Font.BOLD);
            Font body = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font small = new Font(Font.HELVETICA, 9, Font.NORMAL);

            document.add(new Paragraph("STUDENT CAREER REPORT", title));
            document.add(new Paragraph("Generated: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")), small));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Student Information", heading));
            addLine(document, "Name: " + value(student.getFullName()), body);
            addLine(document, "Matric Number: " + value(student.getMatricNo()), body);
            addLine(document, "Programme: " + value(student.getProgramme()), body);
            addLine(document, "CGPA: " + (student.getCgpa() == null ? "Not available" : student.getCgpa()), body);
            document.add(Chunk.NEWLINE);

            if (!individual) {
                document.add(new Paragraph("Career Recommendation Overview", heading));
                for (Career career : ranking.getOrderedCareers()) {
                    ScoreReport score = ranking.getScoresByCareerId().get((long) career.getCareerId());
                    Integer rank = ranking.getRanksByCareerId().get((long) career.getCareerId());
                    if (score != null) {
                        String percent = score.getSuitabilityPercent() == null
                                ? "Incomplete" : String.format("%.2f%%", score.getSuitabilityPercent());
                        addLine(document, (rank == null ? "-" : "#" + rank) + " "
                                + career.getCareerName() + " — " + percent, body);
                    }
                }
                document.add(Chunk.NEWLINE);
            }

            for (int i = 0; i < careers.size(); i++) {
                Career career = careers.get(i);
                ScoreReport score = ranking.getScoresByCareerId().get((long) career.getCareerId());
                if (score == null) continue;

                if (i > 0) document.newPage();
                document.add(new Paragraph("Career Analysis: " + career.getCareerName(), heading));
                Integer rank = ranking.getRanksByCareerId().get((long) career.getCareerId());
                addLine(document, "Ranking: " + (rank == null ? "Not ranked" : rank), body);
                addLine(document, "Suitability: " + (score.getSuitabilityPercent() == null
                        ? "Not available" : String.format("%.2f%%", score.getSuitabilityPercent())), body);
                addLine(document, "Evaluation status: " + (score.isComplete() ? "Complete" : "Incomplete"), body);
                addLine(document, "Evaluated requirements: " + score.getEvaluatedRuleCount(), body);
                document.add(Chunk.NEWLINE);

                document.add(new Paragraph("Requirement Analysis", heading));
                if (score.getRuleOutcomes().isEmpty()) {
                    addLine(document, "No requirement outcomes are available.", body);
                } else {
                    for (RuleOutcome outcome : score.getRuleOutcomes()) {
                        addLine(document, outcome.getRequirementType() + " — "
                                + outcome.getRequirementName() + ": " + outcome.getStatus()
                                + " (Contribution: " + String.format("%.2f%%", outcome.getContributionPercent())
                                + ")", body);
                    }
                }

                if (!score.getMissingInputs().isEmpty()) {
                    document.add(Chunk.NEWLINE);
                    document.add(new Paragraph("Missing Information / Areas to Address", heading));
                    for (String missing : score.getMissingInputs()) {
                        addLine(document, "• " + missing, body);
                    }
                }
            }

            document.close();
        } catch (Exception ex) {
            Files.deleteIfExists(file);
            throw ex;
        }
    }

    private void addLine(Document document, String text, Font font) throws DocumentException {
        document.add(new Paragraph(text, font));
    }

    private String value(String value) {
        return value == null || value.isBlank() ? "Not available" : value;
    }

    private String safeFilePart(String input) {
        return input == null ? "Career" : input.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private void ensureInsideDirectory(Path file, Path directory) throws IOException {
        Path base = directory.toAbsolutePath().normalize();
        if (!file.toAbsolutePath().normalize().startsWith(base)) {
            throw new IOException("Invalid report file path.");
        }
    }
}
