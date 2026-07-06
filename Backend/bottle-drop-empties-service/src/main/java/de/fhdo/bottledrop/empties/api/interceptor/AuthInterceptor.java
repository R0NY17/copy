package de.fhdo.bottledrop.empties.api.interceptor;

import de.fhdo.bottledrop.empties.integration.UserAccessClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final UserAccessClient userAccessClient;

    public AuthInterceptor(@org.springframework.context.annotation.Lazy UserAccessClient userAccessClient) {
        this.userAccessClient = userAccessClient;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // This Allows CORS preflight requests
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // This Allows internal service-to-service communication
        if ("true".equals(request.getHeader("X-Internal-System"))) {
            return true;
        }

        String userId = request.getHeader("X-User-Id");

        if (userId == null || userId.trim().isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Missing X-User-Id header"
            );
            return false;
        }

        try {
            String role = userAccessClient.getUserRole(userId);

            if (role != null) {
                role = role.replace("\"", "");
            }

            if ("PLANNER".equals(role)
                    || "VISITOR".equals(role)
                    || "WAREHOUSE_STAFF".equals(role)) {
                return true;
            }

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Insufficient permissions. Role: " + role
            );
            return false;

        } catch (Exception ex) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid user or could not verify access"
            );

            return false;
        }
    }
}