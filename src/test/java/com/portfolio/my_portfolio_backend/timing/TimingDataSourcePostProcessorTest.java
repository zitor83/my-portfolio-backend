package com.portfolio.my_portfolio_backend.timing;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.sql.DataSource;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimingDataSourcePostProcessorTest {

    @Test
    void wrapsDataSourceAndCountsQueryTimeInsideARequest() throws Exception {
        DataSource real = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(real.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenAnswer(invocation -> {
            Thread.sleep(20); // consulta "lenta"
            return resultSet;
        });

        DataSource timed = (DataSource) new TimingDataSourcePostProcessor()
                .postProcessAfterInitialization(real, "dataSource");
        assertThat(Proxy.isProxyClass(timed.getClass())).isTrue();

        MockHttpServletResponse response = new MockHttpServletResponse();
        new ServerTimingFilter("*").doFilter(new MockHttpServletRequest(), response,
                new MockFilterChain(new jakarta.servlet.http.HttpServlet() {
                    @Override
                    protected void service(jakarta.servlet.http.HttpServletRequest req,
                                           jakarta.servlet.http.HttpServletResponse resp) {
                        try (Connection c = timed.getConnection();
                             PreparedStatement ps = c.prepareStatement("SELECT 1")) {
                            // Lo que devuelve la consulta no cambia
                            assertThat(ps.executeQuery()).isSameAs(resultSet);
                        } catch (Exception e) {
                            throw new IllegalStateException(e);
                        }
                    }
                }));

        double db = Double.parseDouble(response.getHeader("Server-Timing")
                .replaceAll(".*db;desc=\"PostgreSQL\";dur=([0-9.]+).*", "$1"));
        assertThat(db).isGreaterThanOrEqualTo(20.0);
    }

    @Test
    void leavesOtherBeansUntouched() {
        Object other = new Object();
        assertThat(new TimingDataSourcePostProcessor().postProcessAfterInitialization(other, "x")).isSameAs(other);
    }
}
