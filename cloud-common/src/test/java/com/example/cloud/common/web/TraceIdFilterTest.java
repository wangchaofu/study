package com.example.cloud.common.web;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class TraceIdFilterTest {

    @Test
    void shouldReuseTraceIdFromRequestHeader() throws Exception {
        TraceIdFilter filter = new TraceIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(TraceIdConstants.TRACE_ID_HEADER, "trace-from-gateway");

        FilterChain chain = (servletRequest, servletResponse) -> {
            assertThat(MDC.get(TraceIdConstants.MDC_TRACE_ID_KEY)).isEqualTo("trace-from-gateway");
            assertThat(((MockHttpServletResponse) servletResponse).getHeader(TraceIdConstants.TRACE_ID_HEADER))
                    .isEqualTo("trace-from-gateway");
        };

        filter.doFilter(request, response, chain);

        assertThat(MDC.get(TraceIdConstants.MDC_TRACE_ID_KEY)).isNull();
    }

    @Test
    void shouldGenerateTraceIdWhenRequestHeaderIsMissing() throws Exception {
        TraceIdFilter filter = new TraceIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (servletRequest, servletResponse) -> {
            assertThat(MDC.get(TraceIdConstants.MDC_TRACE_ID_KEY)).isNotBlank();
            assertThat(((MockHttpServletResponse) servletResponse).getHeader(TraceIdConstants.TRACE_ID_HEADER))
                    .isEqualTo(MDC.get(TraceIdConstants.MDC_TRACE_ID_KEY));
        };

        filter.doFilter(request, response, chain);

        assertThat(MDC.get(TraceIdConstants.MDC_TRACE_ID_KEY)).isNull();
    }
}
