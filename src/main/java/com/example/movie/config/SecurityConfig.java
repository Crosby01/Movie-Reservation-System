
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

                                                // Admin endpoints
                                                .requestMatchers("/api/v1/admin/**")
                                                .hasRole("ADMIN")

                                                // Public movie browsing
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/movies",
                                                                "/api/v1/movies/**")
                                                .permitAll()

                                                // Movie management
                                                .requestMatchers(
                                                                "/api/v1/movies",
                                                                "/api/v1/movies/**")
                                                .hasRole("ADMIN")

                                                // Public genre browsing
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/genres",
                                                                "/api/v1/genres/**")
                                                .permitAll()

                                                // Genre management
                                                .requestMatchers(
                                                                "/api/v1/genres",
                                                                "/api/v1/genres/**")
                                                .hasRole("ADMIN")

                                                // Public cinema and auditorium browsing
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/cinemas",
                                                                "/api/v1/cinemas/**",
                                                                "/api/v1/auditoriums",
                                                                "/api/v1/auditoriums/**")
                                                .permitAll()

                                                // Cinema and auditorium management
                                                .requestMatchers(
                                                                "/api/v1/cinemas",
                                                                "/api/v1/cinemas/**",
                                                                "/api/v1/auditoriums",
                                                                "/api/v1/auditoriums/**")
                                                .hasRole("ADMIN")

                                                // Public seat layout browsing
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/seats",
                                                                "/api/v1/seats/**")
                                                .permitAll()

                                                // Seat management
                                                .requestMatchers(
                                                                "/api/v1/seats",
                                                                "/api/v1/seats/**")
                                                .hasRole("ADMIN")

                                                // All remaining endpoints require authentication

                                                // Public showtime browsing
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/showtimes",
                                                                "/api/v1/showtimes/**")
                                                .permitAll()

                                                // Showtime management
                                                .requestMatchers(
                                                                "/api/v1/showtimes",
                                                                "/api/v1/showtimes/**")
                                                .hasRole("ADMIN")
                                                .anyRequest().authenticated())

                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}
