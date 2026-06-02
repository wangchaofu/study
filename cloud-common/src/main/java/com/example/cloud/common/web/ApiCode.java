package com.example.cloud.common.web;

/**
 * 统一响应码与固定提示文案。
 *
 * <p>这个类放在 cloud-common 中，是为了让网关和所有下游服务在异常响应上使用同一套语义。
 * 业务失败和系统失败目前都使用 {@link #FAILED}，前端通过 {@code message} 展示具体提示。</p>
 */
public final class ApiCode {

    public static final int SUCCESS = 0;

    public static final int FAILED = -1;

    public static final String MSG_SUCCESS = "成功";

    public static final String MSG_FAILED = "失败";

    /**
     * 系统异常的统一前端提示。
     *
     * <p>系统异常通常包含数据库、网络、空指针、第三方依赖等不可预测问题。
     * 这些真实异常信息不应该直接返回给前端，避免泄露内部实现细节或敏感信息。</p>
     */
    public static final String MSG_SYSTEM_BUSY = "系统繁忙，请稍后重试";

    private ApiCode() {
    }
}
