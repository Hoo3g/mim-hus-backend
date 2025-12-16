package com.mimhus.authorization.domain.model.entity;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserHasRole {
    private RoleId roleId;
    private UserId userId;
    private Instant assignedAt;
    private UserId assignedBy;

    public static UserHasRole create (RoleId roleId, UserId userId, UserId assignedBy) {
        return new UserHasRole(
                roleId,
                userId,
                Instant.now(),
                assignedBy
        );
    }

    public boolean isHasRole (RoleId roleId) {
        return this.roleId.equals(roleId);
    }

}
