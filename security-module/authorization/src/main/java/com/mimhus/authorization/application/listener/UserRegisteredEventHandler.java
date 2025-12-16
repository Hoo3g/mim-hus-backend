package com.mimhus.authorization.application.listener;

import com.mimhus.authorization.domain.exception.RoleNotFoundException;
import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.entity.UserHasRole;
import com.mimhus.authorization.domain.repository.RoleRepository;
import com.mimhus.authorization.domain.repository.UserHasRoleRepository;
import com.mimhus.shared_kernel.domain.event.UserRegisteredEvent;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class UserRegisteredEventHandler {

    private final UserHasRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    public UserRegisteredEventHandler(UserHasRoleRepository userRoleRepository, RoleRepository roleRepository) {
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public void handle(UserRegisteredEvent event) {

        String roleCode = switch (event.getAccountType().toUpperCase()) {
            case "STUDENT", "COMPANY", "TEACHER" -> "USER";
            default -> "USER"; // fallback
        };

        Optional<Role> defaultRole = roleRepository.findByCode(roleCode);
        if (defaultRole.isEmpty()) {
            throw new RoleNotFoundException("Default role " + roleCode + " not found");
        }
        UserHasRole userRole = new UserHasRole(
                defaultRole.get().getId(),
                UserId.of(event.getUserId()),
                Instant.now(),
                null
        );

        userRoleRepository.save(userRole);

    }
}
