package com.mimhus.authentication.infrastructure.adapter;

import com.mimhus.shared_kernel.application.UserRolesPort;
import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
public class RestUserRolesAdapter implements UserRolesPort {

    private final RestTemplate restTemplate;

    // URL nội bộ (Authorization Service endpoint)
    private static final String AUTHORIZATION_SERVICE_URL = "http://localhost:8082/api/v1/user-roles";

    public RestUserRolesAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<String> getUserRoles(UserId userId) {
        String url = AUTHORIZATION_SERVICE_URL + "/roles/" + userId.value();

        ResponseEntity<ApiResponse<List<String>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<String>>>() {}
        );

        ApiResponse<List<String>> body = response.getBody();
        if (body != null && body.isSuccess() && body.getPayload() != null) {
            return body.getPayload();
        }
        return List.of();
    }

    @Override
    public List<String> getUserPermissions(UserId userId) {
        String url = AUTHORIZATION_SERVICE_URL + "/" + userId.value() + "/permissions";
        String[] perms = restTemplate.getForObject(url, String[].class);
        return perms != null ? Arrays.asList(perms) : List.of();
    }

    @Override
    public boolean hasRole(UserId userId, String role) {
        return getUserRoles(userId).contains(role);
    }

    @Override
    public boolean hasPermission(UserId userId, String permission) {
        return getUserPermissions(userId).contains(permission);
    }
}
