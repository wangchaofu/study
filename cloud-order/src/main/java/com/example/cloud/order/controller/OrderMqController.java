package com.example.cloud.order.controller;

import com.example.cloud.order.config.FanoutRabbitConfig;
import com.example.cloud.order.config.RabbitConfig;
import com.example.cloud.order.config.TopicRabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RabbitMQ 生产者
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/mq")
public class OrderMqController {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 模拟下单
     */
    @GetMapping("/createOrder")
    public String createOrder() {

        log.info("开始创建订单");

        // 模拟订单消息
        String message = "订单创建成功，用户ID=1001";

        /**
         * 发送消息
         *
         * 参数1：交换机
         * 参数2：routingKey
         * 参数3：消息内容
         */
        rabbitTemplate.convertAndSend(
                RabbitConfig.ORDER_EXCHANGE,
                RabbitConfig.ORDER_ROUTING_KEY,
                message
        );

        log.info("订单消息发送成功");

        return "订单创建成功";
    }

    @GetMapping("/fanout")
    public String sendFanout() {
        rabbitTemplate.convertAndSend(
                FanoutRabbitConfig.FANOUT_EXCHANGE,
                "",
                "订单创建成功，广播通知短信和邮件"
        );

        return "Fanout 消息发送成功";
    }

    @GetMapping("/topic/sms")
    public String sendTopicSms() {
        rabbitTemplate.convertAndSend(
                TopicRabbitConfig.TOPIC_EXCHANGE,
                "order.sms",
                "订单短信通知"
        );
        log.info("订单短信通知-发送消息成功");
        return "Topic SMS 消息发送成功";
    }

    @GetMapping("/topic/pay")
    public String sendTopicPay() {
        rabbitTemplate.convertAndSend(
                TopicRabbitConfig.TOPIC_EXCHANGE,
                "order.pay.success",
                "订单支付成功日志"
        );
        log.info("订单支付成功日志-发送消息成功");
        return "Topic Pay 消息发送成功";
    }
}
