
package org.librarymanagement.model;

import java.time.LocalDate;

public class Member {

    // Member properties
    private int memberId;
    private String name;
    private String email;
    private String phone;
    private LocalDate joinedOn;

    // Default constructor for Jackson
    public Member() {
    }
    // Constructor without auto-generated ID and default date
    public Member(String name, String email, String phone) {

        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Getter and Setter for memberId
    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    // Getter and Setter for name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter and Setter for email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter and Setter for phone
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Getter and Setter for joinedOn
    public LocalDate getJoinedOn() {
        return joinedOn;
    }

    public void setJoinedOn(LocalDate joinedOn) {
        this.joinedOn = joinedOn;
    }
}
