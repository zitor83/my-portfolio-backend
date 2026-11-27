package com.portfolio.my_portfolio_backend.config;

import com.portfolio.my_portfolio_backend.service.IUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import com.portfolio.my_portfolio_backend.timing.SecurityTimingMarkerFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

    private final IUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 0. CORS: permite que el frontend (jortiz.dev) lea la API pública desde el navegador.
                .cors(Customizer.withDefaults())

                // 1. Deshabilitamos CSRF SOLAMENTE para las rutas de la API REST.
                // Mantenemos CSRF activado para tu panel de administración web por seguridad.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))

                .authorizeHttpRequests(auth ->
                        auth.requestMatchers("/education", "/experience", "/projects", "/skills", "/personal-info").authenticated()
                                .requestMatchers("/education/new", "/education/save", "/education/edit/**", "/education/delete/**").authenticated()
                                .requestMatchers("/experience/new", "/experience/save", "/experience/edit/**", "/experience/delete/**").authenticated()
                                .requestMatchers("/projects/new-project", "/projects/save", "/projects/edit/**", "/projects/delete/**").authenticated()
                                .requestMatchers("/skills/new", "/skills/save", "/skills/edit/**", "/skills/delete/**").authenticated()
                                .requestMatchers("/personal-info/create", "/personal-info/save", "/personal-info/edit/**").authenticated()

                                //  Protegemos las rutas de la API, lectura pública y escritura privada.
                                .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/**").authenticated()
                                .requestMatchers(HttpMethod.PUT, "/api/**").authenticated()
                                .requestMatchers(HttpMethod.DELETE, "/api/**").authenticated()

                                // Permite el acceso a la documentación de Swagger sin autenticación
                                .requestMatchers("/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html").permitAll()

                                // Las rutas de búsqueda por personalInfoId
                                .requestMatchers("/education/personal/**", "/experience/personal/**", "/projects/personal/**", "/skills/personal/**").authenticated()
                                .anyRequest().permitAll()
                )
                // 2. Mantenemos tu formulario de login visual intacto
                .formLogin(form ->
                        form.loginPage("/login").permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                // 3. Añadimos HTTP Basic para que Postman y otros clientes puedan
                // autenticarse en la API enviando las credenciales en la cabecera
                .httpBasic(Customizer.withDefaults())
                // 4. Marca el final de la cadena de seguridad para la cabecera Server-Timing
                .addFilterAfter(new SecurityTimingMarkerFilter(), AuthorizationFilter.class);

        return http.build();
    }

    /**
     * CORS solo para la API REST: lectura (GET) desde el dominio del portfolio.
     * Sin allowCredentials, así que el navegador no envía cookies ni credenciales.
     * Para probar en local: --app.cors.allowed-origins=http://localhost:8000
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:https://www.jortiz.dev,https://jortiz.dev}") List<String> allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
