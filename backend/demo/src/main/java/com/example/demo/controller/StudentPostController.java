package com.example.demo.controller;

import com.example.demo.dto.StudentPostDTO;
import com.example.demo.service.StudentPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student-posts")
@RequiredArgsConstructor
public class StudentPostController {

    private final StudentPostService studentPostService;

    @GetMapping
    public List<StudentPostDTO> getAllPosts() {
        return studentPostService.getAllPosts();
    }

    @GetMapping("/{id}")
    public StudentPostDTO getPostById(@PathVariable UUID id) {
        return studentPostService.getPostById(id);
    }
    
    @GetMapping("/active")
    public List<StudentPostDTO> getActivePosts() {
        return studentPostService.getActivePosts();
    }
}
