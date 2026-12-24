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
    //=====================================================
    // Return a book and update its available copies.
    //=====================================================

    public boolean returnBook(int issueId) throws SQLException {

        Connection conn = null;

        try {

            // Establish database connection
            conn = DBConnection.getConnection();

            // Disable auto-commit to start a transaction
            conn.setAutoCommit(false);

            // Step 1: Find the issue record and lock it.
            String selectSql =
                    "SELECT book_id, status " +
                            "FROM public.book_issues " +
                            "WHERE issue_id = ? FOR UPDATE";

            int bookId;

            try (PreparedStatement psmt = conn.prepareStatement(selectSql)) {

                psmt.setInt(1, issueId);

                try (ResultSet rs = psmt.executeQuery()) {

                    // Check whether the issue exists.
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    // Check whether the book is already returned.
                    if (!"ISSUED".equals(rs.getString("status"))) {
                        conn.rollback();
                        return false;
                    }

                    bookId = rs.getInt("book_id");
                }
            }

            // Step 2: Update the book issue record.
            String returnSql =
                    "UPDATE public.book_issues " +
                            "SET return_date = CURRENT_DATE, status = 'RETURNED' " +
                            "WHERE issue_id = ?";

            try (PreparedStatement returnStatement = conn.prepareStatement(returnSql)) {

                returnStatement.setInt(1, issueId);

                // Execute UPDATE query.
                int rowsUpdated = returnStatement.executeUpdate();

                // Check whether the issue record was updated.
                if (rowsUpdated == 0) {
                    throw new SQLException("Book return update failed");
                }
            }

            // Step 3: Increase the available book copies.
            String bookSql =
                    "UPDATE public.books " +
                            "SET available_copies = available_copies + 1 " +
                            "WHERE book_id = ? AND available_copies < total_copies";

            try (PreparedStatement bookStatement = conn.prepareStatement(bookSql)) {

                bookStatement.setInt(1, bookId);

                int rowsUpdated = bookStatement.executeUpdate();

                // Rollback if the book stock could not be updated.
                if (rowsUpdated == 0) {
                    throw new SQLException("Book stock update failed");
                }
            }

            // Step 4: Save both database updates.
            conn.commit();

            return true;

        } catch (SQLException e) {

            // Undo database changes if an error occurs.
            if (conn != null) {
                conn.rollback();
            }

            throw e;

        } finally {

            // Close the connection.
            if (conn != null) {
                conn.close();
            }
        }
    }
}
