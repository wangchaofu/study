package com.example.cloud.gateway.exception;

import com.example.cloud.gateway.trace.GatewayTraceIdFilter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 网关自身异常的全局兜底处理器。
 *
 * <p>该处理器只处理网关链路中抛出的异常，例如路由、负载均衡、连接下游失败等。
 * 下游服务已经正常返回的响应不在这里改写，避免网关误覆盖下游业务异常提示。</p>
 */
@Component
@Order(-2)
public class GatewayGlobalExceptionHandler implements ErrorWebExceptionHandler {

    public static final String TRACE_ID_HEADER = GatewayTraceIdFilter.TRACE_ID_HEADER;

    private static final Logger logger = LoggerFactory.getLogger(GatewayGlobalExceptionHandler.class);

    private static final String SYSTEM_BUSY_MESSAGE = "系统繁忙，请稍后重试";

    private final ObjectMapper objectMapper;

    public GatewayGlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 把网关系统异常转换成统一 JSON 响应。
     *
     * <p>系统异常的真实 message 可能包含内部地址、依赖名称或调用细节，不能直接返回前端。
     * 因此这里返回固定兜底文案，并带上 TraceId；开发人员可用 TraceId 在日志中找到完整异常堆栈。</p>
     */
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable exception) {
        String traceId = resolveTraceId(exchange);
        MDC.put(GatewayTraceIdFilter.MDC_TRACE_ID_KEY, traceId);
        logger.error("网关系统异常，traceId={}", traceId, exception);

        byte[] body = toJsonBytes(traceId);
        exchange.getResponse().setStatusCode(HttpStatus.OK);
        exchange.getResponse().getHeaders().set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        exchange.getResponse().getHeaders().set(TRACE_ID_HEADER, traceId);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body);

        return exchange.getResponse()
                .writeWith(Mono.just(buffer))
                .doFinally(signalType -> MDC.remove(GatewayTraceIdFilter.MDC_TRACE_ID_KEY));
    }

    private String resolveTraceId(ServerWebExchange exchange) {
        String traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }
        traceId = MDC.get(GatewayTraceIdFilter.MDC_TRACE_ID_KEY);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }
        return UUID.randomUUID().toString();
    }

    private byte[] toJsonBytes(String traceId) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("code", -1);
        response.put("message", SYSTEM_BUSY_MESSAGE);
        response.put("data", null);
        response.put("traceId", traceId);
        try {
            return objectMapper.writeValueAsBytes(response);
        } catch (JsonProcessingException exception) {
            String fallback = "{\"code\":-1,\"message\":\"" + SYSTEM_BUSY_MESSAGE
                    + "\",\"data\":null,\"traceId\":\"" + traceId + "\"}";
            return fallback.getBytes(StandardCharsets.UTF_8);
        }
    }
}
