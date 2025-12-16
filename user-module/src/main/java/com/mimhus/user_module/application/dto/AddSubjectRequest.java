// application/dto/request/AddSubjectRequest.java
package com.mimhus.user_module.application.dto;

import com.mimhus.user_module.domain.model.ProficiencyLevel;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AddSubjectRequest {
    
    @NotNull(message = "Subject ID is required")
    private UUID subjectId;
    
    private ProficiencyLevel proficiencyLevel;
    
    private Integer yearsOfExperience;
}