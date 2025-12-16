// application/dto/response/GradeResponse.java
package com.mimhus.user_module.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class GradeResponse {
    private UUID id;
    private String code;
    private String name;
    private String level;
    private boolean isActive;
    private Integer displayOrder;
}