package com.mimhus.shared_kernel.domain.event;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserRegisteredEvent {
    private String userId;
    private String fullname;
    private String email;
    private String accountType;
    private Instant registeredAt;
}
