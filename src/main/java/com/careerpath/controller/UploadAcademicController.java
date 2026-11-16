package com.careerpath.controller;

import com.careerpath.dao.AcademicDocumentDAO;
import com.careerpath.dao.AcademicResultDAO;
import com.careerpath.dao.UserDAO;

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

public class UploadAcademicController
        extends HttpServlet {

    private static final long serialVersionUID = 1L;


    // =====================================================
    // DISPLAY UPLOAD PAGE
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);


        // =========================================
        // CHECK LOGIN
        // =========================================

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        // =========================================
        // CHECK ROLE
        // =========================================

        String userRole =
                (String) session.getAttribute(
                        "userRole"
                );


        if (!"student".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student access only."
            );

            return;
        }


        int userId =
                (Integer) session.getAttribute(
                        "userId"
                );


        // =========================================
        // LOAD EXISTING DOCUMENTS
        // =========================================

        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();


        AcademicDocument transcript =
                documentDAO.getLatestDocumentByType(
                        userId,
                        "TRANSCRIPT"
                );


        AcademicDocument resume =
                documentDAO.getLatestDocumentByType(
                        userId,
                        "RESUME"
                );


        request.setAttribute(
                "transcriptDocument",
                transcript
        );


        request.setAttribute(
                "resumeDocument",
                resume
        );


        request.getRequestDispatcher(
                "/student/uploadAcademic.jsp"
        ).forward(
                request,
                response
        );
    }


    // =====================================================
    // UPLOAD TRANSCRIPT
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {


        HttpSession session =
                request.getSession(false);


        // =========================================
        // CHECK LOGIN
        // =========================================

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        // =========================================
        // CHECK ROLE
        // =========================================

        String userRole =
                (String) session.getAttribute(
                        "userRole"
                );


        if (!"student".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student access only."
            );

            return;
        }


        int userId =
                (Integer) session.getAttribute(
                        "userId"
                );


        // =========================================
        // GET UPLOADED FILE
        // =========================================

        Part filePart =
                request.getPart(
                        "transcript"
                );


        if (filePart == null
                || filePart.getSize() == 0) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=nofile"
            );

            return;
        }


        String originalFileName =
                filePart.getSubmittedFileName();


        // =========================================
        // VALIDATE PDF
        // =========================================

        if (originalFileName == null
                || !originalFileName
                        .toLowerCase()
                        .endsWith(".pdf")) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=type"
            );

            return;
        }


        // =========================================
        // CREATE UPLOAD FOLDER
        // =========================================

        String baseUploadPath =
                System.getProperty("user.home")
                + File.separator
                + "career-path-uploads";


        String userFolderPath =
                baseUploadPath
                + File.separator
                + userId;


        File userFolder =
                new File(
                        userFolderPath
                );


        if (!userFolder.exists()) {

            boolean created =
                    userFolder.mkdirs();

            if (!created
                    && !userFolder.exists()) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/uploadAcademic?error=folder"
                );

                return;
            }
        }


        // =========================================
        // GENERATE SAFE FILE NAME
        // =========================================

        String storedFileName =
                "transcript_"
                + userId
                + "_"
                + System.currentTimeMillis()
                + ".pdf";


        String filePath =
                userFolderPath
                + File.separator
                + storedFileName;


        // Save physical file
        filePart.write(
                filePath
        );


        // =========================================
        // SAVE DOCUMENT INFORMATION
        // =========================================

        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();


        AcademicDocument existingTranscript =
                documentDAO
                        .getLatestDocumentByType(
                                userId,
                                "TRANSCRIPT"
                        );


        boolean documentSaved;


        if (existingTranscript == null) {

            // First upload
            documentSaved =
                    documentDAO.addDocument(
                            userId,
                            "TRANSCRIPT",
                            originalFileName,
                            filePath
                    );

        } else {

            // Replace existing transcript
            documentSaved =
                    documentDAO.updateDocument(
                            existingTranscript
                                    .getDocumentId(),
                            userId,
                            originalFileName,
                            filePath
                    );


            // Delete previous physical file
            if (documentSaved) {

                File oldFile =
                        new File(
                                existingTranscript
                                        .getFilePath()
                        );


                if (oldFile.exists()
                        && !oldFile
                                .getAbsolutePath()
                                .equals(
                                    new File(filePath)
                                    .getAbsolutePath()
                                )) {

                    oldFile.delete();
                }
            }
        }


        // =========================================
        // DATABASE SAVE FAILED
        // =========================================

        if (!documentSaved) {

            File uploadedFile =
                    new File(
                            filePath
                    );

            if (uploadedFile.exists()) {
                uploadedFile.delete();
            }


            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic?error=database"
            );

            return;
        }


        // =========================================
        // EXTRACT TRANSCRIPT
        // =========================================

        try {

            ExtractionService extractionService =
                    new ExtractionService();


            String extractedText =
                    extractionService.extractText(
                            filePath
                    );


            ParserService parserService =
                    new ParserService();


            Double finalCgpa =
                    parserService.parseFinalCgpa(
                            extractedText
                    );


            List<AcademicResult> parsedResults =
                    parserService
                            .parseAcademicResults(
                                    extractedText
                            );


            // =====================================
            // SAVE EXTRACTED ACADEMIC INFORMATION
            // =====================================

            if (finalCgpa != null
                    && parsedResults != null
                    && !parsedResults.isEmpty()) {


                AcademicResultDAO academicResultDAO =
                        new AcademicResultDAO();


                UserDAO userDAO =
                        new UserDAO();


                // Save course results
                boolean resultsSaved =
                        academicResultDAO
                                .replaceAcademicResults(
                                        userId,
                                        parsedResults
                                );


                // CGPA belongs to USER_ACCOUNT
                boolean cgpaSaved =
                        userDAO.updateCgpa(
                                userId,
                                finalCgpa
                        );


                System.out.println(
                        "Academic results saved = "
                        + resultsSaved
                );


                System.out.println(
                        "CGPA saved = "
                        + cgpaSaved
                );


            } else {

                System.out.println(
                        "Transcript parsing did not "
                        + "produce complete academic data."
                );
            }


        } catch (Exception e) {

            /*
             * Document has already been uploaded.
             * Extraction failure should not remove
             * the uploaded transcript.
             */

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/uploadAcademic"
                    + "?upload=success"
                    + "&parse=failed"
            );

            return;
        }


        // =========================================
        // SUCCESS
        // =========================================

        response.sendRedirect(
                request.getContextPath()
                + "/student/uploadAcademic?upload=success"
        );
    }
}