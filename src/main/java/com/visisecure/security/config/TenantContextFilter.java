package com.visisecure.security.config;

import com.visisecure.security.jwt.JwtTokenProvider;
import com.visisecure.util.TenantContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
@Slf4j
public class TenantContextFilter implements Filter {

    private final JwtTokenProvider tokenProvider;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        try {
            String jwt = getJwtFromRequest(httpRequest);
            
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                java.util.UUID tenantId = tokenProvider.getTenantIdFromToken(jwt);
                if (tenantId != null) {
                    TenantContext.setCurrentTenant(tenantId);
                    log.debug("Set tenant context to: {}", tenantId);
                }
            }
            
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
            log.debug("Cleared tenant context");
        }
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
