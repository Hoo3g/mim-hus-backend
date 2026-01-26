package com.example.demo.service;

import com.example.demo.dto.StudentPostDTO;
import com.example.demo.entity.StudentPost;
import com.example.demo.repository.StudentPostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentPostService {
    
    private final StudentPostRepository studentPostRepository;
    
    public List<StudentPostDTO> getAllPosts() {
        return studentPostRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public StudentPostDTO getPostById(UUID id) {
        StudentPost post = studentPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student post not found with id: " + id));
        return convertToDTO(post);
    }
    
    public List<StudentPostDTO> getActivePosts() {
        return studentPostRepository.findByStatus("active").stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private StudentPostDTO convertToDTO(StudentPost post) {
        StudentPostDTO.StudentInfoDTO studentInfo = null;
        if (post.getStudent() != null) {
            studentInfo = StudentPostDTO.StudentInfoDTO.builder()
                    .id(post.getStudent().getId())
                    .fullName(post.getStudent().getFullName())
                    .avatarUrl(post.getStudent().getAvatarUrl())
                    .title(post.getStudent().getTitle())
                    .build();
        }
        
        return StudentPostDTO.builder()
                .id(post.getId())
                .title(post.getTitle())
                .description(post.getDescription())
                .expectedSalary(post.getExpectedSalary())
                .status(post.getStatus())
                .createdAt(post.getCreatedAt())
                .student(studentInfo)
                .build();
    }
}
