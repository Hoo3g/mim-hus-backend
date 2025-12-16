// application/dto/response/SubjectResponse.java
package com.mimhus.user_module.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class SubjectResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String category;
    private boolean isActive;
    private Integer displayOrder;
}