// domain/repository/StudentRepository.java
package com.mimhus.user_module.domain.repository;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.tutor.StudentUpdateRequest;
import com.mimhus.user_module.domain.model.ProficiencyLevel;
import com.mimhus.user_module.domain.model.Student;
import com.mimhus.user_module.infrastructure.persistence.entity.StudentEntity;
import com.mimhus.user_module.infrastructure.persistence.mapper.StudentSearchFilter;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository {
    // ========== Basic CRUD ==========

    Student save(Student student);
    Optional<Student> findById(UserId userId);
    Optional<Student> findByEmail(String email);
    Optional<Student> findByPhone(String phone);

    boolean existsById(UserId userId);
    void deleteById(UserId userId);
    List<Student> findAllStudent();

    // ========== UPDATE Operations ==========

    /**
     * Update basic profile information
     */
    void updateProfile(UUID studentEntityId, String bio, String address,
                       String city, String district);

    /**
     * Update education information
     */
    void updateEducation(UUID studentEntityId, String educationLevel,
                         String university, String major, Integer graduationYear);

    /**
     * Update teaching experience
     */
    void updateTeachingExperience(UUID studentEntityId, Integer years);

    /**
     * Update hourly rate range
     */
    void updateHourlyRate(UUID studentEntityId, BigDecimal minRate, BigDecimal maxRate);

    /**
     * Update availability status
     */
    void updateAvailability(UUID studentEntityId, boolean isAvailable);

    /**
     * Update featured status (admin only)
     */
    void updateFeaturedStatus(UUID studentEntityId, boolean isFeatured);

    /**
     * Update rating and reviews (calculated from booking reviews)
     */
    void updateRatingStats(UUID studentEntityId, BigDecimal rating,
                           Integer totalReviews, Integer totalStudents);

    /**
     * Update phone number
     */
    void updatePhone(UUID studentEntityId, String phone);

    /**
     * Update location (city and district together)
     */
    void updateLocation(UUID studentEntityId, String city, String district);

    /**
     * Batch update - update multiple fields at once
     */
    void updateStudentInfo(UUID studentEntityId, StudentUpdateRequest request);

    // ========== Search by Subject/Grade (UUID - Master Data) ==========

    /**
     * Tìm students theo subject ID
     */
    List<Student> findBySubject(UUID subjectId);

    /**
     * Tìm students theo grade ID
     */
    List<Student> findByGrade(UUID gradeId);

    /**
     * Tìm students theo nhiều subjects
     */
    List<Student> findBySubjects(List<UUID> subjectIds);

    /**
     * Tìm students theo nhiều grades
     */
    List<Student> findByGrades(List<UUID> gradeIds);

    /**
     * Search students với filters
     */
    List<Student> searchStudents(UUID subjectId, UUID gradeId, String city);

    // ========== Subject Management ==========

    void addSubject(UUID studentEntityId, UUID subjectId, ProficiencyLevel level,
                    Integer yearsOfExperience);
    void removeSubject(UUID studentEntityId, UUID subjectId);

    /**
     * Update proficiency level for existing subject
     */
    void updateSubjectProficiency(UUID studentEntityId, UUID subjectId,
                                  ProficiencyLevel level);

    /**
     * Update years of experience for existing subject
     */
    void updateSubjectExperience(UUID studentEntityId, UUID subjectId,
                                 Integer yearsOfExperience);

    boolean hasSubject(UUID studentEntityId, UUID subjectId);

    // ========== Grade Management ==========

    void addGrade(UUID studentEntityId, UUID gradeId);
    void removeGrade(UUID studentEntityId, UUID gradeId);

    boolean hasGrade(UUID studentEntityId, UUID gradeId);

    // ========== Search by Location ==========

    List<Student> findByCity(String city);
    List<Student> findByDistrict(String district);
    List<Student> findByCityAndDistrict(String city, String district);

    // ========== Search by Price ==========

    List<Student> findByHourlyRateRange(BigDecimal minRate, BigDecimal maxRate);

    // ========== Search by Status ==========

    List<Student> findFeaturedStudents();
    List<Student> findAvailableStudents();
    List<Student> findActiveStudents();
    List<Student> findVerifiedStudents();

    // ========== Search by Rating/Experience ==========

    List<Student> findByMinimumRating(BigDecimal minRating);
    List<Student> findByMinimumExperience(Integer minYears);

    // ========== Advanced Filtering ==========

    /**
     * Tìm students theo nhiều filters
     */
    List<Student> findByFilters(StudentSearchFilter filter);

    // ========== Statistics ==========

    long count();
    long countBySubject(UUID subjectId);
    long countByGrade(UUID gradeId);
    long countByCity(String city);

    List<Student> findAll(Specification<StudentEntity> spec);
}