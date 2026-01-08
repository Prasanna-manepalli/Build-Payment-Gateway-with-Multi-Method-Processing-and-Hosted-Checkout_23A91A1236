package com.gateway.config;

import com.gateway.repositories.MerchantRepository;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class ApiKeyFilter implements Filter {
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestPath = httpRequest.getRequestURI();
        
        // Skip filter for health check
        if (requestPath.contains("/health")) {
            chain.doFilter(request, response);
            return;
        }
        
        // Get API key from header
        String apiKey = httpRequest.getHeader("X-API-Key");
        
        // For now, just log and allow (will enhance later)
        if (apiKey != null) {
            System.out.println("API Key received: " + apiKey);
        }
        
        chain.doFilter(request, response);
    }
}
