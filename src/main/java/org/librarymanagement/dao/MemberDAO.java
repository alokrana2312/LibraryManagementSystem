package org.librarymanagement.dao;

import org.librarymanagement.model.Member;
import org.librarymanagement.util.DBConnection;

import javax.xml.transform.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
}

