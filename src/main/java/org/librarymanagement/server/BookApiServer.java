
package org.librarymanagement.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import org.librarymanagement.dao.BookDAO;
import org.librarymanagement.dao.MemberDAO;
import org.librarymanagement.dao.BookIssueDAO;

import org.librarymanagement.model.Book;
import org.librarymanagement.model.Member;
import org.librarymanagement.model.BookIssue;

import javax.print.attribute.standard.NumberOfInterveningJobs;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;

import java.nio.charset.StandardCharsets;

import java.sql.SQLException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookApiServer {

    // Create ObjectMapper and register Java date support
    // Create ObjectMapper and configure date format
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static void main(String[] args) {

        try {

            // Create HTTP server on port 8080
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(8080), 0
            );

            // =================================================
            // BOOK INSERT API
            // =================================================

            // Register the books API endpoint
            server.createContext("/books", exchange -> {

                // Get HTTP request method
                String method = exchange.getRequestMethod();

                System.out.println("Book API Request Method: " + method);

                // =================================================
                // BOOK GET API
                // =================================================
                if(method.equals("GET")){
                    try{
                        // create bookdao object
                        BookDAO bookDAO = new BookDAO();

                        //======================================
                        // Get the requested URL path.
                        String path = exchange.getRequestURI().getPath();

                        // check if the request contains a book ID.
                        if(path.matches("/books/\\d+")){

                            // Extract book ID from the URL.
                            int bookId = Integer.parseInt(
                                    path.substring("/books/".length())
                            );

                            // Retrieve book by ID
                            Book book = bookDAO.getBookById(bookId);

                            if(book != null){

                                // convert java book object into JSON
                                String response = objectMapper.writeValueAsString(book);

                                System.out.println("Book retrieved successfully!");
                                sendResponse(exchange,200,response);
                            }else {
                                // Return 404 if book does not exist.
                                sendResponse(exchange,400,
                                        "{\"message\":\"Book not found\"}"
                                );
                            }

                        }else {

                            // Retrieve all books from PostgreSQL
                            List<Book> books = bookDAO.getAllBooks();

                            // print retrieved books count
                            System.out.println("Total books retrieved: " + books.size());

                            // convert java book list into JSON
                            String response = objectMapper.writeValueAsString(books);

                            // HTTP 200 means successful request
                            sendResponse(exchange, 200, response);
                            System.out.println("Books retreived successfully!");
                        }

                    }catch (SQLException e){
                        // print database error
                        System.out.println("failed to retriever books!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Failed to retrieve books\"}"
                        );
                    } catch (Exception e) {
                        // handle other errors
                        System.out.println("Something went wrong!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Internal server error\"}"
                        );
                    }
                }

                // =================================================
                // BOOK POST API
                // =================================================
                else if (method.equals("POST")) {

                    try {

                        // Read JSON data from request body
                        InputStream requestBody = exchange.getRequestBody();

                        // Convert JSON into Book object
                        Book book = objectMapper.readValue(
                                requestBody, Book.class
                        );

                        // Print received book details
                        System.out.println("Book received successfully!");
                        System.out.println("Title: " + book.getTitle());
                        System.out.println("Author: " + book.getAuthor());
                        System.out.println("Total Copies: " + book.getTotalCopies());
                        System.out.println("Available Copies: " + book.getAvailableCopies());

                        // Create BookDAO object
                        BookDAO bookDAO = new BookDAO();

                        // Save book into PostgreSQL database
                        int generatedId = bookDAO.addBook(book);

                        // Print generated book ID
                        System.out.println("Book saved successfully!");
                        System.out.println("Generated Book ID: " + generatedId);

                        // Prepare response data
                        Map<String, Object> responseData = new HashMap<>();

                        responseData.put("message", "Book saved successfully");
                        responseData.put("bookId", generatedId);
                        responseData.put("title", book.getTitle());
                        responseData.put("author", book.getAuthor());

                        // Convert Java Map into JSON string
                        String response = objectMapper.writeValueAsString(
                                responseData
                        );

                        // HTTP 201 means resource created
                        sendResponse(exchange, 201, response);

                    } catch (SQLException e) {

                        // Print database error
                        System.out.println("Book could not be saved!");
                        e.printStackTrace();

                        sendResponse(
                                exchange,
                                500,
                                "{\"message\":\"Failed to save book\"}"
                        );

                    } catch (Exception e) {

                        // Handle JSON or other errors
                        System.out.println("Invalid book data!");
                        e.printStackTrace();

                        sendResponse(
                                exchange,
                                400,
                                "{\"message\":\"Invalid book data\"}"
                        );
                    }

                }
                //======================================================
                //    BOOK UPDATE API
                //======================================================
                else if (method.equals("PUT")) {
                    try {
                        // Read JSON data from request body
                        InputStream requestBody = exchange.getRequestBody();

                        // Convert JSON into Book object
                        Book book = objectMapper.readValue(
                                requestBody, Book.class

                        );
                        // Print received book details
                        System.out.println("Book update request received!");
                        System.out.println("Book ID: " + book.getBookId());
                        System.out.println("Title: " + book.getTitle());
                        System.out.println("Author: " + book.getAuthor());

                        // Create BookDAO object
                        BookDAO bookDAO = new BookDAO();

                        // Update existing book in PostgreSQL
                        boolean update = bookDAO.updateBook(book);

                        if (update){
                            // Prepare response data
                            Map<String,Object> responseData = new HashMap<>();

                            responseData.put("message", "Book updated successfully");
                            responseData.put("bookId", book.getBookId());
                            responseData.put("title", book.getTitle());
                            responseData.put("author", book.getAuthor());
                            responseData.put("totalCopies", book.getTotalCopies());
                            responseData.put("availableCopies",book.getAvailableCopies());

                            // Convert Java Map into JSON string
                            String response = objectMapper.writeValueAsString(responseData);

                            // HTTP 200 means successfull update
                            sendResponse(exchange,200,response);

                            System.out.println("Book updated successfully!");
                        }
                        else {

                            // Book ID does not exist
                            sendResponse(exchange,404,
                                    "{\"message\":\"Book not found\"}"
                            );
                            System.out.println("Book not found!");
                        }

                    }catch (SQLException e){
                        // print database error
                        System.out.println("Book update failed!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Failed to update book\"}"
                        );
                    } catch (Exception e) {
                        // Handle JSON or other errors
                        System.out.println("Invalid book data!");
                        e.printStackTrace();

                        sendResponse(exchange,400,
                                "{\"message\":\"Invalid book data\"}"
                        );
                    }

                }
                // =================================================
                // BOOK DELETE API
                // =================================================
                else if(method.equals("DELETE")){
                     try{

                         // Create BookDAO object
                         BookDAO bookDAO = new BookDAO();

                         // Get the requested URl path.
                         String path = exchange.getRequestURI().getPath();

                         // check if the request contains a book id.
                         if(path.matches("/books/\\d+")){

                             // Extract book id from the url.
                             int bookId = Integer.parseInt(
                                     path.substring("/books/".length())
                             );

                             // Delete book by id
                             boolean isDeleted = bookDAO.deleteBook(bookId);

                             if(isDeleted){
                                 System.out.println("Book deleted successfully!");

                                 sendResponse(exchange,200,
                                         "{\"message\":\"Book deleted successfully\"}"
                                 );
                             }else {
                                 // Return 404 if book does not exist.
                                 sendResponse(exchange,404,
                                         "{\"message\":\"Book not found\"}"
                                 );
                             }
                         }else {

                             // Book ID is required for DELETE request.
                             sendResponse(exchange,400,
                                     "{\"message\":\"Book ID is required\"}"
                             );
                         }

                     }catch (SQLException e){

                         // handle database errors.
                         System.out.println("Failed to delete book!");
                         e.printStackTrace();

                         sendResponse(exchange,500,
                                 "{\"message\":\"Failed to delete book. It may have existing issue records.\"}"
                         );
                     } catch (Exception e) {

                         // Handle other errors
                         System.out.println("Something went wrong!");
                         e.printStackTrace();

                         sendResponse(exchange,500,
                                 "{\"message\":\"Internal server error\"}"
                         );
                     }
                }
                else {

                    // Handle unsupported HTTP methods
                    sendResponse(
                            exchange,
                            405,
                            "{\"message\":\"Method not allowed\"}"
                    );
                }
            });

            // =================================================
            // MEMBER API
            // =================================================

            // Register the members API endpoint
            server.createContext("/members", exchange -> {

                // Get HTTP request method
                String method = exchange.getRequestMethod();

                System.out.println("Member API Request Method: " + method);
                // =================================================
                // MEMBER GET API
                // =================================================
                if(method.equals("GET")){
                    try{
                        // create bookdao object
                        MemberDAO memberDAO = new MemberDAO();

                        //  Get the requested URL path.
                        String path = exchange.getRequestURI().getPath();

                        // check if the request contains a member ID.
                        if(path.matches("/members/\\d+")){

                            // Extract member ID from the URL.
                            int memberId = Integer.parseInt(
                                    path.substring("/members/".length())
                            );

                            // Retrieve member by ID.
                            Member member = memberDAO.getMemberById(memberId);

                            if(member != null){

                                // convert java member object into JSON
                                String response = objectMapper.writeValueAsString(member);

                                System.out.println("Member retrieved successfully!");
                                sendResponse(exchange,200,response);
                            }else {

                                // returns 404 if member does not exist.
                                sendResponse(exchange,404,
                                        "{\"message\":\"Member not found\"}"
                                );
                            }

                        }else {

                            // Retrieve all member from PostgreSQL
                            List<Member> members = memberDAO.getAllMembers();

                            // print retrieved member count
                            System.out.println("Total membes retrieved: " + members.size());

                            // convert java member list into JSON
                            String response = objectMapper.writeValueAsString(members);

                            // HTTP 200 means successful request
                            sendResponse(exchange, 200, response);
                            System.out.println("Members retreived successfully!");
                        }

                    }catch (SQLException e){
                        // print database error
                        System.out.println("failed to retriever membes!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Failed to retrieve members\"}"
                        );
                    } catch (Exception e) {
                        // handle other errors
                        System.out.println("Something went wrong!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Internal server error\"}"
                        );
                    }
                }
                // =================================================
                // MEMBER POST API
                // =================================================
                else if (method.equals("POST")) {

                    try {

                        // Read JSON data from request body
                        InputStream requestBody = exchange.getRequestBody();

                        // Convert JSON into Member object
                        Member member = objectMapper.readValue(
                                requestBody, Member.class
                        );

                        // Print received member details
                        System.out.println("Member received successfully!");
                        System.out.println("Name: " + member.getName());
                        System.out.println("Email: " + member.getEmail());
                        System.out.println("Phone: " + member.getPhone());

                        // Create MemberDAO object
                        MemberDAO memberDAO = new MemberDAO();

                        // Save member into PostgreSQL database
                        int generatedId = memberDAO.addMember(member);

                        // Print generated member ID
                        System.out.println("Member saved successfully!");
                        System.out.println("Generated Member ID: " + generatedId);

                        // Prepare response data
                        Map<String, Object> responseData = new HashMap<>();

                        responseData.put("message", "Member saved successfully");
                        responseData.put("memberId", generatedId);
                        responseData.put("name", member.getName());
                        responseData.put("email", member.getEmail());
                        responseData.put("phone", member.getPhone());

                        // Convert Java Map into JSON string
                        String response = objectMapper.writeValueAsString(
                                responseData
                        );

                        // HTTP 201 means resource created
                        sendResponse(exchange, 201, response);

                    } catch (SQLException e) {

                        // Check duplicate email error
                        if ("23505".equals(e.getSQLState())) {

                            System.out.println("Duplicate email detected!");

                            sendResponse(
                                    exchange,
                                    409,
                                    "{\"message\":\"Email already exists. Please use a different email.\"}"
                            );

                        } else {

                            // Print database error
                            System.out.println("Member could not be saved!");
                            e.printStackTrace();

                            sendResponse(
                                    exchange,
                                    500,
                                    "{\"message\":\"Failed to save member\"}"
                            );
                        }

                    } catch (Exception e) {

                        // Handle JSON or other errors
                        System.out.println("Invalid member data!");
                        e.printStackTrace();

                        sendResponse(
                                exchange,
                                400,
                                "{\"message\":\"Invalid member data\"}"
                        );
                    }
                }
                // =================================================
               // MEMBER UPDATE API
               // =================================================
                else if (method.equals("PUT")) {

                    try{

                        // Read JSON data from request body
                        InputStream requestBody = exchange.getRequestBody();

                        // Convert JSON into member object
                        Member member = objectMapper.readValue(
                                requestBody, Member.class
                        );
                        // Print received member details
                        System.out.println("Member update request received!");
                        System.out.println("Member ID: " + member.getMemberId());
                        System.out.println("Name: " + member.getName());
                        System.out.println("Email: " + member.getEmail());
                        System.out.println("Phone: " + member.getPhone());

                        // Create MemberDao object
                        MemberDAO memberDAO = new MemberDAO();

                        // Update existing member in PostgreSQL
                        boolean update = memberDAO.updateMember(member);

                        if(update){
                            // prepare response data
                            Map<String, Object> responseData = new HashMap<>();

                            responseData.put("message", "Member updated successfully!");
                            responseData.put("messageId", member.getMemberId());
                            responseData.put("name", member.getName());
                            responseData.put("email", member.getEmail());
                            responseData.put("phone", member.getPhone());

                            // convert java map into JSON string
                            String response = objectMapper.writeValueAsString(
                                    responseData
                            );

                            // HTTP 200 means successfull update
                            sendResponse(exchange,200,response);

                            System.out.println("Member updated successfully!");
                        }
                        else {
                            //Member ID does not exist
                            sendResponse(exchange, 404,
                                    "{\"message\":\"Member not found\"}"
                            );
                            System.out.println("Member not found!");
                        }
                    }catch(SQLException e){
                        // print database error
                        System.out.println("Member update failed!");
                        e.printStackTrace();

                        // handle duplicate email error
                        if("23505".equals(e.getSQLState())){
                            sendResponse(exchange,409,
                                    "{\"message\":\"Email already exists\"}"
                            );
                        }else {
                            sendResponse(exchange,500,
                                    "{\"message\":\"Failed to update member\"}"
                            );
                        }
                    } catch (Exception e) {

                        // Handle JSON or other errors
                        System.out.println("Invalid member data!");
                        e.printStackTrace();

                        sendResponse(exchange, 400,
                                "{\"message\":\"Invalid member data\"}"
                        );
                    }

                }
                // =================================================
                // MEMBER DELETE API
                // =================================================
                else if(method.equals("DELETE")){
                    try{

                        // Create MemberDAO object
                        MemberDAO memberDAO = new MemberDAO();

                        // Get the requested URl path.
                        String path = exchange.getRequestURI().getPath();

                        // check if the request contains a member id.
                        if(path.matches("/members/\\d+")){

                            // Extract member id from the url.
                            int memberId = Integer.parseInt(
                                    path.substring("/members/".length())
                            );

                            // Delete book by id
                            boolean isDeleted = memberDAO.deleteMember(memberId);

                            if(isDeleted){
                                System.out.println("Member deleted successfully!");

                                sendResponse(exchange,200,
                                        "{\"message\":\"Member deleted successfully\"}"
                                );
                            }else {
                                // Return 404 if book does not exist.
                                sendResponse(exchange,404,
                                        "{\"message\":\"Member not found\"}"
                                );
                            }
                        }else {

                            // Member ID is required for DELETE request.
                            sendResponse(exchange,400,
                                    "{\"message\":\"Member ID is required\"}"
                            );
                        }

                    }catch (SQLException e){

                        // handle database errors.
                        System.out.println("Failed to delete member!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Failed to delete member. It may have existing issue records.\"}"
                        );
                    } catch (Exception e) {

                        // Handle other errors
                        System.out.println("Something went wrong!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Internal server error\"}"
                        );
                    }
                }
                else {

                    // Handle unsupported HTTP methods
                    sendResponse(
                            exchange,
                            405,
                            "{\"message\":\"Method not allowed\"}"
                    );
                }
            });

            // =================================================
            // BOOK ISSUE  API
            // =================================================

            // Register the book issue API endpoint
            server.createContext("/book-issues", exchange -> {

                // Get HTTP request method
                String method = exchange.getRequestMethod();

                System.out.println("Book Issue API Request Method: " + method);


                // =================================================
                // BOOK ISSUE GET API
                // =================================================
                if (method.equals("GET")) {
                    try {
                        // create bookdao objec
                        BookIssueDAO bookIssueDAO = new BookIssueDAO();

                        // get the request URL path
                        String path = exchange.getRequestURI().getPath();

                        // check if the request constains a book issue ID.
                        if (path.matches("/book-issues/\\d+")) {

                            // Extract issue ID from the URL
                            int bookIssueId = Integer.parseInt(
                                    path.substring("/book-issues/".length())
                            );

                            // Retreive book issue by ID.
                            BookIssue bookIssue = bookIssueDAO.getBookIssueById(bookIssueId);

                            if (bookIssue != null) {

                                // convert Java BookIssue object into JSON
                                String response = objectMapper.writeValueAsString(bookIssue);

                                System.out.println("Book issue retrieved successfully!");

                                sendResponse(exchange, 200, response);
                            } else {
                                // return 404 if book issue does not exist
                                sendResponse(exchange, 404,
                                        "{\"message\":\"Book issue not found\"}"
                                );
                            }

                        } else {

                            // Retrieve all books from PostgreSQL
                            List<BookIssue> bookIssues = bookIssueDAO.getAllBookIssues();

                            // print retrieved book_issue count
                            System.out.println("Total book_issue retrieved: " + bookIssues.size());

                            // convert java book_issue list into JSON
                            String response = objectMapper.writeValueAsString(bookIssues);

                            // HTTP 200 means successful request
                            sendResponse(exchange, 200, response);
                            System.out.println("Book Issue retreived successfully!");
                        }

                    } catch (SQLException e) {
                        // print database error
                        System.out.println("failed to retriever book_issue!");
                        e.printStackTrace();

                        sendResponse(exchange, 500,
                                "{\"message\":\"Failed to retrieve book_issue\"}"
                        );
                    } catch (Exception e) {
                        // handle other errors
                        System.out.println("Something went wrong!");
                        e.printStackTrace();

                        sendResponse(exchange, 500,
                                "{\"message\":\"Internal server error\"}"
                        );
                    }
                }
                // =================================================
                // BOOK ISSUE POST API
                // =================================================
                if (method.equals("POST")) {

                    try {

                        // Read JSON data from request body
                        InputStream requestBody = exchange.getRequestBody();

                        // Convert JSON into BookIssue object
                        BookIssue bookIssue = objectMapper.readValue(
                                requestBody, BookIssue.class
                        );

                        // Print received book issue details
                        System.out.println("Book issue received successfully!");
                        System.out.println("Book ID: " + bookIssue.getBookId());
                        System.out.println("Member ID: " + bookIssue.getMemberId());
                        System.out.println("Due Date: " + bookIssue.getDueDate());

                        // Create BookIssueDAO object
                        BookIssueDAO bookIssueDAO = new BookIssueDAO();

                        // Save book issue into PostgreSQL database
                        int generatedId = bookIssueDAO.addBookIssue(bookIssue);

                        // Print generated issue ID
                        System.out.println("Book issue saved successfully!");
                        System.out.println("Generated Issue ID: " + generatedId);

                        // Prepare response data
                        Map<String, Object> responseData = new HashMap<>();

                        responseData.put("message", "Book issue saved successfully");
                        responseData.put("issueId", generatedId);
                        responseData.put("bookId", bookIssue.getBookId());
                        responseData.put("memberId", bookIssue.getMemberId());
                        responseData.put("dueDate", bookIssue.getDueDate());

                        // Convert Java Map into JSON string
                        String response = objectMapper.writeValueAsString(
                                responseData
                        );

                        // HTTP 201 means resource created
                        sendResponse(exchange, 201, response);

                    } catch (SQLException e) {

                        // Print database error
                        System.out.println("Book issue could not be saved!");
                        e.printStackTrace();

                        sendResponse(
                                exchange,
                                500,
                                "{\"message\":\"Failed to save book issue\"}"
                        );

                    } catch (Exception e) {

                        // Handle JSON or other errors
                        System.out.println("Invalid book issue data!");
                        e.printStackTrace();

                        sendResponse(
                                exchange,
                                400,
                                "{\"message\":\"Invalid book issue data\"}"
                        );
                    }

                }
                // =================================================
                // BOOK RETURN API
                // =================================================
                else if (method.equals("PUT")) {

                    try{
                        // get the requested URL path.
                        String path = exchange.getRequestURI().getPath();

                        // Check whether the URL contains an issue ID.
                        if(path.matches("/book-issues/\\d+/return")){

                            // Extract issue ID from the URL
                            String[] pathParts = path.split("/");

                            int issueId = Integer.parseInt(pathParts[2]);

                            // Create BookIssueDAO object
                            BookIssueDAO bookIssueDAO = new BookIssueDAO();

                            // check whether the issue exists.
                            BookIssue bookIssue = bookIssueDAO.getBookIssueById(issueId);

                            if(bookIssue == null){
                                // return 404 if issue does not exist
                                sendResponse(exchange,404,
                                        "{\"message\":\"Book issue not found\"}"
                                );
                            }else{
                                // return  the book using DAO method.
                                boolean isReturned = bookIssueDAO.returnBook(issueId);

                                if(isReturned){

                                    // Prepare success response
                                    Map<String,Object> responseDate = new HashMap<>();

                                    responseDate.put("message", "Book returned successfully");
                                    responseDate.put("issued", issueId);
                                    responseDate.put("status","RETURNED");


                                    String response = objectMapper.writeValueAsString(responseDate);

                                    sendResponse(exchange,200, response);

                                    System.out.println("Book returned successfully!");
                                }else {
                                    // Book is already returned.
                                    sendResponse(exchange,409,
                                            "{\"message\":\"Book is already returned\"}"
                                    );
                                }

                            }
                        }else {
                            // Invalid return URL.
                            sendResponse(exchange,400,
                                    "{\"message\":\"Invalid book return URL\"}"
                            );
                        }
                    }catch (SQLException e){
                        // Handle database errors.
                        System.out.println("Book return failed!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Failed to return book\"}"
                        );
                    }catch (Exception e){
                        // Handle other errors.
                        System.out.println("Something went wrong!");
                        e.printStackTrace();

                        sendResponse(exchange,500,
                                "{\"message\":\"Internal server error\"}"
                        );
                    }

                } else {

                    // Handle unsupported HTTP methods
                    sendResponse(
                            exchange,
                            405,
                            "{\"message\":\"Method not allowed\"}"
                    );
                }
            });

            // =================================================
            // START HTTP SERVER
            // =================================================

            // Start HTTP server
            server.start();

            System.out.println("Library API server started!");
            System.out.println("Server URL: http://localhost:8080");

        } catch (IOException e) {

            // Print server startup error
            System.out.println("Server could not start!");
            e.printStackTrace();
        }
    }

    // =================================================
    // COMMON RESPONSE METHOD
    // =================================================

    // Send HTTP response to client
    private static void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {

        // Set response content type
        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        // Convert response into bytes
        byte[] responseBytes = response.getBytes(
                StandardCharsets.UTF_8
        );

        // Send HTTP status and response length
        exchange.sendResponseHeaders(
                statusCode,
                responseBytes.length
        );

        // Send response body
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}
