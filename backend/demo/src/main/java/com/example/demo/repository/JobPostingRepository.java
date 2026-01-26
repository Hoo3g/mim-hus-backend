package com.example.demo.repository;

import com.example.demo.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {
    List<JobPosting> findByStatus(String status);
    List<JobPosting> findByJobCategory(String category);
}
