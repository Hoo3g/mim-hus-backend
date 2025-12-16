package com.mimhus.authorization.infrastructure.config;

import com.mimhus.authorization.domain.repository.*;
import com.mimhus.authorization.domain.service.*;
import com.mimhus.authorization.domain.service.impl.AuthorizationServiceImpl;
import com.mimhus.authorization.domain.service.impl.PermissionServiceImpl;
import com.mimhus.authorization.domain.service.impl.RoleServiceImpl;
import com.mimhus.authorization.domain.service.impl.UserHasRoleServiceImpl;
import com.mimhus.authorization.infrastructure.mapper.DefaultResourceActionMapper;
import com.mimhus.authorization.infrastructure.mapper.PermissionMapper;
import com.mimhus.authorization.infrastructure.repository.impl.JpaPermissionRepositoryImpl;
import com.mimhus.authorization.infrastructure.repository.jpa.JpaPermissionRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthorizationConfig {

    @Bean
    public PermissionRepository permissionRepository(
            JpaPermissionRepositoryAdapter adapter,
            PermissionMapper mapper
    ) {
        return new JpaPermissionRepositoryImpl(adapter, mapper);
    }

    @Bean
    public PermissionService permissionService(PermissionRepository permissionRepository) {
        return new PermissionServiceImpl(permissionRepository);
    }

    @Bean
    public RoleService roleService(RoleRepository roleRepository) {
        return new RoleServiceImpl(roleRepository);
    }

    @Bean
    public PermissionMapper permissionMapper() {
        return new PermissionMapper();
    }

    @Bean
    public ResourceActionMapper resourceActionMapper() {
        return new DefaultResourceActionMapper();
    }

    @Bean
    public UserHasRoleService userHasRoleService(UserHasRoleRepository userHasRoleRepository,
                                                 RoleRepository roleRepository) {
        return new UserHasRoleServiceImpl(userHasRoleRepository, roleRepository);
    }
    @Bean
    public AuthorizationService authorizationService(PermissionRepository permissionRepository,
                                                     UserHasRoleRepository userHasRoleRepository,
                                                     ResourceRepository resourceRepository,
                                                     ActionRepository actionRepository) {
        return new AuthorizationServiceImpl(permissionRepository,
                userHasRoleRepository,
                resourceRepository,
                actionRepository);
    }
}

