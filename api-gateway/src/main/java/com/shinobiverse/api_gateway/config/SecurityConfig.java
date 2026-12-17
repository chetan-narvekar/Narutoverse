package com.shinobiverse.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)

                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)

                .authorizeExchange(exchange -> exchange

                        // Public endpoints
                        .pathMatchers("/actuator/health").permitAll()

                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/logout"
                        ).permitAll()

                        // Shinobi permissions
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/shinobis/**"
                        ).hasAuthority("SCOPE_shinobi:read")

                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/shinobis/**"
                        ).hasAuthority("SCOPE_shinobi:write")

                        .pathMatchers(
                                HttpMethod.PUT,
                                "/api/shinobis/**"
                        ).hasAuthority("SCOPE_shinobi:write")

                        .pathMatchers(
                                HttpMethod.DELETE,
                                "/api/shinobis/**"
                        ).hasAuthority("SCOPE_shinobi:write")

                        // Mission permissions
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:read")

                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .pathMatchers(
                                HttpMethod.PUT,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .pathMatchers(
                                HttpMethod.DELETE,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .pathMatchers(
                                HttpMethod.PATCH,
                                "/api/missions/*/complete"
                        ).hasAuthority("SCOPE_mission:write")

                        // Deny unsupported methods on these API paths
                        .pathMatchers("/api/shinobis/**", "/api/missions/**").denyAll()

                        .pathMatchers(HttpMethod.GET, "/api/teams/**").hasAuthority("SCOPE_team:read")

                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/teams",
                                "/api/teams/*/members"
                        ).hasAuthority("SCOPE_team:write")

                        .pathMatchers(
                                HttpMethod.DELETE,
                                "/api/teams/*/members/*"
                        ).hasAuthority("SCOPE_team:write")

                        .pathMatchers(
                                HttpMethod.PUT,
                                "/api/teams/**"
                        ).hasAuthority("SCOPE_team:write")

                        .pathMatchers(
                                HttpMethod.DELETE,
                                "/api/teams/*"
                        ).hasAuthority("SCOPE_team:write")

                        .pathMatchers(
                                HttpMethod.GET, "/api/rewards/**"
                        ).hasAuthority("SCOPE_reward:read")

                        .pathMatchers("/api/teams/**").denyAll()
                        // All remaining requests require authentication
                        .anyExchange().authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults())
                )

                .build();
    }
}