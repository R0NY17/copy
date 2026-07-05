package de.fhdo.bottledrop.barsales.api.interceptor;

import de.fhdo.bottledrop.barsales.integration.UserAccessClient;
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
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (request.getMethod().equals("OPTIONS")) {
            return true;
        }

        if ("true".equals(request.getHeader("X-Internal-System"))) {
            return true;
        }

        String userId = request.getHeader("X-User-Id");
        if (userId == null || userId.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing X-User-Id header");
            return false;
        }

        try {
            String roleStr = userAccessClient.getUserRole(userId);
            if (roleStr != null) {
                roleStr = roleStr.replace("\"", "");
            }
            if ("PLANNER".equals(roleStr) || "VISITOR".equals(roleStr) || "BARTENDER".equals(roleStr)) {
                return true;
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient permissions. Role: " + roleStr);
                return false;
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid user or could not verify access");
            return false;
        }
    }
}
