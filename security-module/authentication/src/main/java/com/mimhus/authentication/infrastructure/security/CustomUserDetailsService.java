package com.mimhus.authentication.infrastructure.security;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.repository.UserCredentialRepository;
import com.mimhus.shared_kernel.application.UserRolesPort;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CustomUserDetailsService — dùng để Spring Security load thông tin User khi login.
 *
 * Domain: chỉ đọc thông tin user từ Authentication DB,
 * Roles: có thể lấy qua Authorization module (qua UserRolesPort)
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserCredentialRepository userRepository;
    private final UserRolesPort userRolesPort; // gọi sang authorization module

    public CustomUserDetailsService(UserCredentialRepository userRepository,
                                    UserRolesPort userRolesPort) {
        this.userRepository = userRepository;
        this.userRolesPort = userRolesPort;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserCredential user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Lấy roles từ Authorization module qua port
        List<String> roles = userRolesPort.getUserRoles(user.getId());

        // Nếu không có role nào, vẫn nên set mặc định ROLE_USER
        if (roles == null || roles.isEmpty()) {
            roles = List.of("USER");
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                        .collect(Collectors.toList()))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.isEnabled())
                .build();
    }
}
