package com.example.cloud.common.web;

import com.example.cloud.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    @Test
    void shouldReturnBusinessMessageForBusinessException() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseInfo response = handler.handleBusinessException(new BusinessException("余额不足"));

        assertThat(response.getCode()).isEqualTo(ApiCode.FAILED);
        assertThat(response.getMessage()).isEqualTo("余额不足");
        assertThat(response.getData()).isNull();
        assertThat(response.getTraceId()).isNull();
    }

    @Test
    void shouldReturnFallbackMessageAndTraceIdForSystemException() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        MDC.put(TraceIdConstants.MDC_TRACE_ID_KEY, "trace-for-error");

        try {
            ResponseInfo response = handler.handleSystemException(new RuntimeException("database password leaked"));

            assertThat(response.getCode()).isEqualTo(ApiCode.FAILED);
            assertThat(response.getMessage()).isEqualTo(ApiCode.MSG_SYSTEM_BUSY);
            assertThat(response.getData()).isNull();
            assertThat(response.getTraceId()).isEqualTo("trace-for-error");
        } finally {
            MDC.clear();
        }
    }
}
