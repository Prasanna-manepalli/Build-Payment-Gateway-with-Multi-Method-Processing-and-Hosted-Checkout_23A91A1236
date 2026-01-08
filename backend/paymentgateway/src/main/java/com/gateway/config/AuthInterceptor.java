package com.gateway.config;

import com.gateway.services.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Autowired
    private AuthenticationService authenticationService;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        
        String path = request.getRequestURI();
        
        // Skip authentication for health check and actuator
        if (path.contains("/health") || path.contains("/actuator")) {
            return true;
        }
        
        // Get API credentials from headers
        String apiKey = request.getHeader("X-API-Key");
        String apiSecret = request.getHeader("X-API-Secret");
        
        // Validate credentials
        if (apiKey == null || apiSecret == null || !authenticationService.validateApiCredentials(apiKey, apiSecret)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Invalid or missing API credentials\"}");
            return false;
        }
        
        // Store merchant ID in request attribute for later use
        request.setAttribute("merchantId", authenticationService.getMerchantByApiKey(apiKey).get().getId());
        
        return true;
    }
}
