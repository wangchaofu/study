package com.example.cloud.common.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.UUID;

/**
 * 下游 Servlet 服务的 TraceId 入口过滤器。
 *
 * <p>每个 HTTP 请求进入下游服务时，本过滤器都会优先读取网关透传的 {@code X-Trace-Id}。
 * 如果请求不是从网关进入，或者调用方没有传 TraceId，则在服务内生成一个新的 UUID。
 * 随后把 TraceId 写入 Logback MDC，这样当前线程打印的日志都会自动带上 {@code traceId}。</p>
 */
public class TraceIdFilter implements Filter, Ordered {

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    /**
     * 为一次 Servlet 请求建立 TraceId 上下文。
     *
     * <p>必须在 finally 中清理 MDC。Servlet 容器会复用工作线程，如果不清理，
     * 下一个请求可能会沿用上一个请求的 TraceId，导致日志串号，排查问题时会非常误导。</p>
     */
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String traceId = resolveTraceId(request);

        MDC.put(TraceIdConstants.MDC_TRACE_ID_KEY, traceId);
        response.setHeader(TraceIdConstants.TRACE_ID_HEADER, traceId);
        try {
            chain.doFilter(servletRequest, servletResponse);
        } finally {
            MDC.remove(TraceIdConstants.MDC_TRACE_ID_KEY);
        }
    }

    /**
     * 优先复用请求头中的 TraceId，以保证“浏览器 -> 网关 -> 下游服务”的日志能用同一个 ID 串起来。
     * 如果调用方没有传入 TraceId，就生成新的 UUID，保证任何入口请求都有可搜索的跟踪标识。
     */
    private String resolveTraceId(HttpServletRequest request) {
        String traceId = request.getHeader(TraceIdConstants.TRACE_ID_HEADER);
        if (StringUtils.hasText(traceId)) {
            return traceId;
        }
        return UUID.randomUUID().toString();
    }
}
