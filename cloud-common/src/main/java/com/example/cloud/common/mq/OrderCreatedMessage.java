package com.example.cloud.common.mq;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单创建事件消息
 *
 * 注意：
 * MQ 中传递的应该是业务事件，而不是数据库实体。
 */
@Data
public class OrderCreatedMessage {
    private Long orderId;

    private Long userId;

    private BigDecimal amount;

    private LocalDateTime createTime;
}
