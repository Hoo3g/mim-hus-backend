package com.mimhus.authorization.api.controller;

import com.mimhus.authorization.application.dto.GrantPermissionRequest;
import com.mimhus.authorization.application.dto.PermissionResponse;
import com.mimhus.authorization.application.usecase.authorization.GetPermissionsByRoleUseCase;
import com.mimhus.authorization.application.usecase.authorization.GetPoliciesByRolesUseCase;
import com.mimhus.authorization.application.usecase.authorization.GrantPermissionUseCase;
import com.mimhus.authorization.application.usecase.authorization.RevokePermissionUseCase;
import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {
    
    private final GrantPermissionUseCase grantPermissionUseCase;
    private final RevokePermissionUseCase revokePermissionUseCase;
    private final GetPermissionsByRoleUseCase getPermissionsByRoleUseCase;
    private final GetPoliciesByRolesUseCase getPoliciesByRolesUseCase;

    @PostMapping("/grant")
    public ResponseEntity<ApiResponse<PermissionResponse>> grantPermission(
            @Valid @RequestBody GrantPermissionRequest request) {
        Permission permission = grantPermissionUseCase.execute(
                new RoleId(request.getRoleId()),
                new ResourceId(request.getResourceId()),
                new ActionId(request.getActionId())
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Permission granted successfully",
                        mapToResponse(permission)));
    }

    @DeleteMapping("/revoke")
    public ResponseEntity<ApiResponse<Void>> revokePermission(
            @RequestParam String roleId,
            @RequestParam String resourceId,
            @RequestParam String actionId) {
        revokePermissionUseCase.execute(
                new RoleId(roleId),
                new ResourceId(resourceId),
                new ActionId(actionId)
        );
        return ResponseEntity.ok(ApiResponse.success("Permission revoked successfully", null));
    }

    @GetMapping("/role/{roleId}")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getPermissionsByRole(
            @PathVariable String roleId) {
        List<Permission> permissions = getPermissionsByRoleUseCase.execute(new RoleId(roleId));
        List<PermissionResponse> response = permissions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/policies")
    public ResponseEntity<ApiResponse<List<String>>> getPoliciesByRoles(
            @RequestParam List<String> roleIds) {
        List<RoleId> roleIdList = roleIds.stream()
                .map(RoleId::new)
                .collect(Collectors.toList());
        List<String> policies = getPoliciesByRolesUseCase.execute(roleIdList);
        return ResponseEntity.ok(ApiResponse.success(policies));
    }

    private PermissionResponse mapToResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId().value(),
                permission.getRoleId().value(),
                permission.getResourceId().value(),
                permission.getActionId().value()
        );
    }
}