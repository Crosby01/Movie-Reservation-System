package com.example.movie.config;

import com.example.movie.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login")
                        .permitAll()

                        // Admin dashboard
                        .requestMatchers("/api/v1/admin/**")
                        .hasRole("ADMIN")

                        // Movie browsing
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/movies",
                                "/api/v1/movies/**")
                        .authenticated()

                        // Create movie
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/movies")
                        .hasRole("ADMIN")

                        // Update movie
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/movies/**")
                        .hasRole("ADMIN")

                        // Delete movie
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/movies/**")
                        .hasRole("ADMIN")


                        // Genre endpoints
                                        .requestMatchers(HttpMethod.GET,
                                                        "/api/v1/genres",
                                                        "/api/v1/genres/**")
                                        .authenticated()
                                        .requestMatchers("/api/v1/genres/**").hasRole("ADMIN")

                        // All other endpoints require authentication

                        // Cinema endpoints
                                        .requestMatchers(
                                                        HttpMethod.GET,
                                                        "/api/v1/cinemas",
                                                        "/api/v1/cinemas/**",
                                                        "/api/v1/auditoriums",
                                                        "/api/v1/auditoriums/**")
                                        .authenticated()

                                        .requestMatchers(
                                                        "/api/v1/cinemas",
                                                        "/api/v1/cinemas/**",
                                                        "/api/v1/auditoriums",
                                                        "/api/v1/auditoriums/**")
                                        .hasRole("ADMIN")
                        .anyRequest().authenticated())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}