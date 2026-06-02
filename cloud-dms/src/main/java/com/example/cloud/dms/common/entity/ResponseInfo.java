package com.example.cloud.dms.common.entity;

/**
 * DMS 模块历史响应体兼容类。
 *
 * <p>新的统一响应体已经迁移到 cloud-common，并增加了 traceId 字段。
 * 保留这个子类可以兼容旧 import，同时让旧代码也具备系统异常 TraceId 响应能力。</p>
 */
@Deprecated
public class ResponseInfo extends com.example.cloud.common.web.ResponseInfo {

    public ResponseInfo(Integer code, String message, Object data) {
        super(code, message, data);
    }

    public ResponseInfo() {
        super();
    }
}
