
package com.careerpath.controller;

import com.careerpath.dao.AcademicDocumentDAO;
import com.careerpath.dao.AcademicResultDAO;
import com.careerpath.dao.StudentDAO;

import com.careerpath.model.AcademicDocument;
import com.careerpath.model.AcademicResult;

import com.careerpath.service.ExtractionService;
import com.careerpath.service.ParserService;

import java.io.File;
import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/student/uploadAcademic")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class UploadAcademicController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // =====================================================
    // CHECK STUDENT / GRADUATE SESSION
    // =====================================================

    private Long getAccountId(HttpSession session) {

        if (session == null) {
            return null;
        }

        Object accountIdObj = session.getAttribute("accountId");

        if (!(accountIdObj instanceof Number)) {
            return null;
        }

        String userRole = (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(userRole)
                && !"graduate".equalsIgnoreCase(userRole)) {
            return null;
        }

        return ((Number) accountIdObj).longValue();
    }

    // =====================================================
    // DISPLAY UPLOAD PAGE
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        Long accountId = getAccountId(session);

        if (accountId == null) {

            if (session == null
                    || session.getAttribute("accountId") == null) {

                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );

            } else {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Student or graduate access only."
                );
            }

            return;
        }

        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();

        AcademicDocument transcript =
                documentDAO.getLatestDocumentByType(
                        accountId,
                        "TRANSCRIPT"
                );

        AcademicDocument resume =
                documentDAO.getLatestDocumentByType(
                        accountId,
                        "RESUME"
                );

        request.setAttribute("transcriptDocument", transcript);
        request.setAttribute("resumeDocument", resume);

        request.getRequestDispatcher(
                "/student/uploadAcademic.jsp"
        ).forward(request, response);
    }

    // =====================================================
    // UPLOAD TRANSCRIPT
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        Long accountId = getAccountId(session);

        if (accountId == null) {

            if (session == null
                    || session.getAttribute("accountId") == null) {

                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );

            } else {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Student or graduate access only."
                );
            }

            return;
        }

        System.out.println("========== TRANSCRIPT UPLOAD ==========");
        System.out.println("Session: " + session.getId());
        System.out.println("Account ID: " + accountId);
        System.out.println("Role: " + session.getAttribute("userRole"));

        // ---------------------------------------------
        // GET UPLOADED FILE
        // ---------------------------------------------

        Part filePart = request.getPart("transcript");

        if (filePart == null || filePart.getSize() == 0) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=nofile"
            );
            return;
        }

        String originalFileName =
                filePart.getSubmittedFileName();

        // ---------------------------------------------
        // VALIDATE PDF
        // ---------------------------------------------

        if (originalFileName == null
                || !originalFileName.toLowerCase().endsWith(".pdf")) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=type"
            );
            return;
        }

        // ---------------------------------------------
        // CREATE UPLOAD FOLDER
        // ---------------------------------------------

        String baseUploadPath =
                System.getProperty("user.home")
                + File.separator
                + "career-path-uploads";

        String userFolderPath =
                baseUploadPath
                + File.separator
                + accountId;

        File userFolder = new File(userFolderPath);

        if (!userFolder.exists()) {

            boolean created = userFolder.mkdirs();

            if (!created && !userFolder.exists()) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/uploadAcademic?error=folder"
                );
                return;
            }
        }

        // ---------------------------------------------
        // GENERATE SAFE FILE NAME
        // ---------------------------------------------

        String storedFileName =
                "transcript_"
                + accountId
                + "_"
                + System.currentTimeMillis()
                + ".pdf";

        String filePath =
                userFolderPath
                + File.separator
                + storedFileName;

        // ---------------------------------------------
        // SAVE PHYSICAL FILE
        // ---------------------------------------------

        filePart.write(filePath);

        // ---------------------------------------------
        // SAVE DOCUMENT INFORMATION
        // ---------------------------------------------

        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();

        AcademicDocument existingTranscript =
                documentDAO.getLatestDocumentByType(
                        accountId,
                        "TRANSCRIPT"
                );

        boolean documentSaved;

        if (existingTranscript == null) {

            documentSaved = documentDAO.addDocument(
                    accountId,
                    "TRANSCRIPT",
                    originalFileName,
                    filePath
            );

        } else {

            documentSaved = documentDAO.updateDocument(
                    existingTranscript.getDocumentId(),
                    accountId,
                    originalFileName,
                    filePath
            );

            // Delete previous physical file only after successful update.

            if (documentSaved) {

                File oldFile = new File(
                        existingTranscript.getFilePath()
                );

                if (oldFile.exists()
                        && !oldFile.getAbsolutePath().equals(
                                new File(filePath).getAbsolutePath()
                        )) {

                    oldFile.delete();
                }
            }
        }

        // ---------------------------------------------
        // HANDLE DATABASE SAVE FAILURE
        // ---------------------------------------------

        if (!documentSaved) {

            File uploadedFile = new File(filePath);

            if (uploadedFile.exists()) {
                uploadedFile.delete();
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=database"
            );
            return;
        }

        // ---------------------------------------------
        // EXTRACT AND PARSE TRANSCRIPT
        // ---------------------------------------------

        try {

            ExtractionService extractionService =
                    new ExtractionService();

            String extractedText =
                    extractionService.extractText(filePath);

            System.out.println(
                    "========== EXTRACTED TRANSCRIPT TEXT =========="
            );

            System.out.println(extractedText);

            System.out.println(
                    "========== END EXTRACTED TEXT =========="
            );

            System.out.println(
                    "Extracted text length: "
                    + (extractedText == null
                    ? 0 : extractedText.length())
            );

            // -----------------------------------------
            // PARSE ACADEMIC INFORMATION
            // -----------------------------------------

            ParserService parserService =
                    new ParserService();

            Double finalCgpa =
                    parserService.parseFinalCgpa(extractedText);

            List<AcademicResult> parsedResults =
                    parserService.parseAcademicResults(extractedText);

            // -----------------------------------------
            // SAVE COURSE RESULTS INDEPENDENTLY
            // -----------------------------------------

            boolean resultsSaved = false;

            if (parsedResults != null && !parsedResults.isEmpty()) {

                AcademicResultDAO academicResultDAO =
                        new AcademicResultDAO();

                resultsSaved =
                        academicResultDAO.replaceAcademicResults(
                                accountId,
                                parsedResults
                        );

                System.out.println(
                        "Parsed course count: " + parsedResults.size()
                );

                System.out.println(
                        "Academic results saved: " + resultsSaved
                );

            } else {

                System.out.println(
                        "No academic results detected from transcript."
                );
            }

            // -----------------------------------------
            // SAVE CGPA INDEPENDENTLY
            // -----------------------------------------

            boolean cgpaSaved = false;

            if (finalCgpa != null) {

                StudentDAO studentDAO =
                        new StudentDAO();

                cgpaSaved = studentDAO.updateCgpa(
                        accountId,
                        finalCgpa
                );

                System.out.println(
                        "Detected CGPA: " + finalCgpa
                );

                System.out.println(
                        "CGPA saved: " + cgpaSaved
                );

            } else {

                System.out.println(
                        "Final CGPA was not detected."
                );
            }

            // -----------------------------------------
            // PARSING SUMMARY
            // -----------------------------------------

            System.out.println(
                    "========== PARSING SUMMARY =========="
            );

            System.out.println(
                    "Extracted text length: "
                    + (extractedText == null
                    ? 0 : extractedText.length())
            );

            System.out.println(
                    "Parsed course count: "
                    + (parsedResults == null
                    ? 0 : parsedResults.size())
            );

            System.out.println("Final CGPA: " + finalCgpa);
            System.out.println("Results saved: " + resultsSaved);
            System.out.println("CGPA saved: " + cgpaSaved);

            System.out.println(
                    "====================================="
            );

        } catch (Exception e) {

            // The document is already uploaded.
            // Keep it even if extraction or parsing fails.

            System.err.println(
                    "Transcript extraction or parsing failed."
            );

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic"
                    + "?upload=success&parse=failed"
            );

            return;
        }

        // ---------------------------------------------
        // SUCCESS
        // ---------------------------------------------

        response.sendRedirect(
                request.getContextPath()
                + "/student/uploadAcademic?upload=success"
        );
    }
}
