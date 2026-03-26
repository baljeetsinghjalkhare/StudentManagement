package com.student.entity;


import jakarta.persistence.*;
import lombok.Data;

@Entity                      // tells JPA: map this class to a database table
@Table(name = "students")    // the table will be named "students"
@Data                        // Lombok: generates all getters + setters + toString automatically
public class Student {

    @Id  // this is the primary key
    @GeneratedValue(strategy= GenerationType.IDENTITY)   // auto-increment: 1, 2, 3...
    private Long id;

    private String name;

    @Column(unique=true)  // no two students can have the same email
    private String email;

    private String password;  // plain text for now — Step 5 adds BCrypt hashing


    // NEW: "USER" or "ADMIN" — will be used in Step 4
    private String role;
}
