package com.example.demo.config;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            StudentProfileRepository studentRepository,
            JobPostingRepository jobRepository,
            CompanyProfileRepository companyRepository) {
        return args -> {
            // 1. Ensure Users exist
            User studentUser = userRepository.findByUsername("student1")
                    .orElseGet(() -> userRepository.save(User.builder().username("student1").email("student1@example.com").passwordHash("hash").role("STUDENT").build()));

            User companyUser = userRepository.findByUsername("company1")
                    .orElseGet(() -> userRepository.save(User.builder().username("company1").email("hr@techcorp.com").passwordHash("hash").role("COMPANY").build()));

            // 2. Ensure Student Profile exists
            if (studentRepository.count() == 0) {
                StudentProfile student = StudentProfile.builder()
                        .user(studentUser)
                        .fullName("Nguyễn Văn A")
                        .title("Web Developer")
                        .skills(Arrays.asList("Java", "Spring Boot", "Angular"))
                        .build();
                studentRepository.save(student);
            }

            // 3. Ensure Company Profile exists
            CompanyProfile company = companyRepository.findAll().stream().findFirst().orElseGet(() -> {
                CompanyProfile cp = CompanyProfile.builder()
                        .user(companyUser)
                        .companyName("Tech Corp")
                        .location("Hà Nội")
                        .build();
                return companyRepository.save(cp);
            });

            // 4. Ensure Job Posting exists
            if (jobRepository.count() == 0) {
                JobPosting job = JobPosting.builder()
                        .company(company)
                        .title("Backend Developer (Spring Boot)")
                        .description("We are looking for a talented backend developer...")
                        .jobCategory("IT")
                        .jobType("Full-time")
                        .salary(new BigDecimal("20000000"))
                        .status("active")
                        .build();
                jobRepository.save(job);
            }
        };
    }
}
