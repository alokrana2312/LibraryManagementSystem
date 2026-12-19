
package org.librarymanagement.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.librarymanagement.model.Book;

public class BookJsonTest {

    public static void main(String[] args) {

        try {

            // Create JSON data
            String jsonData = """
                    {
                        "title": "Spring Boot in Action",
                        "author": "Craig Walls",
                        "totalCopies": 5,
                        "availableCopies": 5
                    }
                    """;

            // Create ObjectMapper object
            ObjectMapper objectMapper = new ObjectMapper();

            // Convert JSON into Book object
            Book book = objectMapper.readValue(jsonData, Book.class);

            // Print Book object data
            System.out.println("Book Title: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Total Copies: " + book.getTotalCopies());
            System.out.println("Available Copies: " + book.getAvailableCopies());

        } catch (Exception e) {

            // Print JSON conversion error
            e.printStackTrace();
        }
    }
}
