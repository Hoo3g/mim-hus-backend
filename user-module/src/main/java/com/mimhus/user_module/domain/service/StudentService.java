package com.mimhus.user_module.domain.service;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Student;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentService {

    Student createStudent(Student student);
    Student updateStudent(Student student);
    Optional<Student> getStudentById(UserId userId);

    void deleteStudent(UserId userId);

    Student updateRating(UserId userId, double newRating);
    Student incrementStudentCount(UserId userId);
    Student decrementStudentCount(UserId userId);
    Student updateAvailability(UserId userId, boolean isAvailable);
    Student updateFeaturedStatus(UserId userId, boolean isFeatured);
    Student updateHourlyRate(UserId userId, BigDecimal minRate, BigDecimal maxRate);

    Student addSubject(UserId userId, String subject);

    Student addSubject(UserId userId,
                     UUID subjectId,
                     String customSubjectName,
                     String proficiencyLevel,
                     Integer yearsOfExperience);

    Student removeSubject(UserId userId, String subject);

    Student addGrade(UserId userId, String grade);
    Student removeGrade(UserId userId, String grade);

    Student updateBio(UserId userId, String bio);

    Student updateAddress(UserId userId, String address, String city, String district);

    List<Student> searchStudents(
            List<String> subjects,
            List<String> grades,
            String city,
            String district,
            BigDecimal minRate,
            BigDecimal maxRate,
            Double minRating,
            Boolean isFeatured,
            Boolean isAvailable,
            Boolean isVerified
    );

    List<Student> getFeaturedStudents();
    List<Student> getAvailableStudents();
    List<Student> getStudentsByExperience(int year);
    List<Student> getTopRatedStudents(double minRating);

    List<Student> getStudentsBySubject(String subject);

    List<Student> getStudentsByGrade(String grade);

    List<Student> getStudentsByCity(String city);

    List<Student> getStudentsByPriceRange(BigDecimal minRate, BigDecimal maxRate);

    List<Student> getVerifiedStudents();

    /**
     * Kiểm tra Student có đủ điều kiện Featured không
     * Điều kiện: verified, active, không bị lock, rating >= 4.5,
     * có ít nhất 10 reviews và 5 students
     */
    boolean isEligibleForFeatured(UserId userId);
    
    /**
     * Kiểm tra Student có thể nhận học sinh mới không
     */
    boolean canAcceptNewStudents(UserId userId);
    
    /**
     * Validate thông tin Student
     */
    void validateStudent(Student student);
    
    /**
     * Validate hourly rates
     */
    void validateHourlyRates(BigDecimal minRate, BigDecimal maxRate);

    int calculateAge(UserId userId);

    long countAllStudents();
    
    /**
     * Đếm Students theo subject
     */
    long countBySubject(String subject);
    
    /**
     * Đếm Featured Students
     */
    long countFeaturedStudents();
    
    /**
     * Đếm Available Students
     */
    long countAvailableStudents();
}