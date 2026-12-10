package com.cale.demo.infrastructure.adapter.in.web.rateLimit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;

    public RateLimitInterceptor(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws IOException {

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Usuario no autenticado."
            );
            return false;
        }

        String usuario = authentication.getName();

        boolean permitido = rateLimitService.permitirSolicitud(usuario);

        if (!permitido) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write("""
                    {
                        "mensaje": "Superaste el límite de 2 solicitudes por minuto. Intentá nuevamente más tarde."
                    }
                    """);

            return false;
        }

        return true;
    }
}
