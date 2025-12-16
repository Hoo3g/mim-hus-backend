package com.mimhus.user_module.infrastructure.persistence.mapper;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.*;
import com.mimhus.user_module.infrastructure.persistence.entity.StudentAchievementEntity;
import com.mimhus.user_module.infrastructure.persistence.entity.StudentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StudentMapper {

    public Student toDomain(
            StudentEntity entity,
            List<StudentSubject> subjects,
            List<Grade> grades
    ) {
        if (entity == null) return null;

        return Student.builder()
                .entityId(entity.getId())
                .userId(UserId.of(entity.getUserId().toString()))
                .fullName(entity.getFullName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .avatarUrl(entity.getAvatarUrl())
                .isVerified(entity.isVerified())
                .isActive(entity.isActive())
                .locked(entity.isLocked())
                .profileType(ProfileType.STUDENT)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                // Student specific fields
                .dateOfBirth(entity.getDateOfBirth())
                .gender(entity.getGender())
                .address(entity.getAddress())
                .city(entity.getCity())
                .district(entity.getDistrict())
                .bio(entity.getBio())
                .educationLevel(entity.getEducationLevel())
                .university(entity.getUniversity())
                .major(entity.getMajor())
                .graduationYear(entity.getGraduationYear())
                .teachingExperience(entity.getTeachingExperience())
                .hourlyRateMin(entity.getHourlyRateMin())
                .hourlyRateMax(entity.getHourlyRateMax())
                .rating(entity.getRating())
                .totalReviews(entity.getTotalReviews())
                .totalStudents(entity.getTotalStudents())
                .isFeatured(entity.isFeatured())
                .isAvailable(entity.isAvailable())
                .subjects(subjects)
                .grades(grades)
                .build();
    }

    public StudentEntity toEntity(Student domain) {
        if (domain == null) return null;

        StudentEntity entity = new StudentEntity();
        entity.setId(domain.getEntityId());
        entity.setUserId(UUID.fromString(domain.getUserId().value()));
        entity.setFullName(domain.getFullName());
        entity.setEmail(domain.getEmail());
        entity.setPhone(domain.getPhone());
        entity.setAvatarUrl(domain.getAvatarUrl());
        entity.setVerified(domain.isVerified());
        entity.setActive(domain.isActive());
        entity.setLocked(domain.isLocked());
        entity.setDateOfBirth(domain.getDateOfBirth());
        entity.setGender(domain.getGender());
        entity.setAddress(domain.getAddress());
        entity.setCity(domain.getCity());
        entity.setDistrict(domain.getDistrict());
        entity.setBio(domain.getBio());
        entity.setEducationLevel(domain.getEducationLevel());
        entity.setUniversity(domain.getUniversity());
        entity.setMajor(domain.getMajor());
        entity.setGraduationYear(domain.getGraduationYear());
        entity.setTeachingExperience(domain.getTeachingExperience());
        entity.setHourlyRateMin(domain.getHourlyRateMin());
        entity.setHourlyRateMax(domain.getHourlyRateMax());
        entity.setRating(domain.getRating());
        entity.setTotalReviews(domain.getTotalReviews());
        entity.setTotalStudents(domain.getTotalStudents());
        entity.setFeatured(domain.isFeatured());
        entity.setVerified(domain.isAvailable());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());

        return entity;
    }

    public void updateEntity(Student domain, StudentEntity entity) {
        // Keep ID and userId unchanged
        entity.setFullName(domain.getFullName());
        entity.setEmail(domain.getEmail());
        entity.setPhone(domain.getPhone());
        entity.setAvatarUrl(domain.getAvatarUrl());
        entity.setVerified(domain.isVerified());
        entity.setActive(domain.isActive());
        entity.setLocked(domain.isLocked());
        entity.setDateOfBirth(domain.getDateOfBirth());
        entity.setGender(domain.getGender());
        entity.setAddress(domain.getAddress());
        entity.setCity(domain.getCity());
        entity.setDistrict(domain.getDistrict());
        entity.setBio(domain.getBio());
        entity.setEducationLevel(domain.getEducationLevel());
        entity.setUniversity(domain.getUniversity());
        entity.setMajor(domain.getMajor());
        entity.setGraduationYear(domain.getGraduationYear());
        entity.setTeachingExperience(domain.getTeachingExperience());
        entity.setHourlyRateMin(domain.getHourlyRateMin());
        entity.setHourlyRateMax(domain.getHourlyRateMax());
        entity.setRating(domain.getRating());
        entity.setTotalReviews(domain.getTotalReviews());
        entity.setTotalStudents(domain.getTotalStudents());
        entity.setFeatured(domain.isFeatured());
        entity.setAvailable(domain.isAvailable());
        entity.setUpdatedAt(domain.getUpdatedAt());
        // createdAt không update
    }
    
    private StudentAchievementEntity toAchievementEntity(StudentAchievement achievement, StudentEntity student) {
        if (achievement == null) {
            return null;
        }
        
        return StudentAchievementEntity.builder()
                .id(achievement.getId())
                .title(achievement.getTitle())
                .description(achievement.getDescription())
                .imageUrl(achievement.getImageUrl())
                .createdAt(achievement.getCreatedAt())
                .updatedAt(achievement.getUpdatedAt())
                .student(student)
                .build();
    }
    
    private StudentAchievement toAchievementDomain(StudentAchievementEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return StudentAchievement.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .imageUrl(entity.getImageUrl())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    public List<Student> toDomainList(List<StudentEntity> entities,
                                    List<StudentSubject> subjects,
                                    List<Grade> grades) {
        if (entities == null) {
            return new ArrayList<>();
        }
        return entities.stream()
                .map(e -> toDomain(e, subjects, grades))
                .collect(Collectors.toList());
    }
}