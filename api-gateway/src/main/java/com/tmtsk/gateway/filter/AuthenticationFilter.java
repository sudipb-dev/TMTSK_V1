package com.tmtsk.gateway.filter;

import com.tmtsk.gateway.config.JwtTokenValidator;
import com.tmtsk.gateway.config.RateLimiterConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

/**
 * JWT Authentication Filter
 * Validates JWT tokens and checks authorization
 */
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationFilter.class);

    private final JwtTokenValidator tokenValidator;
    private final RateLimiterConfig rateLimiterConfig;

    public AuthenticationFilter(JwtTokenValidator tokenValidator, RateLimiterConfig rateLimiterConfig) {
        super(Config.class);
        this.tokenValidator = tokenValidator;
        this.rateLimiterConfig = rateLimiterConfig;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            log.debug("AuthenticationFilter applied to: {}", exchange.getRequest().getPath());

            if (isPublicEndpoint(exchange.getRequest().getPath().toString())) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Missing or invalid Authorization header");
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String token = authHeader.substring(7);

            if (!tokenValidator.validateToken(token)) {
                log.warn("Invalid JWT token");
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String username = tokenValidator.getUsernameFromToken(token);

            // Add username to request headers for downstream services
            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header("X-Username", username)
                    .header("X-Token", token)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        };
    }

    private boolean isPublicEndpoint(String path) {
        return path.contains("/api/v1/auth/login") ||
               path.contains("/api/v1/auth/register") ||
               path.contains("/api/v1/health") ||
               path.contains("/swagger-ui") ||
               path.contains("/v3/api-docs") ||
               path.contains("/actuator");
    }

    public static class Config {
    }
}