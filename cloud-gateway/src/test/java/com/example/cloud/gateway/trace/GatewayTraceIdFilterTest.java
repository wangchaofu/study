package com.example.cloud.gateway.trace;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class GatewayTraceIdFilterTest {

    @Test
    void shouldReuseIncomingTraceIdAndForwardItToDownstream() {
        GatewayTraceIdFilter filter = new GatewayTraceIdFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/user/hello")
                        .header(GatewayTraceIdFilter.TRACE_ID_HEADER, "trace-from-browser"));

        GatewayFilterChain chain = forwardedExchange -> {
            assertThat(forwardedExchange.getRequest().getHeaders().getFirst(GatewayTraceIdFilter.TRACE_ID_HEADER))
                    .isEqualTo("trace-from-browser");
            assertThat(forwardedExchange.getResponse().getHeaders().getFirst(GatewayTraceIdFilter.TRACE_ID_HEADER))
                    .isEqualTo("trace-from-browser");
            assertThat(MDC.get(GatewayTraceIdFilter.MDC_TRACE_ID_KEY)).isEqualTo("trace-from-browser");
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();
        assertThat(MDC.get(GatewayTraceIdFilter.MDC_TRACE_ID_KEY)).isNull();
    }

    @Test
    void shouldGenerateTraceIdWhenIncomingHeaderIsMissing() {
        GatewayTraceIdFilter filter = new GatewayTraceIdFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/user/hello"));

        GatewayFilterChain chain = forwardedExchange -> {
            String traceId = forwardedExchange.getRequest().getHeaders().getFirst(GatewayTraceIdFilter.TRACE_ID_HEADER);
            assertThat(traceId).isNotBlank();
            assertThat(forwardedExchange.getResponse().getHeaders().getFirst(GatewayTraceIdFilter.TRACE_ID_HEADER))
                    .isEqualTo(traceId);
            assertThat(MDC.get(GatewayTraceIdFilter.MDC_TRACE_ID_KEY)).isEqualTo(traceId);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();
        assertThat(MDC.get(GatewayTraceIdFilter.MDC_TRACE_ID_KEY)).isNull();
    }
}
