package com.portfolio.my_portfolio_backend.timing;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class ServerTimingFilterTest {

    /** Simula una petición: pasa por seguridad, consulta la BD y escribe JSON. */
    private static final HttpServlet FAKE_API = new HttpServlet() {
        @Override
        protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            RequestTimings.markSecurityDone();
            RequestTimings.addDatabaseTime(5_000_000); // 5 ms
            resp.setContentType("application/json");
            resp.getWriter().write("{\"ok\":true}");
            resp.flushBuffer(); // no debe impedir añadir cabeceras después
        }
    };

    @Test
    void addsServerTimingAndTimingAllowOriginAndKeepsTheBody() throws Exception {
        ServerTimingFilter filter = new ServerTimingFilter("https://www.jortiz.dev");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/personal-info/1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain(FAKE_API));

        String serverTiming = response.getHeader("Server-Timing");
        assertThat(serverTiming)
                .contains("auth;desc=\"Spring Security\";dur=")
                .contains("app;desc=\"Controller + service\";dur=")
                .contains("db;desc=\"PostgreSQL\";dur=5.0")
                .contains("total;dur=");
        assertThat(response.getHeader("Timing-Allow-Origin")).isEqualTo("https://www.jortiz.dev");
        assertThat(response.getContentAsString()).isEqualTo("{\"ok\":true}");
    }

    @Test
    void timingsDoNotLeakBetweenRequests() throws Exception {
        ServerTimingFilter filter = new ServerTimingFilter("*");
        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain(FAKE_API));

        // Fuera de una petición, añadir tiempos no debe fallar ni acumularse
        RequestTimings.addDatabaseTime(1_000_000);

        MockHttpServletResponse second = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest(), second, new MockFilterChain(FAKE_API));
        assertThat(second.getHeader("Server-Timing")).contains("db;desc=\"PostgreSQL\";dur=5.0");
    }
}
