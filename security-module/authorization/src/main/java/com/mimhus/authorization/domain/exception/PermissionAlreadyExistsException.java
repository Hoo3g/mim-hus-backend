package com.mimhus.authorization.domain.exception;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;

public class PermissionAlreadyExistsException extends RuntimeException {
    
    public PermissionAlreadyExistsException(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        super(String.format("Permission already exists: roleId=%s, resourceId=%s, actionId=%s",
                          roleId, resourceId, actionId));
    }
}