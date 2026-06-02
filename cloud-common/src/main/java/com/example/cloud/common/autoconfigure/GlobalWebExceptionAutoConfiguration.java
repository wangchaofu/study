package com.example.cloud.common.autoconfigure;

import com.example.cloud.common.web.GlobalExceptionHandler;
import com.example.cloud.common.web.TraceIdFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * 下游 Web 服务异常处理自动配置。
 *
 * <p>各业务模块已经依赖 cloud-common，但包名并不在业务应用的默认扫描路径下。
 * 使用 Spring Boot 3 的 AutoConfiguration 后，只要模块引入 cloud-common，
 * TraceId 过滤器和全局异常处理器就会自动注册，避免每个服务启动类手写 @Import。</p>
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class GlobalWebExceptionAutoConfiguration {

    /**
     * 注册 TraceId 过滤器。
     *
     * <p>使用 ConditionalOnMissingBean 是为了给业务服务留出覆盖空间：
     * 如果某个服务未来需要更复杂的 TraceId 生成策略，可以声明自己的 TraceIdFilter。</p>
     */
    @Bean
    @ConditionalOnMissingBean
    public TraceIdFilter traceIdFilter() {
        return new TraceIdFilter();
    }

    /**
     * 注册统一异常处理器。
     *
     * <p>业务服务中没有自定义处理器时使用公共实现；如果未来某个服务需要特殊异常格式，
     * 可以自己提供 GlobalExceptionHandler 类型的 bean 来替换。</p>
     */
    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
