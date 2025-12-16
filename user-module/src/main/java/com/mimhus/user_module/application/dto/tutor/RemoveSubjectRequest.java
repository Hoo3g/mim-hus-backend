package com.mimhus.user_module.application.dto.tutor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RemoveSubjectRequest {
    private String studentId;
    private String subject;
}