package com.example.cloud.common.web;

import com.example.cloud.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 下游服务统一异常处理器。
 *
 * <p>这里集中区分两类异常：业务异常是可预测失败，直接返回业务提示；
 * 系统异常是不可预测失败，只返回统一兜底文案，并把 TraceId 返回给前端用于日志检索。</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理可预测的业务异常。
     *
     * <p>业务异常的 message 是服务端主动抛出的用户可读提示，因此可以原样返回。
     * 按计划约定，业务异常默认不强制返回 traceId，避免前端把可预期失败也当成系统故障。</p>
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseInfo handleBusinessException(BusinessException exception) {
        return ResponseInfo.businessFailure(exception.getMessage());
    }

    /**
     * 处理不可预测的系统异常。
     *
     * <p>系统异常不能把真实 message 返回给前端，因为其中可能包含 SQL、表名、机器地址、
     * 第三方返回内容等内部细节。这里记录完整异常日志，并返回统一文案和 TraceId，
     * 让开发人员可以根据前端提供的 TraceId 在日志平台定位完整堆栈。</p>
     */
    @ExceptionHandler(Exception.class)
    public ResponseInfo handleSystemException(Exception exception) {
        String traceId = MDC.get(TraceIdConstants.MDC_TRACE_ID_KEY);
        logger.error("系统异常，traceId={}", traceId, exception);
        return ResponseInfo.systemFailure(traceId);
    }
}
