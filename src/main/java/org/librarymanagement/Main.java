package org.librarymanagement;

import org.librarymanagement.dao.BookDAO;
import org.librarymanagement.dao.BookIssueDAO;
import org.librarymanagement.dao.MemberDAO;
import org.librarymanagement.model.Book;
import org.librarymanagement.model.BookIssue;
import org.librarymanagement.model.Member;
import org.librarymanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
      /*
        // Create a new Book object
        Book b1 = new Book(
                "Java Programming",
                "James Gosling",
                5,
                5
        );
        // Create BookDAO object
        BookDAO bookDAO = new BookDAO();

        try{
            // insert book into PostgreSQL
            int generatedId = bookDAO.addBook(b1);

            // print insertion result
            System.out.println("Book added successfully!");
            System.out.println("Generated Book ID: " + generatedId);
            System.out.println("Book Title: " + b1.getTitle());
        }
        catch(SQLException e){

            // print database error
            System.out.println("Book insertion failed");
            e.printStackTrace();
        }
        */
//============================================================//
        // ---- MEMBER DATA INSERT ---- //
//===========================================================//
      /*
        try{
            // create member object
            Member member = new Member(
                    "Alok Rana",
                    "alok@gmail.com",
                    "0987398743"
            );

            // Create MemberDAO object
            MemberDAO memberDAO = new MemberDAO();

            // Insert member into database
            int generatedId = memberDAO.addMember(member);

            // print inserted number details
            System.out.println("Member added successfully!");
            System.out.println("Generated Member ID: " + generatedId);
            System.out.println("Member Name: " + member.getName());
            System.out.println("Member Email: " + member.getEmail());
            System.out.println("Member Phone: " + member.getPhone());
        } catch (Exception e) {

            // print error details
            e.printStackTrace();
        }

       */

//============================================================//
        // ---- BOOK ISSUE DATA INSERT ---- //
//===========================================================//
        try{
            // create member object
            BookIssue bookIssue = new BookIssue(
                    5,
                    4,
                    LocalDate.of(2026, 12, 25)
            );

            // Create BookIssueDAO object
            BookIssueDAO bookIssueDAO = new BookIssueDAO();

            // Insert member into database
            int generatedId = bookIssueDAO.addBookIssue(bookIssue);

            // Print inserted book issue details
            System.out.println("Book issue added successfully!");
            System.out.println("Generated Issue ID: " + generatedId);
            System.out.println("Book ID: " + bookIssue.getBookId());
            System.out.println("Member ID: " + bookIssue.getMemberId());
            System.out.println("Due Date: " + bookIssue.getDueDate());
        } catch (Exception e) {

            // print error details
            System.out.println("Book issue insertion failed!");
            e.printStackTrace();
        }
    }

}