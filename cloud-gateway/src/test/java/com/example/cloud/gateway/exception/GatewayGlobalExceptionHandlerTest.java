package com.example.cloud.gateway.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class GatewayGlobalExceptionHandlerTest {

    @Test
    void shouldReturnSystemBusyMessageAndTraceIdForGatewayException() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        GatewayGlobalExceptionHandler handler = new GatewayGlobalExceptionHandler(objectMapper);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/user/hello")
                        .header(GatewayGlobalExceptionHandler.TRACE_ID_HEADER, "trace-from-gateway"));

        StepVerifier.create(handler.handle(exchange, new RuntimeException("load balancer failed"))).verifyComplete();

        String body = exchange.getResponse().getBody()
                .reduce(new StringBuilder(), (builder, buffer) -> builder.append(read(buffer)))
                .map(StringBuilder::toString)
                .block();
        JsonNode json = objectMapper.readTree(body);

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(json.get("code").asInt()).isEqualTo(-1);
        assertThat(json.get("message").asText()).isEqualTo("系统繁忙，请稍后重试");
        assertThat(json.get("data").isNull()).isTrue();
        assertThat(json.get("traceId").asText()).isEqualTo("trace-from-gateway");
    }

    private static String read(DataBuffer buffer) {
        byte[] bytes = new byte[buffer.readableByteCount()];
        buffer.read(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
