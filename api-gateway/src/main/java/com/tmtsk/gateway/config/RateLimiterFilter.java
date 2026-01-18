package com.tmtsk.gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.ConsumptionProbe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Rate Limiter Filter Factory
 * Applies rate limiting to incoming requests
 */
@Component
public class RateLimiterFilter extends AbstractGatewayFilterFactory<RateLimiterFilter.Config> {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterFilter.class);

    private final RateLimiterConfig rateLimiterConfig;
    private final ObjectMapper objectMapper;

    public RateLimiterFilter(RateLimiterConfig rateLimiterConfig, ObjectMapper objectMapper) {
        super(Config.class);
        this.rateLimiterConfig = rateLimiterConfig;
        this.objectMapper = objectMapper;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String clientId = exchange.getRequest().getHeaders().getFirst("X-Client-Id");
            if (clientId == null) {
                clientId = exchange.getRequest().getRemoteAddress() != null 
                        ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                        : "unknown";
            }

            final String finalClientId = clientId;
            if (!rateLimiterConfig.allowRequest(finalClientId)) {
                log.warn("Rate limit exceeded for client: {}", finalClientId);
                return handleRateLimitExceeded(exchange);
            }

            return chain.filter(exchange);
        };
    }

    private Mono<Void> handleRateLimitExceeded(org.springframework.web.server.ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", "Rate limit exceeded. Maximum 100 requests per minute allowed.");
        errorResponse.put("errorCode", "RATE_LIMIT_EXCEEDED");

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(errorResponse);
        } catch (Exception e) {
            log.error("Error serializing rate limit response", e);
            bytes = "{\"error\": \"Rate limit exceeded\"}".getBytes(StandardCharsets.UTF_8);
        }

        exchange.getResponse().getHeaders().setContentLength(bytes.length);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
    }

    public static class Config {
    }
}