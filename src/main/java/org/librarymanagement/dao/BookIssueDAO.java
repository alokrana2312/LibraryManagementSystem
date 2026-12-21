package org.librarymanagement.dao;

import org.librarymanagement.model.BookIssue;
import org.librarymanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
    //=================================================
    // Get all book issue records from the database.
    //=================================================
    public List<BookIssue> getAllBookIssues() throws SQLException{

        List<BookIssue> bookIssues  = new ArrayList<>();

        String sql = "SELECT issue_id, book_id, member_id, issue_date, " +
                "due_date, return_date, status " +
                "FROM public.book_issues ORDER BY issue_id";

        try(Connection conn = DBConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()){

            // Read each book issue record.
            while (rs.next()){
                BookIssue bookIssue = new BookIssue();

                bookIssue.setIssueId(rs.getInt("issue_id"));
                bookIssue.setBookId(rs.getInt("book_id"));
                bookIssue.setMemberId(rs.getInt("member_id"));

                if(rs.getDate("issue_date") != null){
                    bookIssue.setIssueDate(
                            rs.getDate("issue_date").toLocalDate()
                    );
                }

                if(rs.getDate("due_date")!= null){
                    bookIssue.setDueDate(
                            rs.getDate("due_date").toLocalDate()
                    );
                }

                if(rs.getDate("return_date") != null){
                    bookIssue.setReturnDate(
                            rs.getDate("return_date").toLocalDate()
                    );
                }

                bookIssue.setStatus(rs.getString("status"));

                bookIssues.add(bookIssue);
            }
        }
        return bookIssues;
    }
     //=====================================================
    // Get a book issue by its ID from the database.
   //=====================================================
    public BookIssue getBookIssueById(int bookIssueId) throws SQLException {

        String sql = "SELECT issue_id, book_id, member_id, issue_date, " +
                "due_date, return_date, status " +
                "FROM public.book_issues WHERE issue_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psmt = conn.prepareStatement(sql)) {

            // Set the issue ID in the SQL query.
            psmt.setInt(1, bookIssueId);

            try (ResultSet rs = psmt.executeQuery()) {

                // Check if the issue exists.
                if (rs.next()) {

                    BookIssue bookIssue = new BookIssue();

                    bookIssue.setIssueId(rs.getInt("issue_id"));
                    bookIssue.setBookId(rs.getInt("book_id"));
                    bookIssue.setMemberId(rs.getInt("member_id"));

                    if (rs.getDate("issue_date") != null) {
                        bookIssue.setIssueDate(
                                rs.getDate("issue_date").toLocalDate()
                        );
                    }

                    if (rs.getDate("due_date") != null) {
                        bookIssue.setDueDate(
                                rs.getDate("due_date").toLocalDate()
                        );
                    }

                    if (rs.getDate("return_date") != null) {
                        bookIssue.setReturnDate(
                                rs.getDate("return_date").toLocalDate()
                        );
                    }

                    bookIssue.setStatus(rs.getString("status"));

                    return bookIssue;
                }
            }
        }

        // Return null if the book issue does not exist.
        return null;
    }

}
