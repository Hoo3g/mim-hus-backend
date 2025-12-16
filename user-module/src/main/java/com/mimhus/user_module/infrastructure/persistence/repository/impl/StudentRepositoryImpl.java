// infrastructure/persistence/repository/impl/StudentRepositoryImpl.java
package com.mimhus.user_module.infrastructure.persistence.repository.impl;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.tutor.StudentUpdateRequest;
import com.mimhus.user_module.domain.model.*;
import com.mimhus.user_module.domain.repository.StudentRepository;
import com.mimhus.user_module.infrastructure.persistence.entity.*;
import com.mimhus.user_module.infrastructure.persistence.mapper.*;
import com.mimhus.user_module.infrastructure.persistence.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Slf4j
public class StudentRepositoryImpl implements StudentRepository {

    private final StudentJpaRepository studentJpaRepository;
    private final StudentSubjectJpaRepository studentSubjectJpaRepository;
    private final StudentGradeJpaRepository studentGradeJpaRepository;
    private final SubjectJpaRepository subjectJpaRepository;
    private final GradeJpaRepository gradeJpaRepository;

    private final StudentMapper studentMapper;
    private final SubjectMapper subjectMapper;
    private final GradeMapper gradeMapper;

    // ========== Basic CRUD ==========

    @Override
    @Transactional
    public Student save(Student student) {
        Optional<StudentEntity> existingEntity = studentJpaRepository.findByUserId(
                UUID.fromString(student.getUserId().value())
        );

        StudentEntity studentEntity;

        if (existingEntity.isPresent()) {
            // UPDATE
            studentEntity = existingEntity.get();
            studentMapper.updateEntity(student, studentEntity);
        } else {
            // INSERT
            studentEntity = studentMapper.toEntity(student);
        }

        StudentEntity savedEntity = studentJpaRepository.save(studentEntity);

        // Update subjects if provided
        if (student.getSubjects() != null) {
            studentSubjectJpaRepository.deleteByStudentId(savedEntity.getId());

            List<StudentSubjectEntity> subjectEntities = student.getSubjects().stream()
                    .map(ts -> StudentSubjectEntity.builder()
                            .studentId(savedEntity.getId())
                            .subjectId(ts.getSubject().getId())
                            .proficiencyLevel(ts.getProficiencyLevel() != null
                                    ? ts.getProficiencyLevel().name()
                                    : null)
                            .yearsOfExperience(ts.getYearsOfExperience())
                            .build())
                    .toList();

            studentSubjectJpaRepository.saveAll(subjectEntities);
        }

        // Update grades if provided
        if (student.getGrades() != null) {
            studentGradeJpaRepository.deleteByStudentId(savedEntity.getId());

            List<StudentGradeEntity> gradeEntities = student.getGrades().stream()
                    .map(grade -> StudentGradeEntity.builder()
                            .studentId(savedEntity.getId())
                            .gradeId(grade.getId())
                            .build())
                    .toList();

            studentGradeJpaRepository.saveAll(gradeEntities);
        }

        return findById(student.getUserId()).orElseThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findById(UserId userId) {
        return studentJpaRepository.findByUserId(UUID.fromString(userId.value()))
                .map(entity -> {
                    List<StudentSubject> subjects = loadStudentSubjects(entity.getId());
                    List<Grade> grades = loadStudentGrades(entity.getId());
                    return studentMapper.toDomain(entity, subjects, grades);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findByEmail(String email) {
        return studentJpaRepository.findByEmail(email)
                .map(entity -> {
                    List<StudentSubject> subjects = loadStudentSubjects(entity.getId());
                    List<Grade> grades = loadStudentGrades(entity.getId());
                    return studentMapper.toDomain(entity, subjects, grades);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findByPhone(String phone) {
        return studentJpaRepository.findByPhone(phone)
                .map(entity -> {
                    List<StudentSubject> subjects = loadStudentSubjects(entity.getId());
                    List<Grade> grades = loadStudentGrades(entity.getId());
                    return studentMapper.toDomain(entity, subjects, grades);
                });
    }

    @Override
    public boolean existsById(UserId userId) {
        return studentJpaRepository.existsByUserId(UUID.fromString(userId.value()));
    }

    @Override
    @Transactional
    public void deleteById(UserId userId) {
        Optional<StudentEntity> studentEntity = studentJpaRepository.findByUserId(UUID.fromString(userId.value()));
        studentEntity.ifPresent(studentJpaRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findAllStudent() {
        return studentJpaRepository.findAll().stream()
                .map(entity -> {
                    List<StudentSubject> subjects = loadStudentSubjects(entity.getId());
                    List<Grade> grades = loadStudentGrades(entity.getId());
                    return studentMapper.toDomain(entity, subjects, grades);
                })
                .toList();
    }

    @Override
    @Transactional
    public void updateProfile(UUID studentEntityId, String bio, String address, String city, String district) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setBio(bio);
            student.setAddress(address);
            student.setCity(city);
            student.setDistrict(district);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateEducation(UUID studentEntityId, String educationLevel, String university, String major, Integer graduationYear) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setEducationLevel(educationLevel);
            student.setUniversity(university);
            student.setMajor(major);
            student.setGraduationYear(graduationYear);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateTeachingExperience(UUID studentEntityId, Integer years) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setTeachingExperience(years);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateHourlyRate(UUID studentEntityId, BigDecimal minRate, BigDecimal maxRate) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setHourlyRateMin(minRate);
            student.setHourlyRateMax(maxRate);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateAvailability(UUID studentEntityId, boolean isAvailable) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setAvailable(isAvailable);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateFeaturedStatus(UUID studentEntityId, boolean isFeatured) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setFeatured(isFeatured);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateRatingStats(UUID studentEntityId, BigDecimal rating, Integer totalReviews, Integer totalStudents) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setRating(rating);
            student.setTotalReviews(totalReviews);
            student.setTotalStudents(totalStudents);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updatePhone(UUID studentEntityId, String phone) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setPhone(phone);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateLocation(UUID studentEntityId, String city, String district) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setCity(city);
            student.setDistrict(district);
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }

    @Override
    @Transactional
    public void updateStudentInfo(UUID studentEntityId, StudentUpdateRequest request) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            if (request.getBio() != null) student.setBio(request.getBio());
            if (request.getAddress() != null) student.setAddress(request.getAddress());
            if (request.getCity() != null) student.setCity(request.getCity());
            if (request.getDistrict() != null) student.setDistrict(request.getDistrict());
            if (request.getEducationLevel() != null) student.setEducationLevel(request.getEducationLevel());
            if (request.getUniversity() != null) student.setUniversity(request.getUniversity());
            if (request.getMajor() != null) student.setMajor(request.getMajor());
            if (request.getGraduationYear() != null) student.setGraduationYear(request.getGraduationYear());
            if (request.getTeachingExperience() != null) student.setTeachingExperience(request.getTeachingExperience());
            if (request.getHourlyRateMin() != null) student.setHourlyRateMin(request.getHourlyRateMin());
            if (request.getHourlyRateMax() != null) student.setHourlyRateMax(request.getHourlyRateMax());
            if (request.getIsAvailable() != null) student.setAvailable(request.getIsAvailable());
            if (request.getPhone() != null) student.setPhone(request.getPhone());

            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }


    @Override
    @Transactional(readOnly = true)
    public List<Student> findBySubject(UUID subjectId) {
        List<UUID> studentIds = studentSubjectJpaRepository.findStudentIdsBySubjectId(subjectId);
        return loadStudentsByIds(studentIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByGrade(UUID gradeId) {
        List<UUID> studentIds = studentGradeJpaRepository.findStudentIdsByGradeId(gradeId);
        return loadStudentsByIds(studentIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findBySubjects(List<UUID> subjectIds) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return List.of();
        }

        List<UUID> studentIds = studentSubjectJpaRepository.findStudentIdsBySubjectIdIn(subjectIds);
        return loadStudentsByIds(studentIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByGrades(List<UUID> gradeIds) {
        if (gradeIds == null || gradeIds.isEmpty()) {
            return List.of();
        }

        List<UUID> studentIds = studentGradeJpaRepository.findStudentIdsByGradeIdIn(gradeIds);
        return loadStudentsByIds(studentIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> searchStudents(UUID subjectId, UUID gradeId, String city) {
        return studentJpaRepository.searchStudents(subjectId, gradeId, city).stream()
                .map(entity -> {
                    List<StudentSubject> subjects = loadStudentSubjects(entity.getId());
                    List<Grade> grades = loadStudentGrades(entity.getId());
                    return studentMapper.toDomain(entity, subjects, grades);
                })
                .toList();
    }

    // ========== Subject Management ==========

    @Override
    @Transactional
    public void addSubject(UUID studentEntityId, UUID subjectId, ProficiencyLevel level, Integer yearsOfExperience) {
        if (studentSubjectJpaRepository.existsByStudentIdAndSubjectId(studentEntityId, subjectId)) {
            log.warn("Subject {} already exists for student {}", subjectId, studentEntityId);
            return;
        }

        if (!subjectJpaRepository.existsById(subjectId)) {
            throw new IllegalArgumentException("Subject not found: " + subjectId);
        }

        StudentSubjectEntity entity = StudentSubjectEntity.builder()
                .studentId(studentEntityId)
                .subjectId(subjectId)
                .proficiencyLevel(level != null ? level.name() : null)
                .yearsOfExperience(yearsOfExperience)
                .build();

        studentSubjectJpaRepository.save(entity);
        updateStudentTimestamp(studentEntityId);
    }

    @Override
    @Transactional
    public void removeSubject(UUID studentEntityId, UUID subjectId) {
        studentSubjectJpaRepository.deleteByStudentIdAndSubjectId(studentEntityId, subjectId);
        updateStudentTimestamp(studentEntityId);
    }

    @Override
    public void updateSubjectProficiency(UUID studentEntityId, UUID subjectId, ProficiencyLevel level) {

    }

    @Override
    public void updateSubjectExperience(UUID studentEntityId, UUID subjectId, Integer yearsOfExperience) {

    }

    @Override
    public boolean hasSubject(UUID studentEntityId, UUID subjectId) {
        return studentSubjectJpaRepository.existsByStudentIdAndSubjectId(studentEntityId, subjectId);
    }

    // ========== Grade Management ==========

    @Override
    @Transactional
    public void addGrade(UUID studentEntityId, UUID gradeId) {
        if (studentGradeJpaRepository.existsByStudentIdAndGradeId(studentEntityId, gradeId)) {
            log.warn("Grade {} already exists for student {}", gradeId, studentEntityId);
            return;
        }

        if (!gradeJpaRepository.existsById(gradeId)) {
            throw new IllegalArgumentException("Grade not found: " + gradeId);
        }

        StudentGradeEntity entity = StudentGradeEntity.builder()
                .studentId(studentEntityId)
                .gradeId(gradeId)
                .build();

        studentGradeJpaRepository.save(entity);
        updateStudentTimestamp(studentEntityId);
    }

    @Override
    @Transactional
    public void removeGrade(UUID studentEntityId, UUID gradeId) {
        studentGradeJpaRepository.deleteByStudentIdAndGradeId(studentEntityId, gradeId);
        updateStudentTimestamp(studentEntityId);
    }

    @Override
    public boolean hasGrade(UUID studentEntityId, UUID gradeId) {
        return studentGradeJpaRepository.existsByStudentIdAndGradeId(studentEntityId, gradeId);
    }

    // ========== Search by Location ==========

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByCity(String city) {
        return studentJpaRepository.findByCity(city).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByDistrict(String district) {
        return studentJpaRepository.findByDistrict(district).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByCityAndDistrict(String city, String district) {
        return studentJpaRepository.findByCityAndDistrict(city, district).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    // ========== Search by Price ==========

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByHourlyRateRange(BigDecimal minRate, BigDecimal maxRate) {
        return studentJpaRepository.findByHourlyRateRange(minRate, maxRate).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    // ========== Search by Status ==========

    @Override
    @Transactional(readOnly = true)
    public List<Student> findFeaturedStudents() {
        return studentJpaRepository.findByIsFeaturedTrue().stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findAvailableStudents() {
        return studentJpaRepository.findByIsAvailableTrue().stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findActiveStudents() {
        return studentJpaRepository.findByIsActiveTrue().stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findVerifiedStudents() {
        return studentJpaRepository.findByIsVerifiedTrue().stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    // ========== Search by Rating/Experience ==========

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByMinimumRating(BigDecimal minRating) {
        return studentJpaRepository.findByRatingGreaterThanEqual(minRating).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByMinimumExperience(Integer minYears) {
        return studentJpaRepository.findByTeachingExperienceGreaterThanEqual(minYears).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    // ========== Advanced Filtering ==========

    @Override
    @Transactional(readOnly = true)
    public List<Student> findByFilters(StudentSearchFilter filter) {
        return studentJpaRepository.findByFilters(
                        filter.getSubjectIds(),
                        filter.getGradeIds(),
                        filter.getCity(),
                        filter.getDistrict(),
                        filter.getMinRate(),
                        filter.getMaxRate(),
                        filter.getMinRating(),
                        filter.getMinExperience(),
                        filter.getIsFeatured(),
                        filter.getIsAvailable(),
                        filter.getIsVerified(),
                        filter.getIsActive()
                ).stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    // ========== Statistics ==========

    @Override
    public long count() {
        return studentJpaRepository.count();
    }

    @Override
    public long countBySubject(UUID subjectId) {
        return studentSubjectJpaRepository.countBySubjectId(subjectId);
    }

    @Override
    public long countByGrade(UUID gradeId) {
        return studentGradeJpaRepository.countByGradeId(gradeId);
    }

    @Override
    public long countByCity(String city) {
        return studentJpaRepository.countByCity(city);
    }

    @Override
    public List<Student> findAll(Specification<StudentEntity> spec) {
        return studentJpaRepository.findAll(spec)
                .stream()
                .map(this::loadStudentWithRelations)
                .toList();
    }

    // ========== Private Helper Methods ==========

    private List<Student> loadStudentsByIds(List<UUID> studentIds) {
        return studentIds.stream()
                .map(studentJpaRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(this::loadStudentWithRelations)
                .toList();
    }

    private Student loadStudentWithRelations(StudentEntity entity) {
        List<StudentSubject> subjects = loadStudentSubjects(entity.getId());
        List<Grade> grades = loadStudentGrades(entity.getId());
        return studentMapper.toDomain(entity, subjects, grades);
    }

    private List<StudentSubject> loadStudentSubjects(UUID studentEntityId) {
        return studentSubjectJpaRepository.findByStudentId(studentEntityId).stream()
                .map(ts -> {
                    Subject subject = subjectJpaRepository.findById(ts.getSubjectId())
                            .map(subjectMapper::toDomain)
                            .orElse(null);

                    if (subject == null) {
                        log.warn("Subject {} not found for student {}", ts.getSubjectId(), studentEntityId);
                        return null;
                    }

                    return StudentSubject.builder()
                            .subject(subject)
                            .proficiencyLevel(ts.getProficiencyLevel() != null
                                    ? ProficiencyLevel.valueOf(ts.getProficiencyLevel())
                                    : null)
                            .yearsOfExperience(ts.getYearsOfExperience())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
    }

    private List<Grade> loadStudentGrades(UUID studentEntityId) {
        return studentGradeJpaRepository.findByStudentId(studentEntityId).stream()
                .map(tg -> gradeJpaRepository.findById(tg.getGradeId())
                        .map(gradeMapper::toDomain)
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }

    private void updateStudentTimestamp(UUID studentEntityId) {
        studentJpaRepository.findById(studentEntityId).ifPresent(student -> {
            student.setUpdatedAt(Instant.now());
            studentJpaRepository.save(student);
        });
    }
}