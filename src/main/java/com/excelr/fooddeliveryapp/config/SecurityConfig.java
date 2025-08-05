package com.excelr.fooddeliveryapp.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Ensure this is present
@RequiredArgsConstructor
public class SecurityConfig {
//
// private final JwtAuthFilter jwtAuthFilter;
// private final AuthenticationProvider authenticationProvider;
//
// @Bean
// public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//     http
//             .csrf(AbstractHttpConfigurer::disable)
//           //.cors(withDefaults())
//             .authorizeHttpRequests(auth -> auth
//                     .requestMatchers(
//                             "/api/v1/auth/**", // <-- THIS IS THE CRITICAL LINE
//                             "/swagger-ui/**",
//                             "/v3/api-docs/**"
////                             "/api/v1/restaurant/**", // If these are also meant to be public
////                             "/api/v1/menu-items/**",
////                             "/api/v1/order-items/**",
////                             "/api/v1/payments/**",
////                             "/api/v1/orders/**"
//                     ).permitAll() // Allow these paths without authentication
//                     .requestMatchers(HttpMethod.GET, "/api/v1/restaurant/**", "/api/v1/menu-items/**").permitAll()
//                     .requestMatchers(HttpMethod.POST, "/api/v1/orders/**", "/api/v1/payments/**").hasAuthority("CUSTOMER")
//                     .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
//                     .requestMatchers("/api/v1/order-items/**").hasAnyRole("ADMIN", "RESTAURANT")
//                     .anyRequest().authenticated()
//                 )
//                // .exceptionHandling(e -> e.authenticationEntryPoint(authenticationEntryPoint()))
//                 .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                 .authenticationProvider(authenticationProvider)
//                 .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
//
//     return http.build();
// }
	
	private final JwtAuthFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    // CORS configuration for frontend communication
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000")); // Update with your frontend URL
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // Custom entry point for unauthorized responses
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Unauthorized access\"}");
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .exceptionHandling(e -> e.authenticationEntryPoint(authenticationEntryPoint()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth

                // Publicly accessible
                .requestMatchers("/api/v1/auth/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/restaurant/**", "/api/v1/menu-items/**").permitAll()

                // Customer specific routes
                .requestMatchers(HttpMethod.POST, "/api/v1/orders/**", "/api/v1/payments/**").hasRole("CUSTOMER")
                .requestMatchers("/api/v1/cart/**").hasRole("CUSTOMER")
                .requestMatchers("/api/v1/reviews/**").hasRole("CUSTOMER")

                // Admin-only access
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                // Restaurant access
                .requestMatchers("/api/v1/order-items/**").hasAnyRole("ADMIN", "RESTAURANT_OWNER", "RESTAURANT")
                .requestMatchers("/api/v1/restaurant/manage/**", "/api/v1/menu-items/manage/**").hasRole("RESTAURANT_OWNER")

                // Delivery person access
                .requestMatchers("/api/v1/delivery/**").hasRole("DELIVERYPERSON")

                // All others require authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }
}