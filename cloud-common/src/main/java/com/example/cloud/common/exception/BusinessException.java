package com.example.cloud.common.exception;

/**
 * 可预测的业务异常。
 *
 * <p>业务异常表示系统已经明确知道失败原因，例如参数非法、数据不存在、状态不允许等。
 * 全局异常处理器会把 {@link #getMessage()} 原样返回给前端，让用户看到具体可理解的失败提示。</p>
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
