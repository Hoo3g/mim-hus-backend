package com.example.demo.service;

import com.example.demo.dto.StudentProfileDTO;
import com.example.demo.entity.StudentProfile;
import com.example.demo.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentProfileService {
    
    private final StudentProfileRepository studentProfileRepository;
    
    public List<StudentProfileDTO> getAllStudents() {
        return studentProfileRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public StudentProfileDTO getStudentById(UUID id) {
        StudentProfile student = studentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
        return convertToDTO(student);
    }
    
    private StudentProfileDTO convertToDTO(StudentProfile student) {
        UUID userId = null;
        String email = null;
        if (student.getUser() != null) {
            userId = student.getUser().getId();
            email = student.getUser().getEmail();
        }
        
        return StudentProfileDTO.builder()
                .id(student.getId())
                .fullName(student.getFullName())
                .avatarUrl(student.getAvatarUrl())
                .title(student.getTitle())
                .bio(student.getBio())
                .phone(student.getPhone())
                .skills(student.getSkills())
                .education(student.getEducation())
                .gender(student.getGender())
                .createdAt(student.getCreatedAt())
                .userId(userId)
                .email(email)
                .build();
    }
}
