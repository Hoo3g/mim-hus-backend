package com.mimhus.authorization.api.controller.role;

import com.mimhus.authorization.application.dto.CreateRoleRequest;
import com.mimhus.authorization.application.dto.RoleResponse;
import com.mimhus.authorization.application.dto.UpdateRoleRequest;
import com.mimhus.authorization.application.usecase.authorization.CreateRoleUseCase;
import com.mimhus.authorization.application.usecase.authorization.DeleteRoleUseCase;
import com.mimhus.authorization.application.usecase.authorization.GetAllRolesUseCase;
import com.mimhus.authorization.application.usecase.authorization.UpdateRoleUseCase;
import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {
    
    private final GetAllRolesUseCase getAllRolesUseCase;
    private final CreateRoleUseCase createRoleUseCase;
    private final UpdateRoleUseCase updateRoleUseCase;
    private final DeleteRoleUseCase deleteRoleUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        List<Role> roles = getAllRolesUseCase.execute();
        List<RoleResponse> response = roles.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createRole(@Valid @RequestBody CreateRoleRequest request) {
        createRoleUseCase.execute(request.getCode(), request.getName(), request.getMeta());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Role created successfully", null));
    }

    @PutMapping("/{roleId}")
    public ResponseEntity<ApiResponse<Void>> updateRole(
            @PathVariable String roleId,
            @Valid @RequestBody UpdateRoleRequest request) {
        updateRoleUseCase.execute(
                new RoleId(roleId),
                Optional.ofNullable(request.getCode()),
                Optional.ofNullable(request.getName()),
                Optional.ofNullable(request.getMeta())
        );
        return ResponseEntity.ok(ApiResponse.success("Role updated successfully", null));
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable String roleId) {
        deleteRoleUseCase.execute(new RoleId(roleId));
        return ResponseEntity.ok(ApiResponse.success("Role deleted successfully", null));
    }

    private RoleResponse mapToResponse(Role role) {
        return new RoleResponse(
                role.getId().value(),
                role.getCode(),
                role.getName(),
                role.getMeta()
        );
    }
}