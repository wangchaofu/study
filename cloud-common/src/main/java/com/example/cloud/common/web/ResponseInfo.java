package com.example.cloud.common.web;

import lombok.Data;

/**
 * 前后端交互的统一响应体。
 *
 * <p>新增 {@code traceId} 字段后，系统异常可以把本次请求的跟踪 ID 返回给前端。
 * 开发人员拿到该 ID 后，可以直接在日志平台按 {@code traceId} 搜索对应请求的完整日志链路。</p>
 */
@Data
public class ResponseInfo {

    /**
     * 业务响应码：0 表示成功，-1 表示失败。
     */
    private Integer code;

    /**
     * 面向前端展示的提示信息。
     */
    private String message;

    /**
     * 成功时承载业务数据；异常时通常为 null，避免混淆前端处理逻辑。
     */
    private Object data;

    /**
     * 系统异常对应的跟踪 ID。
     *
     * <p>按当前约定，业务异常默认不强制返回 traceId；系统异常必须返回 traceId，
     * 因为它是定位不可预测问题的核心凭据。</p>
     */
    private String traceId;

    public ResponseInfo() {
    }

    public ResponseInfo(Integer code, String message, Object data) {
        this(code, message, data, null);
    }

    public ResponseInfo(Integer code, String message, Object data, String traceId) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = traceId;
    }

    public static ResponseInfo success(Object data) {
        return new ResponseInfo(ApiCode.SUCCESS, ApiCode.MSG_SUCCESS, data);
    }

    public static ResponseInfo businessFailure(String message) {
        return new ResponseInfo(ApiCode.FAILED, message, null);
    }

    public static ResponseInfo systemFailure(String traceId) {
        return new ResponseInfo(ApiCode.FAILED, ApiCode.MSG_SYSTEM_BUSY, null, traceId);
    }
}
