package com.portfolio.my_portfolio_backend.timing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Registra la medición de tiempos (cabecera Server-Timing) para la API REST.
 */
@Configuration
public class TimingConfig {

    /** Primer filtro de la cadena, antes de Spring Security, y solo en /api/*. */
    @Bean
    public FilterRegistrationBean<ServerTimingFilter> serverTimingFilter(
            @Value("${app.timing.allowed-origins:https://www.jortiz.dev, https://jortiz.dev}") String allowedOrigins) {
        FilterRegistrationBean<ServerTimingFilter> registration =
                new FilterRegistrationBean<>(new ServerTimingFilter(allowedOrigins));
        registration.addUrlPatterns("/api/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    /** static: un BeanPostProcessor debe crearse antes que el resto de beans. */
    @Bean
    public static TimingDataSourcePostProcessor timingDataSourcePostProcessor() {
        return new TimingDataSourcePostProcessor();
    }
}
