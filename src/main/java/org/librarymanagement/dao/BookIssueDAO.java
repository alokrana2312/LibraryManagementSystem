package org.librarymanagement.dao;

import org.librarymanagement.model.BookIssue;
import org.librarymanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BookIssueDAO {

    // SQL query to insert a new book issue
    private static final String INSERT_BOOK_ISSUE =
            "INSERT INTO public.book_issues " +
                    "(book_id, member_id, due_date) " +
                    "VALUES (?, ?, ?) RETURNING issue_id";

    // insert new bookissue into the database
    public int addBookIssue(BookIssue bookIssue) throws SQLException{

        // Establish database connection
        try(Connection connection = DBConnection.getConnection();
            // Prepare SQL query
            PreparedStatement statement = connection.prepareStatement(INSERT_BOOK_ISSUE)){

            // Set value in the SQL query
            statement.setInt(1,bookIssue.getBookId());
            statement.setInt(2,bookIssue.getMemberId());
            statement.setDate(3,java.sql.Date.valueOf(bookIssue.getDueDate()));

            // Execute INSERT query and get generated ID
            try(ResultSet resultSet = statement.executeQuery()){

                if(resultSet.next()){
                    // GET generated member id
                    int generatedId = resultSet.getInt("issue_id");

                    // Set Genereated ID into Member Objecdt
                    bookIssue.setIssueId(generatedId);

                    return  generatedId;
                }
            }

        }
        throw new SQLException("Book issue insertion failed!");
    }
}
