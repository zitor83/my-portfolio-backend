package com.portfolio.my_portfolio_backend.timing;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.Locale;

/**
 * Añade a las respuestas de la API la cabecera estándar {@code Server-Timing}
 * con el tiempo de cada fase de la petición:
 * <ul>
 *   <li>{@code auth}: cadena de filtros de Spring Security</li>
 *   <li>{@code app}: controlador y servicio (sin contar la base de datos)</li>
 *   <li>{@code db}: conexión y consultas a PostgreSQL</li>
 *   <li>{@code total}: tiempo total dentro del servidor</li>
 * </ul>
 * Con {@code Timing-Allow-Origin} el navegador permite a jortiz.dev leer estos
 * tiempos y el desglose de red (DNS, TLS...) mediante la Resource Timing API.
 *
 * El cuerpo se guarda en memoria hasta el final para poder añadir las cabeceras
 * después de que el controlador haya escrito la respuesta (respuestas JSON pequeñas).
 */
public class ServerTimingFilter extends OncePerRequestFilter {

    private final String timingAllowOrigin;

    public ServerTimingFilter(String timingAllowOrigin) {
        this.timingAllowOrigin = timingAllowOrigin;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        RequestTimings timings = RequestTimings.start();
        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        try {
            filterChain.doFilter(request, wrapper);

            long end = System.nanoTime();
            double total = millis(end - timings.startNanos());
            double auth = timings.securityDone() > 0 ? millis(timings.securityDone() - timings.startNanos()) : 0;
            double db = millis(timings.databaseNanos());
            double app = Math.max(0, total - auth - db);

            wrapper.setHeader("Server-Timing", String.format(Locale.ROOT,
                    "auth;desc=\"Spring Security\";dur=%.1f, "
                            + "app;desc=\"Controller + service\";dur=%.1f, "
                            + "db;desc=\"PostgreSQL\";dur=%.1f, "
                            + "total;dur=%.1f",
                    auth, app, db, total));
            wrapper.setHeader("Timing-Allow-Origin", timingAllowOrigin);
        } finally {
            RequestTimings.clear();
            wrapper.copyBodyToResponse();
        }
    }

    private static double millis(long nanos) {
        return nanos / 1_000_000.0;
    }
}
