package com.example.cloud.common.web;

/**
 * TraceId 链路追踪常量。
 *
 * <p>请求头名称和 MDC key 必须在网关、下游服务、日志 pattern 中保持一致。
 * 一旦这些字符串散落在各处，后续排查链路问题时很容易出现“头传了但日志没有”的错位。</p>
 */
public final class TraceIdConstants {

    /**
     * 网关和下游服务之间传递 TraceId 的 HTTP 请求头。
     */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * Logback MDC 中保存 TraceId 的 key，对应日志 pattern 中的 %X{traceId}。
     */
    public static final String MDC_TRACE_ID_KEY = "traceId";

    private TraceIdConstants() {
    }
}
