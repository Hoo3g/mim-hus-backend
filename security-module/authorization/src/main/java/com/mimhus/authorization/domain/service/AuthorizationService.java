package com.mimhus.authorization.domain.service;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;

public interface AuthorizationService {
    boolean hasPermission (UserId userId, ResourceId resourceId, ActionId actionId);
//    Map<String, List<String>> getPermissionsForUser(UserId userId);

    List<String> getRolesForUser(UserId userId);
    List<String> getPermissionsForUser(UserId userId);
}
