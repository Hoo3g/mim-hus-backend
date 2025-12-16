package com.mimhus.notification_module.composer.adapter.out;

import com.mimhus.notification_module.composer.domain.model.Recipient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class StudentFinderClient {

    private final RestTemplate restTemplate;
    private final String studentServiceUrl;

    public StudentFinderClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.studentServiceUrl = "http://localhost:8083/api/v1/students/search";
    }

    public List<Recipient> findMatchingStudents(String subjectName, String gradeName) {
        Map<String, Object> requestBody = Map.of(
                "subjectName", subjectName,
                "gradeName", gradeName
        );

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, httpHeaders);

        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    studentServiceUrl,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            Map<String, Object> body = response.getBody();
            if (body == null || !body.containsKey("payload")) return List.of();

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> students = (List<Map<String, Object>>) body.get("payload");

            return students.stream()
                    .map(this::mapToRecipient)
                    .toList();

        } catch (Exception e) {
            System.err.println("Error fetching students: " + e.getMessage());
            return List.of();
        }
    }

    private Recipient mapToRecipient(Map<String, Object> studentData) {
        return Recipient.builder()
                .userId((String) studentData.get("userId"))
                .email((String) studentData.get("email"))
                .phoneNumber((String) studentData.get("phone"))
                .name((String) studentData.get("fullName"))
                .build();
    }
}
