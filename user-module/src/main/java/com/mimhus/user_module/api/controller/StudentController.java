package com.mimhus.user_module.api.controller;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import com.mimhus.user_module.application.dto.*;
import com.mimhus.user_module.application.dto.student.*;
import com.mimhus.user_module.application.service.StudentService;
import com.mimhus.user_module.domain.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    
    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudent(@PathVariable("studentId") String studentId) {
        Student response = studentService.getStudentById(UserId.of(studentId));
        return ResponseEntity.ok(ApiResponse.success(toResponse(response)));
    }
    
    @DeleteMapping("/{studentId}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable("studentId") String studentId) {
        studentService.deleteStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success());
    }
    
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> searchStudents(
            @RequestBody StudentSearchRequest request
    ) {
        List<StudentResponse> response = studentService.searchStudents(request)
                .stream()
                .map(this::toResponse).toList();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{userId}/subjects")
    public ResponseEntity<StudentResponse> addSubject(
            @PathVariable(value = "userId") UUID userId,
            @Valid @RequestBody AddSubjectRequest request
    ) {
        Student student = studentService.addSubject(UserId.of(String.valueOf(userId)), request);
        return ResponseEntity.ok(toResponse(student));
    }

    @DeleteMapping("/{userId}/subjects/{subjectId}")
    public ResponseEntity<StudentResponse> removeSubject(
            @PathVariable("userId") UUID userId,
            @PathVariable("subjectId") UUID subjectId
    ) {
        Student student = studentService.removeSubject(UserId.of(String.valueOf(userId)), subjectId);
        return ResponseEntity.ok(toResponse(student));
    }

    @GetMapping("/{userId}/subjects")
    public ResponseEntity<List<StudentSubjectResponse>> getStudentSubjects(
            @PathVariable("userId") UUID userId
    ) {
        Student student = studentService.getStudentOrThrow(UserId.of(String.valueOf(userId)));

        List<StudentSubjectResponse> subjects = student.getSubjects().stream()
                .map(ts -> StudentSubjectResponse.builder()
                        .subject(SubjectResponse.builder()
                                .id(ts.getSubject().getId())
                                .code(ts.getSubject().getCode())
                                .name(ts.getSubject().getName())
                                .category(ts.getSubject().getCategory())
                                .build())
                        .proficiencyLevel(ts.getProficiencyLevel() != null
                                ? ts.getProficiencyLevel().name()
                                : null)
                        .yearsOfExperience(ts.getYearsOfExperience())
                        .build())
                .toList();

        return ResponseEntity.ok(subjects);
    }

    // ========== Grade Management ==========

    @PostMapping("/{userId}/grades")
    public ResponseEntity<StudentResponse> addGrade(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody AddGradeRequest request
    ) {
        Student student = studentService.addGrade(UserId.of(String.valueOf(userId)), request);
        return ResponseEntity.ok(toResponse(student));
    }

    @DeleteMapping("/{userId}/grades/{gradeId}")
    public ResponseEntity<StudentResponse> removeGrade(
            @PathVariable("userId") UUID userId,
            @PathVariable("gradeId") UUID gradeId
    ) {
        Student student = studentService.removeGrade(UserId.of(String.valueOf(userId)), gradeId);
        return ResponseEntity.ok(toResponse(student));
    }

    @GetMapping("/{userId}/grades")
    public ResponseEntity<List<GradeResponse>> getStudentGrades(
            @PathVariable("userId") UUID userId
    ) {
        Student student = studentService.getStudentOrThrow(UserId.of(String.valueOf(userId)));

        List<GradeResponse> grades = student.getGrades().stream()
                .map(grade -> GradeResponse.builder()
                        .id(grade.getId())
                        .code(grade.getCode())
                        .name(grade.getName())
                        .level(grade.getLevel())
                        .isActive(grade.isActive())
                        .displayOrder(grade.getDisplayOrder())
                        .build())
                .toList();

        return ResponseEntity.ok(grades);
    }

    // ========== Update Student Info ==========

    @PatchMapping("/{userId}/profile")
    public ResponseEntity<StudentResponse> updateProfile(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        Student student = studentService.updateProfile(UserId.of(userId.toString()), request);
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/education")
    public ResponseEntity<StudentResponse> updateEducation(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateEducationRequest request
    ) {
        Student student = studentService.updateEducation(
                UserId.of(userId.toString()),
                request.getEducationLevel(),
                request.getUniversity(),
                request.getMajor(),
                request.getGraduationYear());

        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/experience")
    public ResponseEntity<StudentResponse> updateTeachingExperience(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateTeachingExperienceRequest request
    ) {
        Student student = studentService.updateTeachingExperience(UserId.of(userId.toString()), request.getYear());
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/hourly-rate")
    public ResponseEntity<StudentResponse> updateHourlyRate(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateHourlyRateRequest request
    ) {
        Student student = studentService.updateHourlyRate(
                UserId.of(userId.toString()),
                request.getMinRate(),
                request.getMaxRate());

        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/availability")
    public ResponseEntity<StudentResponse> updateAvailability(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateAvailabilityRequest request
    ) {
        Student student = studentService.updateAvailability(UserId.of(userId.toString()), request.isAvailable());
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/featured")
    public ResponseEntity<StudentResponse> updateFeaturedStatus(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateFeaturedStatusRequest request
    ) {
        Student student = studentService.updateFeaturedStatus(UserId.of(userId.toString()), request);
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/rating-stats")
    public ResponseEntity<StudentResponse> updateRatingStats(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateRatingRequest request
    ) {
        Student student = studentService.updateRatingStats(
                UserId.of(userId.toString()), request);
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/phone")
    public ResponseEntity<StudentResponse> updatePhone(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdatePhoneRequest request
    ) {
        Student student = studentService.updatePhone(UserId.of(userId.toString()), request.getPhone());
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/location")
    public ResponseEntity<StudentResponse> updateLocation(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody UpdateLocationRequest request
    ) {
        Student student = studentService.updateLocation(UserId.of(userId.toString()), request);
        return ResponseEntity.ok(toResponse(student));
    }

    @PatchMapping("/{userId}/info")
    public ResponseEntity<StudentResponse> updateStudentInfo(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody StudentUpdateRequest request
    ) {
        Student student = studentService.updateStudentInfo(UserId.of(userId.toString()), request);
        return ResponseEntity.ok(toResponse(student));
    }


    // ========== Helper Methods ==========

    private StudentResponse toResponse(Student student) {
        return StudentResponse.builder()
                .userId(UUID.fromString(student.getUserId().value()))
                .fullName(student.getFullName())
                .email(student.getEmail())
                .phone(student.getPhone())
                .avatarUrl(student.getAvatarUrl())
                .bio(student.getBio())
                .city(student.getCity())
                .district(student.getDistrict())
                .rating(student.getRating())
                .totalReviews(student.getTotalReviews())
                .hourlyRateMin(student.getHourlyRateMin())
                .hourlyRateMax(student.getHourlyRateMax())
                .subjects(student.getSubjects().stream()
                        .map(ts -> StudentSubjectResponse.builder()
                                .subject(SubjectResponse.builder()
                                        .id(ts.getSubject().getId())
                                        .code(ts.getSubject().getCode())
                                        .name(ts.getSubject().getName())
                                        .category(ts.getSubject().getCategory())
                                        .build())
                                .proficiencyLevel(ts.getProficiencyLevel() != null
                                        ? ts.getProficiencyLevel().name()
                                        : null)
                                .yearsOfExperience(ts.getYearsOfExperience())
                                .build())
                        .toList())
                .grades(student.getGrades().stream()
                        .map(grade -> GradeResponse.builder()
                                .id(grade.getId())
                                .code(grade.getCode())
                                .name(grade.getName())
                                .level(grade.getLevel())
                                .build())
                        .toList())
                .build();
    }
}