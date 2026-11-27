package com.portfolio.my_portfolio_backend.timing;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Se coloca al final de la cadena de Spring Security (después de AuthorizationFilter)
 * para marcar cuándo termina la parte de seguridad de la petición.
 *
 * No es un @Component a propósito: si lo fuera, Spring Boot también lo registraría
 * como filtro de servlet independiente.
 */
public class SecurityTimingMarkerFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        RequestTimings.markSecurityDone();
        filterChain.doFilter(request, response);
    }
}
