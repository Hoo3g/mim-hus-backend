package com.mimhus.authorization.application.dto;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PermissionCheckRequest {
    private final UserId userId;
    private final ResourceId resourceId;
    private final ActionId actionId;
}
