
package com.mimhus.user_module.application.service;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.*;
import com.mimhus.user_module.application.dto.tutor.UpdateRatingRequest;
import com.mimhus.user_module.application.dto.tutor.StudentSearchRequest;
import com.mimhus.user_module.application.dto.tutor.StudentUpdateRequest;
import com.mimhus.user_module.domain.model.*;
import com.mimhus.user_module.domain.repository.GradeRepository;
import com.mimhus.user_module.domain.repository.SubjectRepository;
import com.mimhus.user_module.domain.repository.StudentRepository;
import com.mimhus.user_module.infrastructure.persistence.entity.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;


    @Transactional(readOnly = true)
    public Student getStudentById(UserId userId) {
        return studentRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Student not found: " + userId));
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAllStudent();
    }

    @Transactional
    public void deleteStudent(String userId) {
        Student student = getStudentById(UserId.of(userId));
        studentRepository.deleteById(UserId.of(String.valueOf(student.getEntityId())));
        log.info("Deleted student with id {}", userId);
    }

    @Transactional
    public Student addSubject(UserId userId, AddSubjectRequest request) {
        Student student = getStudentById(userId);

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found: " + request.getSubjectId()));

        if (!subject.isActive()) {
            throw new RuntimeException("Subject is not active: " + subject.getName());
        }

        if (student.hasSubject(request.getSubjectId())) {
            throw new RuntimeException("Student already teaches this subject");
        }

        studentRepository.addSubject(
                student.getEntityId(),
                request.getSubjectId(),
                request.getProficiencyLevel(),
                request.getYearsOfExperience()
        );

        log.info("Added subject {} to student {}", subject.getName(), userId);

        return getStudentById(userId);
    }

    @Transactional
    public Student removeSubject(UserId userId, UUID subjectId) {
        Student student = getStudentById(userId);

        if (!student.hasSubject(subjectId)) {
            throw new RuntimeException("Student does not teach this subject");
        }

        studentRepository.removeSubject(student.getEntityId(), subjectId);

        log.info("Removed subject {} from student {}", subjectId, userId);

        return getStudentById(userId);
    }

    @Transactional
    public Student addGrade(UserId userId, AddGradeRequest request) {
        Student student = getStudentById(userId);

        Grade grade = gradeRepository.findById(request.getGradeId())
                .orElseThrow(() -> new RuntimeException("Grade not found: " + request.getGradeId()));

        if (!grade.isActive()) {
            throw new RuntimeException("Grade is not active: " + grade.getName());
        }

        if (student.hasGrade(request.getGradeId())) {
            throw new RuntimeException("Student already teaches this grade");
        }

        studentRepository.addGrade(student.getEntityId(), request.getGradeId());

        log.info("Added grade {} to student {}", grade.getName(), userId);

        return getStudentById(userId);
    }

    @Transactional
    public Student removeGrade(UserId userId, UUID gradeId) {
        Student student = getStudentById(userId);

        if (!student.hasGrade(gradeId)) {
            throw new RuntimeException("Student does not teach this grade");
        }

        studentRepository.removeGrade(student.getEntityId(), gradeId);

        log.info("Removed grade {} from student {}", gradeId, userId);

        return getStudentById(userId);
    }

    // ========== Search Operations ==========

    @Transactional(readOnly = true)
    public List<Student> searchStudents(StudentSearchRequest request) {
        Specification<StudentEntity> spec = (root, query, cb) -> null;

        if (request.getCity() != null && !request.getCity().isBlank()) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.equal(root.get("city"), request.getCity()));
        }

        if (request.getDistrict() != null && !request.getDistrict().isBlank()) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.equal(root.get("district"), request.getDistrict()));
        }

        if (request.getMinHourlyRate() != null) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.greaterThanOrEqualTo(root.get("hourlyRateMin"), request.getMinHourlyRate()));
        }

        if (request.getMaxHourlyRate() != null) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.lessThanOrEqualTo(root.get("hourlyRateMax"), request.getMaxHourlyRate()));
        }

        if (request.getMinRating() != null) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.greaterThanOrEqualTo(root.get("rating"), request.getMinRating()));
        }

        if (request.getMinExperience() != null) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.greaterThanOrEqualTo(root.get("teachingExperience"), request.getMinExperience()));
        }

        if (request.getIsFeatured() != null) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.equal(root.get("isFeatured"), request.getIsFeatured()));
        }

        if (request.getIsAvailable() != null) {
            spec = spec.and(
                    (root, query, cb)
                            -> cb.equal(root.get("isAvailable"), request.getIsAvailable()));
        }

        if (request.getIsVerified() != null) {
            spec = spec.and(
                    (root, query, cb) -> cb.equal(root.get("isVerified"), request.getIsVerified()));
        }

        if (request.getIsActive() != null) {
            spec = spec.and((root, query, cb)
                    -> cb.equal(root.get("isActive"), request.getIsActive()));
        }

        if (request.getSubjectIds() != null && !request.getSubjectIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> {
                assert query != null;
                query.distinct(true);
                // join tới StudentSubjectEntity
                var join = root.join("studentSubjects");
                return join.get("subjectId").in(request.getSubjectIds());
            });
        }

        if (request.getGradeIds() != null && !request.getGradeIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> {
                assert query != null;
                query.distinct(true);
                // join tới StudentGradeEntity
                var join = root.join("studentGrades");
                return join.get("gradeId").in(request.getGradeIds());
            });
        }

        //Lọc theo subject name
        if (request.getSubjectName() != null && !request.getSubjectName().isBlank()) {
            spec = spec.and((root, query, cb) -> {
                assert query != null;
                query.distinct(true);
                Join<StudentEntity, StudentSubjectEntity> join = root.join("studentSubjects", JoinType.INNER);
                Join<StudentSubjectEntity, SubjectEntity> subjectJoin = join.join("subject", JoinType.INNER);
                return cb.like(cb.lower(subjectJoin.get("name")),
                        "%" + request.getSubjectName().toLowerCase() + "%");
            });
        }

        //Lọc theo grade name
        if (request.getGradeName() != null && !request.getGradeName().isBlank()) {
            spec = spec.and((root, query, cb) -> {
                assert query != null;
                query.distinct(true);
                Join<StudentEntity, StudentGradeEntity> join = root.join("studentGrades", JoinType.INNER);
                Join<StudentGradeEntity, GradeEntity> gradeJoin = join.join("grade", JoinType.INNER);
                return cb.like(cb.lower(gradeJoin.get("name")),
                        "%" + request.getGradeName().toLowerCase() + "%");
            });
        }

        return studentRepository.findAll(spec);
    }

    @Transactional(readOnly = true)
    public List<Student> findStudentsBySubject(UUID subjectId) {
        return studentRepository.findBySubject(subjectId);
    }

    @Transactional(readOnly = true)
    public List<Student> findStudentsByGrade(UUID gradeId) {
        return studentRepository.findByGrade(gradeId);
    }

    @Transactional(readOnly = true)
    public List<Student> findStudentsByCity(String city) {
        return studentRepository.findByCity(city);
    }

    @Transactional(readOnly = true)
    public List<Student> findFeaturedStudents() {
        return studentRepository.findFeaturedStudents();
    }

    @Transactional(readOnly = true)
    public List<Student> findAvailableStudents() {
        return studentRepository.findAvailableStudents();
    }

    // ========== Statistics ==========

    @Transactional(readOnly = true)
    public long getTotalStudentCount() {
        return studentRepository.count();
    }

    @Transactional(readOnly = true)
    public long getStudentCountBySubject(UUID subjectId) {
        return studentRepository.countBySubject(subjectId);
    }

    @Transactional(readOnly = true)
    public long getStudentCountByGrade(UUID gradeId) {
        return studentRepository.countByGrade(gradeId);
    }

    @Transactional(readOnly = true)
    public long getStudentCountByCity(String city) {
        return studentRepository.countByCity(city);
    }

    // ========== Update Operations ==========

    @Transactional
    public Student updateProfile(UserId userId, UpdateProfileRequest request) {
        Student student = getStudentById(userId);
        studentRepository.updateProfile(student.getEntityId(),
                request.getBio(),
                request.getAddress(),
                request.getCity(),
                request.getDistrict());
        log.info("Updated profile for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateEducation(
            UserId userId,
            String educationLevel,
            String university,
            String major,
            Integer graduationYear) {

        Student student = getStudentById(userId);
        studentRepository.updateEducation(student.getEntityId(), educationLevel, university, major, graduationYear);
        log.info("Updated education for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateTeachingExperience(UserId userId, Integer years) {
        Student student = getStudentById(userId);
        studentRepository.updateTeachingExperience(student.getEntityId(), years);
        log.info("Updated teaching experience for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateHourlyRate(UserId userId, BigDecimal minRate, BigDecimal maxRate) {
        Student student = getStudentById(userId);
        studentRepository.updateHourlyRate(student.getEntityId(), minRate, maxRate);
        log.info("Updated hourly rate for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateAvailability(UserId userId, boolean isAvailable) {
        Student student = getStudentById(userId);
        studentRepository.updateAvailability(student.getEntityId(), isAvailable);
        log.info("Updated availability for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateFeaturedStatus(UserId userId, UpdateFeaturedStatusRequest request) {
        Student student = getStudentById(userId);
        studentRepository.updateFeaturedStatus(student.getEntityId(), request.isFeatured());
        log.info("Updated featured status for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateRatingStats(UserId userId, UpdateRatingRequest request) {
        Student student = getStudentById(userId);
        studentRepository.updateRatingStats(
                student.getEntityId(),
                request.getRating(),
                request.getTotalReviews(),
                request.getTotalStudents());
        log.info("Updated rating stats for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updatePhone(UserId userId, String phone) {
        Student student = getStudentById(userId);
        studentRepository.updatePhone(student.getEntityId(), phone);
        log.info("Updated phone for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateLocation(UserId userId, UpdateLocationRequest request) {
        Student student = getStudentById(userId);
        studentRepository.updateLocation(student.getEntityId(), request.getCity(), request.getDistrict());
        log.info("Updated location for student {}", userId);
        return getStudentById(userId);
    }

    @Transactional
    public Student updateStudentInfo(UserId userId, StudentUpdateRequest request) {
        Student student = getStudentById(userId);
        studentRepository.updateStudentInfo(student.getEntityId(), request);
        log.info("Updated student info for student {}", userId);
        return getStudentById(userId);
    }

    public Student getStudentOrThrow(UserId of) {
        return studentRepository.findById(of)
                .orElseThrow(() -> new RuntimeException("Student cannot found"));
    }
}