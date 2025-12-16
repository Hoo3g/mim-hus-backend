package com.mimhus.authorization.domain.service;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;

import java.util.List;

public interface PermissionService {
    //Get all permission of a list of roles with format resource_code:action_code.
    List<String> getPoliciesByRole(List<RoleId> roleIds);

    Permission grantPermission(RoleId roleId, ResourceId resourceId, ActionId actionId);

    void revokePermission(PermissionId permissionId);
    void revokePermission(RoleId roleId, ResourceId resourceId, ActionId actionId);
    boolean hasPermission(RoleId roleId, ResourceId resourceId, ActionId actionId);

    List<Permission> getPermissionsByRole(RoleId roleId);
    List<Permission> getPermissionsByResource(ResourceId resourceId);

    void revokeAllPermissionsOfRole(RoleId roleId);
    void revokeAllPermissionsOfResource(ResourceId resourceId);
}
