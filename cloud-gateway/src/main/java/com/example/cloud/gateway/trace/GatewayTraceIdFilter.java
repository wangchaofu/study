package com.example.cloud.gateway.trace;

import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * 网关层 TraceId 全局过滤器。
 *
 * <p>网关是系统流量入口，因此它负责生成或复用 TraceId，并把 TraceId 透传给下游服务。
 * 下游服务拿到同一个 {@code X-Trace-Id} 后写入各自 MDC，开发人员就能用一个 ID 搜到整条链路。</p>
 */
@Component
public class GatewayTraceIdFilter implements GlobalFilter, Ordered {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    public static final String MDC_TRACE_ID_KEY = "traceId";

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    /**
     * 在网关转发前建立 TraceId 上下文，并把 TraceId 写入下游请求头。
     *
     * <p>这里优先复用浏览器或上游系统传入的 TraceId，方便多入口系统统一追踪；
     * 如果没有传入，则生成新的 UUID，保证每次请求都有可检索的跟踪 ID。
     * 响应结束后必须清理 MDC，避免响应式线程复用时把本次请求的 TraceId 带到其他请求日志中。</p>
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = resolveTraceId(exchange);
        MDC.put(MDC_TRACE_ID_KEY, traceId);

        ServerHttpRequest tracedRequest = exchange.getRequest()
                .mutate()
                .header(TRACE_ID_HEADER, traceId)
                .build();
        ServerWebExchange tracedExchange = exchange.mutate().request(tracedRequest).build();
        tracedExchange.getResponse().getHeaders().set(TRACE_ID_HEADER, traceId);

        return chain.filter(tracedExchange)
                .doFinally(signalType -> MDC.remove(MDC_TRACE_ID_KEY));
    }

    private String resolveTraceId(ServerWebExchange exchange) {
        String traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
        if (StringUtils.hasText(traceId)) {
            return traceId;
        }
        return UUID.randomUUID().toString();
    }
}
