package com.devsummit.talkboard.audit;

import com.devsummit.talkboard.config.AuditProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class AuditContextFilter extends OncePerRequestFilter {

    private final AuditContext auditContext;
    private final AuditProperties auditProperties;

    public AuditContextFilter(AuditContext auditContext, AuditProperties auditProperties) {
        this.auditContext = auditContext;
        this.auditProperties = auditProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null
                && !"anonymousUser".equals(auth.getName())) {
            auditContext.setActorUsername(auth.getName());
        } else {
            auditContext.setActorUsername(auditProperties.getDefaultActor());
        }

        String headerName = auditProperties.getCorrelationHeader();
        if (headerName != null) {
            String fromHeader = request.getHeader(headerName);
            if (fromHeader != null && !fromHeader.isBlank()) {
                auditContext.setCorrelationId(fromHeader);
            }
        }

        chain.doFilter(request, response);
    }
}
