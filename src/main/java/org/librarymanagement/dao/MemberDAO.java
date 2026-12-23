package org.librarymanagement.dao;

import org.librarymanagement.model.Book;
import org.librarymanagement.model.Member;
import org.librarymanagement.util.DBConnection;

import javax.xml.transform.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // SQL query to insert a new member
    private static final String INSERT_MEMBER =
            "INSERT INTO public.members " +
                    "(name, email, phone) " +
                    "VALUES (?, ?, ?) RETURNING member_id";

    // Insert a new member into the database
    public int addMember(Member member) throws SQLException{

        // Establish database connection
        try(Connection connection = DBConnection.getConnection();
            // Prepare SQL query
            PreparedStatement statement = connection.prepareStatement(INSERT_MEMBER)){

            // Set value in the SQL query
            statement.setString(1,member.getName());
            statement.setString(2,member.getEmail());
            statement.setString(3,member.getPhone());

            // Execute INSERT query and get generated ID
            try(ResultSet resultSet = statement.executeQuery()){

                if(resultSet.next()){
                    // GET generated member id
                    int generatedId = resultSet.getInt("member_id");

                    // Set Genereated ID into Member Objecdt
                    member.setMemberId(generatedId);

                    return  generatedId;
                }
            }

        }
        throw new SQLException("Member insertion failed");
    }
   //===========================================//
   // Update an existing book in the database   //
  //===========================================//
    public boolean updateMember(Member member) throws SQLException {

        // SQL query to update member details
        String sql = "UPDATE public.members " +
                "SET name = ?, email = ?, phone = ? " +
                "WHERE member_id = ?";


        // Establish database connection...
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pmst = conn.prepareStatement(sql)) {

            // Set update book details
            pmst.setString(1, member.getName());
            pmst.setString(2, member.getEmail());
            pmst.setString(3,member.getPhone());
            pmst.setInt(4,member.getMemberId());

            // Execute Update query
            int rowsUpdated = pmst.executeUpdate();

            // Return true if a book was updated
            return rowsUpdated > 0;
        }
    }
    //==========================================
    // Get all Member from the database
    //==========================================
    public List<Member> getAllMembers() throws SQLException{

        String sql = "SELECT member_id, name, email, phone, joined_on " +
                "FROM public.members ORDER BY member_id";

        // Create a list to store books
        List<Member> members = new ArrayList<>();

        // Establish database connection
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()){

            // Read each row from the result
            while(rs.next()){

                // create book object
                Member member = new Member();

                // set database value into book object
                member.setMemberId(rs.getInt("member_id"));
                member.setName(rs.getString("name"));
                member.setEmail(rs.getString("email"));
                member.setPhone(rs.getString("phone"));

                // Add book to the list
                members.add(member);

            }
        }
        // return all books
        return members;
    }
    //======================================================
    // GET a book by its ID from the database
    //======================================================
    public Member getMemberById(int memberId) throws SQLException{

        String sql = "SELECT member_id, name, email, phone, joined_on " +
                "FROM public.members WHERE member_id = ?";

        try(Connection conn = DBConnection.getConnection();
            PreparedStatement psmt = conn.prepareStatement(sql)){

            // Set the book ID in the sql query
            psmt.setInt(1,memberId);

            try(ResultSet rs = psmt.executeQuery()){

                // check if the book exists
                if (rs.next()) {

                    Member member = new Member();

                    member.setMemberId(rs.getInt("member_id"));
                    member.setName(rs.getString("name"));
                    member.setEmail(rs.getString("email"));
                    member.setJoinedOn(rs.getDate("joined_on").toLocalDate());

                    return member;
                }
            }
        }
        // Return null if the book does not exist.
        return null;
    }

    //=====================================================
    // Delete a member by its id from the database.
    //=====================================================
    public boolean deleteMember(int memberId) throws SQLException{

        String sql = "Delete from public.members where member_id = ?";

        try(Connection conn = DBConnection.getConnection();
            PreparedStatement psmt = conn.prepareStatement(sql)){

            // set the member ID in the sql query
            psmt.setInt(1,memberId);

            // Execute Delete query.
            int rowsDeleted = psmt.executeUpdate();

            // Return true if a member was deleted.
            return rowsDeleted > 0;
        }

    }
}

