package com.qaplatform.gateway.presentation.filter;

import com.qaplatform.gateway.application.usecase.ResolveUserContextUseCase;
import com.qaplatform.gateway.domain.model.AuthenticatedUser;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class UserContextPropagationFilter implements GlobalFilter, Ordered {

    private static final String USER_ID_HEADER = "X-User-Id";
    private final ResolveUserContextUseCase resolveUserContextUseCase;

    public UserContextPropagationFilter(ResolveUserContextUseCase resolveUserContextUseCase) {
        this.resolveUserContextUseCase = resolveUserContextUseCase;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        if (request.getMethod() == HttpMethod.OPTIONS || request.getURI().getPath().startsWith("/actuator")) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String devHeader = request.getHeaders().getFirst(USER_ID_HEADER);
        Optional<AuthenticatedUser> userOpt = resolveUserContextUseCase.resolve(authHeader, devHeader);

        if (userOpt.isEmpty()) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            byte[] body = "{\"errorCode\":\"UNAUTHORIZED\",\"message\":\"Authentification requise.\"}"
                    .getBytes(StandardCharsets.UTF_8);
            return exchange.getResponse().writeWith(
                    Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
        }

        ServerHttpRequest mutatedRequest = request.mutate()
                .headers(headers -> headers.remove(USER_ID_HEADER))
                .header(USER_ID_HEADER, userOpt.get().userId())
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
