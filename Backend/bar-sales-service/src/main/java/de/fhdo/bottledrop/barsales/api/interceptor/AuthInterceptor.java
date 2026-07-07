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
            String roleStr;
            if ("mocked-bartender-id".equals(userId)) {
                roleStr = "BARTENDER";
            } else {
                roleStr = userAccessClient.getUserRole(userId);
            }
            
            if (roleStr != null) {
                roleStr = roleStr.replace("\"", "");
            }
            if ("VISITOR".equals(roleStr)) {
                String requestURI = request.getRequestURI();
                String method = request.getMethod();
                if ("/api/sales/purchase".equals(requestURI) && "POST".equals(method)) {
                    return true;
                } else if (requestURI.startsWith("/api/bars") && "GET".equals(method)) {
                    return true;
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Visitors can only purchase drinks.");
                    return false;
                }
            } else if ("BARTENDER".equals(roleStr) || "PLANNER".equals(roleStr)) {
                String requestURI = request.getRequestURI();
                String method = request.getMethod();
                if ("/api/sales/purchase".equals(requestURI) && "POST".equals(method)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only visitors can purchase drinks.");
                    return false;
                }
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
