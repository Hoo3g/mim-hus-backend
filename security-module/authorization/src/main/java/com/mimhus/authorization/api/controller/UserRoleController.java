package com.mimhus.authorization.api.controller;

import com.mimhus.authorization.application.dto.AddRoleToUsersRequest;
import com.mimhus.authorization.application.dto.AssignRolesRequest;
import com.mimhus.authorization.application.usecase.authorization.*;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/user-roles")
@RequiredArgsConstructor
public class UserRoleController {
    
    private final AssignRolesToUserUseCase assignRolesToUserUseCase;
    private final AddRoleToUsersUseCase addRoleToUsersUseCase;
    private final GetUserRolesUseCase getUserRolesUseCase;
    private final RemoveUserFromRolesUseCase removeUserFromRolesUseCase;
    private final CheckUserHasRoleUseCase checkUserHasRoleUseCase;

    @PostMapping("/assign")
    public ResponseEntity<ApiResponse<Void>> assignRolesToUser(
            @Valid @RequestBody AssignRolesRequest request) {
        List<RoleId> roleIds = request.getRoleIds().stream()
                .map(RoleId::new)
                .collect(Collectors.toList());
        assignRolesToUserUseCase.execute(new UserId(request.getUserId()), roleIds);
        return ResponseEntity.ok(ApiResponse.success("Roles assigned successfully", null));
    }

    @PostMapping("/add-to-users")
    public ResponseEntity<ApiResponse<Void>> addRoleToUsers(
            @Valid @RequestBody AddRoleToUsersRequest request) {
        List<UserId> userIds = request.getUserIds().stream()
                .map(UserId::new)
                .collect(Collectors.toList());
        addRoleToUsersUseCase.execute(userIds, new RoleId(request.getRoleId()));
        return ResponseEntity.ok(ApiResponse.success("Role added to users successfully", null));
    }

    @GetMapping("/roles/{userId}")
    public ResponseEntity<ApiResponse<List<String>>> getUserRoles(@PathVariable("userId") String userId) {
        List<RoleId> roleIds = getUserRolesUseCase.execute(new UserId(userId));
        List<String> response = roleIds.stream()
                .map(RoleId::value)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<Void>> removeUserFromRoles(
            @RequestParam String userId,
            @RequestParam List<String> roleIds) {
        List<RoleId> roleIdList = roleIds.stream()
                .map(RoleId::new)
                .collect(Collectors.toList());
        removeUserFromRolesUseCase.execute(new UserId(userId), roleIdList);
        return ResponseEntity.ok(ApiResponse.success("User removed from roles successfully", null));
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse<Boolean>> checkUserHasRole(
            @RequestParam String userId,
            @RequestParam String roleId) {
        boolean hasRole = checkUserHasRoleUseCase.execute(
                new UserId(userId),
                new RoleId(roleId)
        );
        return ResponseEntity.ok(ApiResponse.success(hasRole));
    }
}