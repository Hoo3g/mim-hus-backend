package com.mimhus.order_module.domain.model;

import com.mimhus.order_module.domain.enums.ApplicantType;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.Getter;

import java.util.Objects;

@Getter
public class Applicant {
    private final UserId applicantId;
    private final ApplicantType type;
    private final String name;

    private Applicant(UserId applicantId, ApplicantType type, String name) {
        if (applicantId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("ApplicantType cannot be null");
        }
        this.applicantId = applicantId;
        this.type = type;
        this.name = name;
    }

    public static Applicant of(UserId applicantId, ApplicantType type, String name) {
        return new Applicant(applicantId, type, name);
    }

    public boolean isTypeStudent() {
        return type == ApplicantType.STUDENT;
    }

    public boolean isTypeCompany() {
        return type == ApplicantType.COMPANY;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Applicant applicant)) return false;
        return Objects.equals(applicantId, applicant.applicantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(applicantId);
    }
}