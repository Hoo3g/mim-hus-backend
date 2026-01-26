package com.example.demo.service;

import com.example.demo.dto.JobPostingDTO;
import com.example.demo.entity.JobPosting;
import com.example.demo.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobPostingService {
    
    private final JobPostingRepository jobPostingRepository;
    
    public List<JobPostingDTO> getAllJobs() {
        return jobPostingRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public JobPostingDTO getJobById(UUID id) {
        JobPosting job = jobPostingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
        return convertToDTO(job);
    }
    
    public List<JobPostingDTO> getJobsByCategory(String category) {
        return jobPostingRepository.findByJobCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<JobPostingDTO> getActiveJobs() {
        return jobPostingRepository.findByStatus("active").stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private JobPostingDTO convertToDTO(JobPosting job) {
        JobPostingDTO.CompanyInfoDTO companyInfo = null;
        if (job.getCompany() != null) {
            companyInfo = JobPostingDTO.CompanyInfoDTO.builder()
                    .id(job.getCompany().getId())
                    .companyName(job.getCompany().getCompanyName())
                    .logoUrl(job.getCompany().getLogoUrl())
                    .location(job.getCompany().getLocation())
                    .build();
        }
        
        return JobPostingDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .jobCategory(job.getJobCategory())
                .jobType(job.getJobType())
                .workMode(job.getWorkMode())
                .salary(job.getSalary())
                .location(job.getLocation())
                .requirements(job.getRequirements())
                .benefits(job.getBenefits())
                .status(job.getStatus())
                .postedDate(job.getPostedDate())
                .company(companyInfo)
                .build();
    }
}
