package org.librarymanagement.dao;

import org.librarymanagement.model.Book;
import org.librarymanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BookDAO {

    // SQL query to insert a new book
    private static final String INSERT_BOOk =
            "INSERT INTO public.books(title,author,total_copies,available_copies)"+
                    "VALUES(?,?,?,?) RETURNING book_id";

    // Insert a new book into the database

    public int addBook(Book book) throws SQLException{

        // Establish database connection
        try(Connection conn = DBConnection.getConnection();

            //Prepare sql query
            PreparedStatement pst = conn.prepareStatement(INSERT_BOOk)){

            // Set values in the SQL query
            pst.setString(1,book.getTitle());
            pst.setString(2,book.getAuthor());
            pst.setInt( 3,book.getTotalCopies());
            pst.setInt(4,book.getAvailableCopies());

            // Execute Insert query and get generated id
            try(ResultSet rs = pst.executeQuery()){
                if(rs.next()){

                    // Get auto-generated book ID
                    int generatedId = rs.getInt("book_id");

                    // Set generated ID into book object
                    book.setBookId(generatedId);

                    return generatedId;
                }
            }
            throw new SQLException("Book insertion failed!");
        }
    }
}
