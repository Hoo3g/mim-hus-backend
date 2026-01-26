package com.example.demo.controller;

import com.example.demo.dto.StudentProfileDTO;
import com.example.demo.service.StudentProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentProfileService studentProfileService;

    @GetMapping
    public List<StudentProfileDTO> getAllStudents() {
        return studentProfileService.getAllStudents();
    }

    @GetMapping("/{id}")
    public StudentProfileDTO getStudentById(@PathVariable UUID id) {
        return studentProfileService.getStudentById(id);
    }
}
