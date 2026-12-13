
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
    // DISPLAY UPLOAD PAGE
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // CHECK LOGIN

        if (session == null
                || session.getAttribute("accountId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // ALLOW STUDENT AND GRADUATE

        String userRole =
                (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(userRole)
                && !"graduate".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student or graduate access only."
            );
            return;
        }

        long accountId = ((Number) session.getAttribute("accountId")).longValue();

        // LOAD EXISTING DOCUMENTS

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

        // CHECK LOGIN

        if (session == null
                || session.getAttribute("accountId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        System.out.println("UPLOAD SESSION: " + session.getId());
        System.out.println("UPLOAD ACCOUNT ID: " + session.getAttribute("accountId"));
        System.out.println("UPLOAD ROLE: " + session.getAttribute("userRole"));

        // ALLOW STUDENT AND GRADUATE

        String userRole =
                (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(userRole)
                && !"graduate".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student or graduate access only."
            );
            return;
        }

        long accountId = ((Number) session.getAttribute("accountId")).longValue();

        // GET UPLOADED FILE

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

        // VALIDATE PDF

        if (originalFileName == null
                || !originalFileName.toLowerCase().endsWith(".pdf")) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=type"
            );
            return;
        }

        // CREATE UPLOAD FOLDER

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

        // GENERATE SAFE FILE NAME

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

        // SAVE PHYSICAL FILE

        filePart.write(filePath);

        // SAVE DOCUMENT INFORMATION

        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();

        AcademicDocument existingTranscript =
                documentDAO.getLatestDocumentByType(
                        accountId,
                        "TRANSCRIPT"
                );

        boolean documentSaved;

        if (existingTranscript == null) {

            // FIRST UPLOAD

            documentSaved = documentDAO.addDocument(
                    accountId,
                    "TRANSCRIPT",
                    originalFileName,
                    filePath
            );

        } else {

            // REPLACE EXISTING TRANSCRIPT

            documentSaved = documentDAO.updateDocument(
                    existingTranscript.getDocumentId(),
                    accountId,
                    originalFileName,
                    filePath
            );

            // DELETE PREVIOUS PHYSICAL FILE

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

        // DATABASE SAVE FAILED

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

        // EXTRACT TRANSCRIPT

        try {

            ExtractionService extractionService =
                    new ExtractionService();

            String extractedText =
                    extractionService.extractText(filePath);

            ParserService parserService =
                    new ParserService();

            Double finalCgpa =
                    parserService.parseFinalCgpa(extractedText);

            List<AcademicResult> parsedResults =
                    parserService.parseAcademicResults(extractedText);

            // SAVE EXTRACTED ACADEMIC INFORMATION

            if (finalCgpa != null
                    && parsedResults != null
                    && !parsedResults.isEmpty()) {

                AcademicResultDAO academicResultDAO =
                        new AcademicResultDAO();

                StudentDAO studentDAO =
                        new StudentDAO();

                // Save course results

                boolean resultsSaved =
                        academicResultDAO.replaceAcademicResults(
                                accountId,
                                parsedResults
                        );

                // CGPA belongs to the shared STUDENT table.

                boolean cgpaSaved =
                        studentDAO.updateCgpa(
                                accountId,
                                finalCgpa
                        );

                System.out.println(
                        "Academic results saved = " + resultsSaved
                );

                System.out.println(
                        "CGPA saved = " + cgpaSaved
                );

            } else {

                System.out.println(
                        "Transcript parsing did not produce complete academic data."
                );
            }

        } catch (Exception e) {

            // Document has already been uploaded.
            // Extraction failure should not remove the uploaded transcript.

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic"
                    + "?upload=success&parse=failed"
            );
            return;
        }

        // SUCCESS

        response.sendRedirect(
                request.getContextPath()
                + "/student/uploadAcademic?upload=success"
        );
    }
}
