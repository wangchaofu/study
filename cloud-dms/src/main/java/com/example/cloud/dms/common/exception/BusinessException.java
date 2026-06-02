package com.example.cloud.dms.common.exception;

/**
 * DMS 模块历史业务异常兼容类。
 *
 * <p>新的全局异常处理统一识别 cloud-common 中的 BusinessException。
 * 这里继承公共异常类，是为了兼容仍然引用旧包名的历史代码，避免旧异常绕过全局异常处理。</p>
 */
@Deprecated
public class BusinessException extends com.example.cloud.common.exception.BusinessException {
    public BusinessException(String message) {
        super(message);
    }
}
