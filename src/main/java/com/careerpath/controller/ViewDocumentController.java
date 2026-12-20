package com.careerpath.controller;

import com.careerpath.dao.AcademicDocumentDAO;
import com.careerpath.model.AcademicDocument;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/student/viewDocument")
public class ViewDocumentController
        extends HttpServlet {

    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {


        // =========================================
        // CHECK SESSION
        // =========================================

        HttpSession session =
                request.getSession(false);


        if (session == null
                || session.getAttribute("accountId") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        // =========================================
        // CHECK ROLE
        // =========================================

       String userRole = (String) session.getAttribute("userRole");

if (!"student".equalsIgnoreCase(userRole)
        && !"graduate".equalsIgnoreCase(userRole)) {
    response.sendError(HttpServletResponse.SC_FORBIDDEN);
    return;
}

        Object accountIdObj = session.getAttribute("accountId");

if (!(accountIdObj instanceof Number)) {
    response.sendRedirect(
            request.getContextPath() + "/login.jsp"
    );
    return;
}

long accountId = ((Number) accountIdObj).longValue();


        // =========================================
        // GET DOCUMENT ID
        // =========================================

        String documentIdParameter =
                request.getParameter(
                        "id"
                );


        if (documentIdParameter == null
                || documentIdParameter
                        .trim()
                        .isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Document ID is required."
            );

            return;
        }


        int documentId;


        try {

            documentId =
                    Integer.parseInt(
                            documentIdParameter
                    );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid document ID."
            );

            return;
        }


        // =========================================
        // LOAD DOCUMENT
        // =========================================

        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();


        AcademicDocument document =
                documentDAO
                        .getDocumentByIdAndAccountId(
                                documentId,
                                accountId
                        );

        if (document == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Document not found."
            );

            return;
        }


        // =========================================
        // CHECK PHYSICAL FILE
        // =========================================

        File file =
                new File(
                        document.getFilePath()
                );


        if (!file.exists()
                || !file.isFile()) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Uploaded file could not be found."
            );

            return;
        }


        // =========================================
        // DISPLAY PDF
        // =========================================

        response.setContentType(
                "application/pdf"
        );


        String safeFileName =
                document.getDocumentName()
                        .replace("\"", "");


        response.setHeader(
                "Content-Disposition",
                "inline; filename=\""
                + safeFileName
                + "\""
        );


        response.setContentLengthLong(
                file.length()
        );


        // =========================================
        // SEND FILE
        // =========================================

        try (
            FileInputStream inputStream =
                    new FileInputStream(
                            file
                    );

            OutputStream outputStream =
                    response.getOutputStream()
        ) {

            byte[] buffer =
                    new byte[8192];


            int bytesRead;


            while ((bytesRead =
                    inputStream.read(buffer)) != -1) {

                outputStream.write(
                        buffer,
                        0,
                        bytesRead
                );
            }
        }
    }
}