package com.example.cloud.bms.listener;

import com.example.cloud.bms.config.VisitExportMqConfig;
import com.example.cloud.bms.dto.VisitExportTaskMessage;
import com.example.cloud.bms.entity.ExpenseForecastExportTaskEntity;
import com.example.cloud.bms.enums.ExportTaskStatus;
import com.example.cloud.bms.mapper.ExpenseForecastExportTaskMapper;
import com.example.cloud.bms.service.impl.VisitExportTaskProducer;
import com.example.cloud.bms.service.impl.VisitRecordExportWorker;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 回访清单导出任务消费者。
 *
 * <p>该监听器用于消费 RabbitMQ 中的“回访清单导出任务消息”，
 * 接收到消息后，根据消息中的 taskId 查询导出任务表，并触发真正的 Excel 导出逻辑。</p>
 *
 * <p>整体设计思路：</p>
 * <ul>
 *     <li>接口层创建导出任务，向任务表插入一条 PENDING 状态的任务记录；</li>
 *     <li>生产者发送导出消息到 RabbitMQ；</li>
 *     <li>当前消费者监听导出队列，拿到 taskId 后执行导出；</li>
 *     <li>导出成功后确认消息 ACK；</li>
 *     <li>导出失败后根据重试次数决定进入重试队列或死信队列；</li>
 *     <li>通过任务状态和 taskId 实现幂等控制，避免重复导出。</li>
 * </ul>
 *
 * <p>注意：</p>
 * <ul>
 *     <li>该类使用手动 ACK/NACK 机制，不依赖 RabbitMQ 自动确认；</li>
 *     <li>只有在任务已经成功处理，或者确认该消息无需再处理时，才会 ACK；</li>
 *     <li>异常情况下不会简单丢弃消息，而是走重试或死信逻辑。</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VisitExportTaskListener {

    /**
     * 最大重试次数。
     *
     * <p>当导出任务执行失败时，会先增加任务表中的 retry_count。
     * 如果当前重试次数小于等于该值，则将消息重新发送到重试队列；
     * 如果超过该值，则认为任务多次失败，不再重试，标记任务失败并进入死信队列。</p>
     *
     * <p>这里设置为 3，表示最多允许进入重试流程 3 次。</p>
     */
    private static final int MAX_RETRY_COUNT = 3;

    /**
     * 导出任务表 Mapper。
     *
     * <p>用于查询任务、更新重试次数、标记任务失败等。
     * 虽然当前类是“回访清单导出消费者”，但这里复用了
     * ExpenseForecastExportTaskMapper，说明你的导出任务表可能是通用任务表。</p>
     */
    private final ExpenseForecastExportTaskMapper taskMapper;

    /**
     * 回访清单导出任务消息生产者。
     *
     * <p>当前消费者在任务失败但未超过最大重试次数时，
     * 会调用该生产者把消息发送到重试队列。</p>
     *
     * <p>通常重试队列会配置 TTL。消息进入重试队列后不会立即重新消费，
     * 等 TTL 到期后再通过死信交换机回到正常业务队列，从而实现延迟重试。</p>
     */
    private final VisitExportTaskProducer producer;

    /**
     * 回访清单导出执行器。
     *
     * <p>真正的导出逻辑在该组件中完成，例如：</p>
     * <ul>
     *     <li>根据 taskId 查询任务参数；</li>
     *     <li>查询回访清单数据；</li>
     *     <li>生成 Excel 文件；</li>
     *     <li>保存文件到本地、NAS 或对象存储；</li>
     *     <li>更新导出任务状态为 SUCCESS 或 FAILED。</li>
     * </ul>
     *
     * <p>当前 Listener 不直接写导出细节，只负责消息消费和异常控制。</p>
     */
    private final VisitRecordExportWorker exportWorker;

    /**
     * 消费回访清单导出任务消息，执行异步导出并处理 RabbitMQ 消息确认。
     *
     * <p>该方法会监听 {@link VisitExportMqConfig#VISIT_EXPORT_QUEUE} 队列。
     * 队列中每一条消息都会反序列化为 {@link VisitExportTaskMessage}，
     * 消息中至少应包含 taskId，用于定位任务表中的导出任务。</p>
     *
     * <p>核心流程：</p>
     * <ol>
     *     <li>从原始 RabbitMQ 消息中获取 deliveryTag；</li>
     *     <li>根据 taskId 查询任务表；</li>
     *     <li>如果任务不存在，说明消息已经没有业务意义，直接 ACK；</li>
     *     <li>如果任务已经是 SUCCESS 或 FAILED，说明任务已经处于终态，直接 ACK，避免重复处理；</li>
     *     <li>如果任务还未完成，则调用 exportWorker 执行真正的导出；</li>
     *     <li>导出成功后 ACK 当前消息；</li>
     *     <li>导出失败后进入 handleFailure 方法，按重试次数决定重试或死信。</li>
     * </ol>
     *
     * <p>为什么要手动 ACK？</p>
     * <ul>
     *     <li>导出任务是耗时任务，不能在消息刚收到时就确认；</li>
     *     <li>只有业务真正处理成功后 ACK，才能避免消息丢失；</li>
     *     <li>失败时可以根据业务规则决定重试、拒绝或进入死信队列。</li>
     * </ul>
     *
     * @param taskMessage 导出任务消息，包含任务 ID 等业务信息
     * @param channel RabbitMQ 原生通道，用于手动 ACK、Reject 消息
     * @param rawMessage Spring AMQP 原始消息对象，用于获取 deliveryTag 等消息元数据
     * @throws Exception 如果 ACK、Reject 或业务处理过程中发生异常，会向外抛出
     */
    @RabbitListener(queues = VisitExportMqConfig.VISIT_EXPORT_QUEUE)
    public void consume(VisitExportTaskMessage taskMessage, Channel channel, Message rawMessage) throws Exception {
        /*
         * deliveryTag 是 RabbitMQ 对当前 channel 中消息投递的唯一标识。
         *
         * 手动 ACK、Reject、NACK 时都需要带上该值，用来告诉 RabbitMQ：
         * 当前这条消息已经成功消费，或者消费失败需要拒绝。
         *
         * 注意：
         * deliveryTag 只在当前 Channel 内有意义，不是全局唯一 ID。
         */
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();

        try {
            /*
             * 根据消息中的 taskId 查询导出任务表。
             *
             * 这里的 taskId 是业务任务 ID，不是 RabbitMQ 消息 ID。
             * 消费者不直接相信消息本身，而是回查数据库中的任务记录，
             * 这样可以保证任务状态以数据库为准。
             */
            ExpenseForecastExportTaskEntity task = taskMapper.selectByTaskId(taskMessage.getTaskId());

            /*
             * 如果任务不存在，说明这条消息已经没有可处理的业务对象。
             *
             * 常见原因：
             * 1. 任务被人工删除；
             * 2. 数据被清理；
             * 3. 生产者发送了无效 taskId；
             * 4. 消息重复投递，但任务记录已经不存在。
             *
             * 这种情况不应该反复重试，因为重试也找不到任务。
             * 所以直接 ACK，告诉 RabbitMQ 当前消息处理完毕，避免消息一直堆积。
             */
            if (task == null) {
                channel.basicAck(deliveryTag, false);
                return;
            }

            /*
             * 幂等保护：如果任务已经处于终态，则不再重复执行导出。
             *
             * SUCCESS 表示已经导出成功。
             * FAILED 表示已经最终失败。
             *
             * RabbitMQ 在网络抖动、消费者异常、手动重试等场景下可能出现重复投递。
             * 如果不做幂等判断，可能导致同一个任务重复生成文件、重复写数据库、重复占用资源。
             */
            if (ExportTaskStatus.SUCCESS.name().equals(task.getStatus())
                    || ExportTaskStatus.FAILED.name().equals(task.getStatus())) {
                channel.basicAck(deliveryTag, false);
                return;
            }

            /*
             * 执行真正的回访清单 Excel 导出。
             *
             * 建议 exportWorker.export 内部也要做好状态控制，例如：
             * 1. 将任务状态从 PENDING 更新为 RUNNING；
             * 2. 查询导出数据；
             * 3. 写入 Excel；
             * 4. 保存文件路径；
             * 5. 成功后更新 SUCCESS；
             * 6. 失败时抛出异常，由当前 Listener 统一处理重试和死信。
             *
             * 如果系统是多消费者或多实例部署，export 方法内部最好使用类似：
             *
             * UPDATE task
             * SET status = 'RUNNING'
             * WHERE task_id = ?
             *   AND status IN ('PENDING', 'RUNNING')
             *
             * 或者更严格地只允许 PENDING -> RUNNING，
             * 以避免多个消费者并发处理同一任务。
             */
            exportWorker.export(taskMessage.getTaskId());

            /*
             * 导出没有抛异常，说明业务处理成功。
             *
             * basicAck(deliveryTag, false) 表示：
             * 只确认当前这条消息，不批量确认之前的消息。
             *
             * 第二个参数 multiple：
             * false：只确认当前 deliveryTag 对应的消息；
             * true：确认当前 deliveryTag 及之前所有未确认消息。
             *
             * 消费业务中通常使用 false，更安全。
             */
            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            /*
             * 捕获导出过程中的所有异常，统一进入失败处理流程。
             *
             * 失败处理逻辑包括：
             * 1. 增加任务重试次数；
             * 2. 判断是否超过最大重试次数；
             * 3. 未超过则发送到重试队列；
             * 4. 超过则标记任务失败，并拒绝当前消息进入死信队列。
             */
            handleFailure(taskMessage, channel, deliveryTag, ex);
        }
    }

    /**
     * 处理消费失败。
     *
     * <p>失败处理分为两种情况：</p>
     *
     * <ol>
     *     <li>
     *         未超过最大重试次数：
     *         <ul>
     *             <li>把当前消息重新发送到重试队列；</li>
     *             <li>ACK 当前原始消息，避免原始消息重复堆积；</li>
     *             <li>等待重试队列 TTL 到期后，再重新回到正常队列消费。</li>
     *         </ul>
     *     </li>
     *     <li>
     *         超过最大重试次数：
     *         <ul>
     *             <li>将任务表状态更新为 FAILED；</li>
     *             <li>记录失败原因；</li>
     *             <li>Reject 当前消息且 requeue=false；</li>
     *             <li>RabbitMQ 根据队列死信配置，将消息投递到死信队列。</li>
     *         </ul>
     *     </li>
     * </ol>
     *
     * <p>为什么未超过重试次数时要 ACK 当前消息？</p>
     * <p>
     * 因为代码已经主动调用 producer.sendRetry(taskMessage) 发送了一条新的重试消息。
     * 如果当前消息不 ACK，RabbitMQ 还会继续投递当前消息，可能导致同一任务被重复重试。
     * 所以这里的策略是：当前消息消费完毕，新的重试消息交给重试队列管理。
     * </p>
     *
     * <p>为什么超过次数时使用 basicReject 而不是 basicAck？</p>
     * <p>
     * 因为希望 RabbitMQ 根据队列的死信交换机配置，把当前消息路由到死信队列。
     * basicReject(deliveryTag, false) 表示拒绝当前消息且不重新入原队列。
     * 如果当前业务队列配置了 DLX，则该消息会进入死信队列。
     * </p>
     *
     * @param taskMessage 当前消费失败的导出任务消息
     * @param channel RabbitMQ 通道
     * @param deliveryTag 当前消息在 Channel 内的投递标识
     * @param ex 导出或消费过程中抛出的异常
     * @throws Exception 如果更新任务状态、发送重试消息、ACK 或 Reject 失败，则继续向外抛出
     */
    private void handleFailure(VisitExportTaskMessage taskMessage,
                               Channel channel,
                               long deliveryTag,
                               Exception ex) throws Exception {
        /*
         * 先增加数据库中的重试次数。
         *
         * 这样做的好处：
         * 1. 重试次数持久化，不依赖内存；
         * 2. 服务重启后仍然能知道该任务已经重试过几次；
         * 3. 多次消费失败可以统一基于数据库状态判断。
         *
         * 注意：
         * increaseRetryCount 最好是原子 SQL，例如：
         * UPDATE task SET retry_count = COALESCE(retry_count, 0) + 1 WHERE task_id = ?
         */
        taskMapper.increaseRetryCount(taskMessage.getTaskId());

        /*
         * 重新查询任务，拿到最新 retry_count。
         *
         * 因为上一步只是执行 update，这里需要再 select 一次才能得到更新后的值。
         */
        ExpenseForecastExportTaskEntity task = taskMapper.selectByTaskId(taskMessage.getTaskId());

        /*
         * 如果任务不存在，或者 retry_count 为空，则兜底认为当前是第 1 次失败。
         *
         * 正常情况下 task 不应该为空，因为消息是由任务创建流程发出的。
         * 但为了防止任务被删除、数据异常等情况，这里做了防御式处理。
         */
        int retryCount = task == null || task.getRetryCount() == null ? 1 : task.getRetryCount();

        /*
         * 如果当前重试次数没有超过最大重试次数，则进入延迟重试流程。
         *
         * 这里使用 <= MAX_RETRY_COUNT，表示 retryCount 为 1、2、3 时都会进入重试队列。
         * 当 retryCount 为 4 时，才会进入最终失败和死信流程。
         */
        if (retryCount <= MAX_RETRY_COUNT) {
            /*
             * 发送到重试队列。
             *
             * 重试队列通常不被消费者直接消费，而是配置 TTL。
             * 消息在重试队列等待一段时间后，会通过死信交换机重新回到正常业务队列。
             *
             * 这样可以避免失败后立即重试，给数据库、文件系统、下游服务一点恢复时间。
             */
            producer.sendRetry(taskMessage);

            /*
             * 确认当前原始消息。
             *
             * 当前消息已经被转换成一条新的重试消息，因此原始消息应该 ACK 掉。
             * 否则会出现“原始消息继续投递 + 重试消息也投递”的重复消费问题。
             */
            channel.basicAck(deliveryTag, false);

            /*
             * 记录警告日志。
             *
             * 这里使用 warn 而不是 error，是因为任务还没有最终失败，
             * 系统还会继续重试，属于可恢复异常。
             */
            log.warn("回访清单导出任务失败，进入重试队列，taskId={}, retryCount={}",
                    taskMessage.getTaskId(), retryCount, ex);
            return;
        }

        /*
         * 执行到这里，说明任务已经超过最大重试次数。
         *
         * 这时不应该继续重试，否则可能造成：
         * 1. 消息无限循环；
         * 2. 数据库压力持续增加；
         * 3. 日志持续刷屏；
         * 4. 用户一直看到 RUNNING 或 PENDING。
         *
         * 所以这里将任务标记为 FAILED，并记录失败原因。
         */
        taskMapper.markFailed(taskMessage.getTaskId(), trimFailReason(ex.getMessage()), LocalDateTime.now());

        /*
         * 拒绝当前消息，并且不重新放回原队列。
         *
         * basicReject(deliveryTag, false) 的含义：
         * 1. 拒绝当前消息；
         * 2. requeue=false，不再回到当前队列；
         * 3. 如果队列配置了死信交换机，则消息进入死信队列；
         * 4. 如果没有配置死信交换机，则消息会被 RabbitMQ 丢弃。
         *
         * 因此要确认 VisitExportMqConfig 中业务队列已经配置了 DLX。
         */
        channel.basicReject(deliveryTag, false);

        /*
         * 记录错误日志。
         *
         * 此时任务已经最终失败，消息会进入死信队列，通常需要人工排查：
         * 1. 查看异常堆栈；
         * 2. 查看任务参数；
         * 3. 查看死信队列消息；
         * 4. 修复问题后决定是否人工补偿。
         */
        log.error("回访清单导出任务超过最大重试次数，进入死信队列，taskId={}",
                taskMessage.getTaskId(), ex);
    }

    /**
     * 限制失败原因长度。
     *
     * <p>失败原因通常会写入数据库字段，例如 fail_reason。
     * 如果异常信息过长，可能超过数据库字段长度，导致 markFailed 本身也失败。
     * 所以这里统一做长度截断。</p>
     *
     * <p>如果异常信息为空，则返回一个默认失败原因，避免数据库中记录空字符串，
     * 也方便前端展示。</p>
     *
     * @param reason 原始异常信息
     * @return 截断后的失败原因，最长 1000 个字符
     */
    private String trimFailReason(String reason) {
        if (reason == null) {
            return "回访清单导出失败";
        }
        return reason.length() > 1000 ? reason.substring(0, 1000) : reason;
    }
}