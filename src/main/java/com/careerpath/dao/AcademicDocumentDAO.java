package com.careerpath.dao;

import com.careerpath.model.AcademicDocument;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AcademicDocumentDAO {


    // =====================================================
    // ADD DOCUMENT
    // =====================================================

    public boolean addDocument(
            long accountId,
            String documentType,
            String documentName,
            String filePath) {

        String sql =
                "INSERT INTO ACADEMIC_DOCUMENT " +
                "(USER_ID, DOCUMENT_NAME, DOCUMENT_TYPE, " +
                "FILE_PATH, UPLOAD_DATE) " +
                "VALUES (?, ?, ?, ?, NOW())";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    accountId
            );

            statement.setString(
                    2,
                    documentName
            );

            statement.setString(
                    3,
                    documentType
            );

            statement.setString(
                    4,
                    filePath
            );


            return statement.executeUpdate() > 0;


        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // UPDATE EXISTING DOCUMENT
    // =====================================================

    public boolean updateDocument(
            int documentId,
            long accountId,
            String documentName,
            String filePath) {

        String sql =
                "UPDATE ACADEMIC_DOCUMENT " +
                "SET DOCUMENT_NAME = ?, " +
                "FILE_PATH = ?, " +
                "UPLOAD_DATE = NOW() " +
                "WHERE DOCUMENT_ID = ? " +
                "AND USER_ID = ?";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    documentName
            );

            statement.setString(
                    2,
                    filePath
            );

            statement.setInt(
                    3,
                    documentId
            );

            statement.setLong(
                    4,
                    accountId
            );


            return statement.executeUpdate() > 0;


        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // GET LATEST DOCUMENT BY TYPE
    // =====================================================

    public AcademicDocument getLatestDocumentByType(
            long accountId,
            String documentType) {

        AcademicDocument document = null;


        String sql =
                "SELECT DOCUMENT_ID, USER_ID, " +
                "DOCUMENT_NAME, DOCUMENT_TYPE, " +
                "FILE_PATH " +
                "FROM ACADEMIC_DOCUMENT " +
                "WHERE USER_ID = ? " +
                "AND UPPER(DOCUMENT_TYPE) = UPPER(?) " +
                "ORDER BY UPLOAD_DATE DESC, DOCUMENT_ID DESC " +
                "LIMIT 1";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    accountId
            );

            statement.setString(
                    2,
                    documentType
            );


            try (ResultSet resultSet =
                    statement.executeQuery()) {

                if (resultSet.next()) {

                    document =
                            new AcademicDocument();


                    document.setDocumentId(
                            resultSet.getInt(
                                    "DOCUMENT_ID"
                            )
                    );


                    document.setAccountId(
                            resultSet.getInt(
                                    "USER_ID"
                            )
                    );


                    document.setDocumentName(
                            resultSet.getString(
                                    "DOCUMENT_NAME"
                            )
                    );


                    document.setDocumentType(
                            resultSet.getString(
                                    "DOCUMENT_TYPE"
                            )
                    );


                    document.setFilePath(
                            resultSet.getString(
                                    "FILE_PATH"
                            )
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return document;
    }


    // =====================================================
    // GET DOCUMENT BY DOCUMENT ID + USER ID
    // =====================================================

    public AcademicDocument getDocumentByIdAndAccountId(
            int documentId,
            long accountId) {

        AcademicDocument document = null;


        String sql =
                "SELECT DOCUMENT_ID, USER_ID, " +
                "DOCUMENT_NAME, DOCUMENT_TYPE, " +
                "FILE_PATH " +
                "FROM ACADEMIC_DOCUMENT " +
                "WHERE DOCUMENT_ID = ? " +
                "AND USER_ID = ?";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    documentId
            );

            statement.setLong(
                    2,
                    accountId
            );


            try (ResultSet resultSet =
                    statement.executeQuery()) {

                if (resultSet.next()) {

                    document =
                            new AcademicDocument();


                    document.setDocumentId(
                            resultSet.getInt(
                                    "DOCUMENT_ID"
                            )
                    );


                    document.setAccountId(
                            resultSet.getInt(
                                    "USER_ID"
                            )
                    );


                    document.setDocumentName(
                            resultSet.getString(
                                    "DOCUMENT_NAME"
                            )
                    );


                    document.setDocumentType(
                            resultSet.getString(
                                    "DOCUMENT_TYPE"
                            )
                    );


                    document.setFilePath(
                            resultSet.getString(
                                    "FILE_PATH"
                            )
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return document;
    }
}