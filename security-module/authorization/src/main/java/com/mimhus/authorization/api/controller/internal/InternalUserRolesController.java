package com.mimhus.authorization.api.controller.internal;

import com.mimhus.authorization.domain.service.AuthorizationService;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/internal/users")
public class InternalUserRolesController {

    private final AuthorizationService authorizationService;

    public InternalUserRolesController(AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @GetMapping("/{userId}/roles")
    public List<String> getUserRoles(@PathVariable String userId) {
        return authorizationService.getRolesForUser(UserId.of(userId));
    }

    @GetMapping("/{userId}/permissions")
    public List<String> getUserPermissions(@PathVariable String userId) {
        return authorizationService.getPermissionsForUser(UserId.of(userId));
    }
}
