package org.librarymanagement.dao;

import org.librarymanagement.model.Book;
import org.librarymanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
 //===========================================//
// Update an existing book in the database   //
//===========================================//
    public boolean updateBook(Book book) throws SQLException{

        // SQL query to update book details
        String sql = "UPDATE public.books " +
                "SET title = ?, author = ?, " +
                "total_copies = ?, available_copies = ? " +
                "WHERE book_id = ?";

        // Establish database connection...
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement pmst = conn.prepareStatement(sql)){

            // Set update book details
            pmst.setString(1, book.getTitle());
            pmst.setString(2, book.getAuthor());
            pmst.setInt(3, book.getTotalCopies());
            pmst.setInt(4, book.getAvailableCopies());
            pmst.setInt(5, book.getBookId());

            // Execute Update query
            int rowsUpdated = pmst.executeUpdate();

            // Return true if a book was updated
            return rowsUpdated > 0;
        }
    }
    //==========================================
    // Get all books from the database
    //==========================================
    public List<Book> getAllBooks() throws SQLException{

        // SQL query to retrieve all books
        String sql = "SELECT book_id, title, author, " +
                "total_copies, available_copies " +
                "FROM public.books ORDER BY book_id";

        // Create a list to store books
        List<Book> books = new ArrayList<>();

        // Establish database connection
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()){

            // Read each row from the result
            while(rs.next()){

                // create book object
                Book book = new Book();

                // set database value into book object
                book.setBookId(rs.getInt("book_id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setTotalCopies(rs.getInt("total_copies"));
                book.setAvailableCopies(rs.getInt("available_copies"));

                // Add book to the list
                books.add(book);

            }
        }
        // return all books
        return books;
    }
    //======================================================
    // GET a book by its ID from the database
    //======================================================

    public Book getBookById(int bookId) throws SQLException{

        String sql = "SELECT book_id, title, author, total_copies, available_copies " +
                "FROM public.books WHERE book_id = ?";

        try(Connection conn = DBConnection.getConnection();
            PreparedStatement psmt = conn.prepareStatement(sql)){

            // Set the book ID in the sql query
            psmt.setInt(1,bookId);

            try(ResultSet rs = psmt.executeQuery()){

                // check if the book exists
                if (rs.next()) {

                    Book book = new Book();

                    book.setBookId(rs.getInt("book_id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setTotalCopies(rs.getInt("total_copies"));
                    book.setAvailableCopies(rs.getInt("available_copies"));

                    return book;
                }
            }
        }
        // Return null if the book does not exist.
        return null;
    }

    //=====================================================
    // Delete a book by its id from the database.
    //=====================================================
    public boolean deleteBook(int bookId) throws SQLException{

        String sql = "Delete from public.books where book_id = ?";

        try(Connection conn = DBConnection.getConnection();
           PreparedStatement psmt = conn.prepareStatement(sql)){

            // set the book ID in the sql query
            psmt.setInt(1,bookId);

            // Execute Delete query.
            int rowsDeleted = psmt.executeUpdate();

            // Return true if a book was deleted.
            return rowsDeleted > 0;
        }

    }
}
