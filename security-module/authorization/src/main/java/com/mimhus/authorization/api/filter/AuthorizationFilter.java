//package com.mimhus.authorization.api.filter;
//
//import com.mimhus.authorization.domain.model.id.ActionId;
//import com.mimhus.authorization.domain.model.id.ResourceId;
//import com.mimhus.authorization.domain.service.ResourceActionMapper;
//import com.mimhus.authorization.application.dto.PermissionCheckRequest;
//import com.mimhus.authorization.application.usecase.authorization.CheckPermissionUseCase;
//import com.mimhus.shared_kernel.domain.id.UserId;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.Optional;
//
//@Component
//public class AuthorizationFilter extends OncePerRequestFilter {
//
//    private static final Logger log = LoggerFactory.getLogger(AuthorizationFilter.class);
//
//    private final CheckPermissionUseCase checkPermissionUseCase;
//    private final ResourceActionMapper resourceActionMapper;
//
//    public AuthorizationFilter(
//            CheckPermissionUseCase checkPermissionUseCase,
//            ResourceActionMapper resourceActionMapper
//    ) {
//        this.checkPermissionUseCase = checkPermissionUseCase;
//        this.resourceActionMapper = resourceActionMapper;
//    }
//
//    @Override
//    protected void doFilterInternal(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain
//    ) throws ServletException, IOException {
//
//        // Skip nếu là public endpoint
//        if (!resourceActionMapper.shouldCheckPermission(request)) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//
//        // Chỉ check permission khi đã authenticated
//        if (auth != null && auth.isAuthenticated()) {
//
//            Optional<String> resourceCode = resourceActionMapper.extractResourceCode(request);
//            Optional<String> actionCode = resourceActionMapper.extractActionCode(request);
//
//            // Nếu không map được resource/action, cho phép request đi tiếp
//            // (có thể là endpoint đặc biệt không cần authorization)
//            if (resourceCode.isEmpty() || actionCode.isEmpty()) {
//                log.warn("Cannot map resource/action for {}, skipping permission check",
//                    request.getRequestURI());
//                filterChain.doFilter(request, response);
//                return;
//            }
//
//            try {
//                UserId userId = extractUserId(auth);
//
//                PermissionCheckRequest command = new PermissionCheckRequest(
//                        userId,
//                        ResourceId.of(resourceCode.get()),
//                        ActionId.of(actionCode.get())
//                );
//
//                boolean hasPermission = checkPermissionUseCase.execute(command);
//
//                if (!hasPermission) {
//                    log.warn("Access denied for user {} on resource {} with action {}",
//                        userId.value(), resourceCode.get(), actionCode.get());
//                    sendForbiddenResponse(response);
//                    return;
//                }
//
//                log.debug("Permission granted for user {} on resource {} with action {}",
//                    userId.value(), resourceCode.get(), actionCode.get());
//
//            } catch (Exception e) {
//                log.error("Error checking permission: {}", e.getMessage(), e);
//                sendForbiddenResponse(response, "Permission check failed");
//                return;
//            }
//        }
//
//        filterChain.doFilter(request, response);
//    }
//
//    /**
//     * Extract UserId từ Authentication principal
//     */
//    private UserId extractUserId(Authentication auth) {
//        Object principal = auth.getPrincipal();
//
//        if (principal instanceof String userId) {
//            return UserId.of(userId);
//        }
//
//        // Nếu principal là custom UserDetails object
//        if (principal instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
//            return UserId.of(userDetails.getUsername());
//        }
//
//        throw new IllegalStateException("Cannot extract userId from authentication principal");
//    }
//
//    private void sendForbiddenResponse(HttpServletResponse response) throws IOException {
//        sendForbiddenResponse(response, "Access denied");
//    }
//
//    private void sendForbiddenResponse(HttpServletResponse response, String message)
//            throws IOException {
//        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//        response.setContentType("application/json");
//        response.setCharacterEncoding("UTF-8");
//        response.getWriter().write(
//            String.format("{\"error\": \"Forbidden\", \"message\": \"%s\"}", message)
//        );
//    }
//
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) {
//        // Có thể skip filter cho một số path cụ thể
//        String path = request.getRequestURI();
//        return path.startsWith("/actuator") ||
//               path.startsWith("/swagger") ||
//               path.startsWith("/api-docs");
//    }
//}