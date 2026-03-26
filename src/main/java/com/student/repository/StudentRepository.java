package com.student.repository;

import com.student.entity.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JpaRepository<Student, Long> gives you:
//   save(), findById(), findAll(), deleteById(), existsById() — all for free
public interface StudentRepository extends JpaRepository<Student,Long> {
    // Spring auto-generates this SQL: SELECT * FROM students WHERE email = ?
    // Optional means: might return a Student, might return empty — never null

    Optional<Student> findByEmail(String email);
}
