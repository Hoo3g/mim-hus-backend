package com.example.demo.controller;

import com.example.demo.dto.JobPostingDTO;
import com.example.demo.service.JobPostingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobPostingService jobPostingService;

    @GetMapping
    public List<JobPostingDTO> getAllJobs() {
        return jobPostingService.getAllJobs();
    }

    @GetMapping("/{id}")
    public JobPostingDTO getJobById(@PathVariable UUID id) {
        return jobPostingService.getJobById(id);
    }

    @GetMapping("/category/{category}")
    public List<JobPostingDTO> getJobsByCategory(@PathVariable String category) {
        return jobPostingService.getJobsByCategory(category);
    }
    
    @GetMapping("/active")
    public List<JobPostingDTO> getActiveJobs() {
        return jobPostingService.getActiveJobs();
    }
}
