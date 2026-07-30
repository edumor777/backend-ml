package com.emr.mercaditolibre.security;

import java.util.Arrays;
import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(
            JwtTokenProvider tokenProvider,
            CustomUserDetailsService customUserDetailsService) {
        this.tokenProvider = tokenProvider;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(
                tokenProvider,
                customUserDetailsService
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration
    ) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors ->
                cors.configurationSource(corsConfigurationSource())
            )
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .authorizeHttpRequests(auth -> auth

                // Permitir solicitudes preflight de CORS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Autenticación pública
                .requestMatchers("/api/v1/auth/**").permitAll()

                // Catálogo público
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/productos/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/categorias/**"
                ).permitAll()

                // Administración de productos
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/productos/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/v1/productos/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/v1/productos/**"
                ).hasAuthority("ROLE_ADMIN")

                // Administración de categorías
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/categorias/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/v1/categorias/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/v1/categorias/**"
                ).hasAuthority("ROLE_ADMIN")

                // Administración de proveedores y clientes
                .requestMatchers(
                    "/api/v1/proveedores/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    "/api/v1/clientes/**"
                ).hasAuthority("ROLE_ADMIN")

                // Operaciones del cliente
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/ventas/comprar"
                ).hasAuthority("ROLE_CLIENTE")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/ventas/mis-compras"
                ).hasAuthority("ROLE_CLIENTE")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/ventas/*/ticket"
                ).hasAnyAuthority(
                    "ROLE_CLIENTE",
                    "ROLE_ADMIN"
                )

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/v1/ventas/*/cancelar"
                ).hasAuthority("ROLE_CLIENTE")

                // Operaciones administrativas de ventas
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/ventas/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/ventas/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/v1/ventas/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/v1/ventas/**"
                ).hasAuthority("ROLE_ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/v1/ventas/**"
                ).hasAuthority("ROLE_ADMIN")

                // Perfil
                .requestMatchers(
                    "/api/v1/perfil/**"
                ).authenticated()

                // Pagos
                .requestMatchers(
                    "/api/v1/pagos/**"
                ).hasAnyAuthority(
                    "ROLE_CLIENTE",
                    "ROLE_ADMIN"
                )

                .requestMatchers("/api/v1/admin/**")
                .hasAuthority("ROLE_ADMIN")

                .anyRequest().authenticated()
            );

        http.addFilterBefore(
            jwtAuthenticationFilter(),
            UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:5173",
            "http://zajvzfw9jzaux7l5kya1jv04.2.25.90.130.sslip.io"
        ));

        configuration.setAllowedMethods(Arrays.asList(
            "GET",
            "POST",
            "PUT",
            "PATCH",
            "DELETE",
            "OPTIONS"
        ));

        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "Accept"
        ));

        configuration.setExposedHeaders(
            Collections.singletonList(
                "Authorization"
            )
        );

        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            configuration
        );

        return source;
    }
}