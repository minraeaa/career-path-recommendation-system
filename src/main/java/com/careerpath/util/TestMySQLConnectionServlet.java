
package com.careerpath.util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/test-mysql")
public class TestMySQLConnectionServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        try (Connection connection =
                DBConnection.getConnection()) {

            if (connection != null &&
                    connection.isValid(5)) {

                response.getWriter().println(
                    "MySQL Connection Successful!"
                );

                response.getWriter().println(
                    "Database: " +
                    connection.getCatalog()
                );

            } else {

                response.getWriter().println(
                    "MySQL Connection Failed!"
                );
            }

        } catch (SQLException e) {

    System.err.println("===== MYSQL CONNECTION ERROR =====");
    System.err.println("Message: " + e.getMessage());
    System.err.println("SQLState: " + e.getSQLState());
    System.err.println("Error Code: " + e.getErrorCode());

    e.printStackTrace();

    response.setStatus(
        HttpServletResponse.SC_INTERNAL_SERVER_ERROR
    );

    response.getWriter().println(
        "MySQL Connection Failed. Check Tomcat logs."
    );
}

    }
}
