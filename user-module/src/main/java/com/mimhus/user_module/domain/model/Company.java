package com.mimhus.user_module.domain.model;

import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Getter
@ToString(callSuper = true)
@SuperBuilder
public class Company extends User {

    private final String address;
    private final String city;
    private final String district;

    public Company(
            UserId userId,
            String fullName,
            String email,
            String phone,
            String avatarUrl,
            boolean isVerified,
            boolean isActive,
            boolean locked,
            Instant createdAt,
            Instant updatedAt,
            String address,
            String city,
            String district
    ) {
        super(
                userId,
                fullName,
                email,
                phone,
                avatarUrl,
                isVerified,
                isActive,
                locked,
                createdAt,
                updatedAt,
                ProfileType.COMPANY
        );
        this.address = address;
        this.city = city;
        this.district = district;
    }
}
