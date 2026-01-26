package com.example.demo.repository;

import com.example.demo.entity.StudentPost;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface StudentPostRepository extends JpaRepository<StudentPost, UUID> {
    List<StudentPost> findByStatus(String status);
    List<StudentPost> findByStudentId(UUID studentId);
}
