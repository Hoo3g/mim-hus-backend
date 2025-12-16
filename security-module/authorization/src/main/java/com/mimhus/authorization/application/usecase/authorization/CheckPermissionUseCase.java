package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.application.dto.AuthorizationRequest;
import com.mimhus.authorization.application.dto.AuthorizationResponse;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.UserHasRoleRepository;
import com.mimhus.authorization.domain.service.PermissionService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckPermissionUseCase {

    private final UserHasRoleRepository userHasRoleRepository;
    private final PermissionService permissionService;

    public AuthorizationResponse execute(AuthorizationRequest request) {

        List<RoleId> roleIds = userHasRoleRepository.findRoleIdsByUserId(UserId.of(request.getUserId()));
        if (roleIds.isEmpty()) {
            return new AuthorizationResponse(false, "User has no assigned roles", List.of());
        }

        List<String> policies = permissionService.getPoliciesByRole(roleIds);
        if (policies == null || policies.isEmpty()) {
            return new AuthorizationResponse(false, "No permissions assigned to user's roles", List.of());
        }

        String policyKey = request.getResource() + ":" + request.getMethod().toLowerCase();
        boolean authorized = policies.contains(policyKey);

        return new AuthorizationResponse(
                authorized,
                authorized ? "Permission granted" : "Missing permission: " + policyKey,
                authorized ? List.of() : List.of(policyKey)
        );
    }
}
