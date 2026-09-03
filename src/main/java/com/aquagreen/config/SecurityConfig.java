package com.aquagreen.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        // Public read endpoints for website
                        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/services/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/gallery/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/blogs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/awards/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/brands/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/stock/**").permitAll()
                        // Public write — enquiries and leads from website
                        .requestMatchers(HttpMethod.POST, "/api/enquiries").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/leads").permitAll()
                        .anyRequest().authenticated())
                .headers(h -> h.frameOptions(fo -> fo.disable()))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        // Hardcoded directly in code — deliberately NOT read from an env var
        // or application.properties. This app was intermittently blocked by
        // CORS after moving to a new Railway project because the env var
        // name in use (CORS_ALLOWED_ORIGINS) never actually matched what
        // Spring's relaxed binding expects for an "app.cors.allowed-origins"
        // property (it would have needed to be APP_CORS_ALLOWED_ORIGINS),
        // so it silently fell back to the http://localhost:3000 default on
        // every deploy. Hardcoding here removes that failure mode entirely.
        List<String> origins = new java.util.ArrayList<>(List.of(
            "http://localhost:3000",
            "http://localhost:3001",
            "https://www.aquagreenagencies.com",
            "https://aquagreenagencies.com",
            "https://admin.aquagreenagencies.com",
            "https://aquagreen-customer.vercel.app",
            "https://aqua-green-admin-frontend.vercel.app",
            "https://aqua-green-customer-frontend.vercel.app",
            "https://aqua-green-*.vercel.app"
        ));
        // Always allow ANY localhost port during local development, regardless
        // of which port each app happens to start on (3000, 3001, 3002, ...).
        // This is what was breaking every time a port didn't exactly match.
        origins.add("http://localhost:*");
        origins.add("http://127.0.0.1:*");

        CorsConfiguration config = new CorsConfiguration();

        // setAllowedOriginPatterns (not setAllowedOrigins) is required to use
        // wildcards like "http://localhost:*" while still allowing credentials.
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
