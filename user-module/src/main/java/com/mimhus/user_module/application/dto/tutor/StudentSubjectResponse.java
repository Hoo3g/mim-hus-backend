// application/dto/response/StudentSubjectResponse.java
package com.mimhus.user_module.application.dto.tutor;

import com.mimhus.user_module.application.dto.SubjectResponse;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentSubjectResponse {
    private SubjectResponse subject;
    private String proficiencyLevel;
    private Integer yearsOfExperience;
}