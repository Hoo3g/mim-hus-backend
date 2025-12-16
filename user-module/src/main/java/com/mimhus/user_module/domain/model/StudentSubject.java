package com.mimhus.user_module.domain.model;

import lombok.*;

@Getter
@Builder
@ToString
@EqualsAndHashCode
public class StudentSubject {
    @NonNull
    private final Subject subject;
    private final ProficiencyLevel proficiencyLevel;
    private final Integer yearsOfExperience;
}