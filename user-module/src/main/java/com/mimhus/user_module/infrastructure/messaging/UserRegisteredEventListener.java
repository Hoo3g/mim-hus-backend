package com.mimhus.user_module.infrastructure.messaging;

import com.mimhus.shared_kernel.domain.event.UserRegisteredEvent;
import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.model.Student;
import com.mimhus.user_module.domain.repository.CompanyRepository;
import com.mimhus.user_module.domain.repository.StudentRepository;
import com.mimhus.user_module.infrastructure.persistence.entity.UserEntity;
import com.mimhus.user_module.infrastructure.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserRegisteredEventListener {

    private final UserJpaRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;

    @KafkaListener(topics = "user-registered-events", groupId = "user-module")
    public void handleUserRegistered(UserRegisteredEvent event) {
        UserId userId = UserId.of(event.getUserId());

        // Check idempotency
        if (userRepository.existsById(UUID.fromString(userId.value()))) {
            log.warn("User already exists: {}, skipping", userId);
            return;
        }

        try {
            // 1. Tạo User entity trước (để thỏa foreign key)
            UserEntity userEntity = UserEntity.builder()
                    .id(UUID.fromString(userId.value()))
                    .fullName(event.getFullname())
                    .isVerified(false)
                    .isActive(true)
                    .locked(false)
                    .build();

            userRepository.save(userEntity);

            // 2. Tạo Student hoặc Company
            if ("STUDENT".equalsIgnoreCase(event.getAccountType())) {
                createStudent(event);
            } else if ("COMPANY".equalsIgnoreCase(event.getAccountType())) {
                createCompany(event);
            }

            log.info("Successfully processed user registration: {}", userId);

        } catch (Exception e) {
            log.error("Error processing user registration: {}", userId, e);
            throw e;
        }
    }

    private void createStudent(UserRegisteredEvent event) {
        Student student = Student.builder()
                .userId(UserId.of(event.getUserId()))
                .email(event.getEmail())
                .fullName(event.getFullname())
                .build();

        studentRepository.save(student);
    }

    private void createCompany(UserRegisteredEvent event) {
        Company company = Company.builder()
                .userId(UserId.of(event.getUserId()))
                .fullName(event.getFullname())
                .build();

        companyRepository.save(company);
    }
}
