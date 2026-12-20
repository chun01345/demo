package com.example.demo.es;

import com.example.demo.config.RabbitMqConfig;
import com.example.demo.mq.StudentSyncMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 学生数据变更 → MySQL 事务提交后发送 RabbitMQ 消息，由消费者写 ES。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StudentSearchSyncListener {

    private final RabbitTemplate rabbitTemplate;
    // 反射调用，监听 StudentSavedEvent事件
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSaved(StudentSavedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.STUDENT_SYNC_QUEUE,
                    StudentSyncMessage.save(event.student()));
        } catch (Exception e) {
            log.warn("发送学生同步消息失败 studentId={}: {}",
                    event.student().getStudentId(), e.getMessage());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDeleted(StudentDeletedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.STUDENT_SYNC_QUEUE,
                    StudentSyncMessage.delete(event.studentId()));
        } catch (Exception e) {
            log.warn("发送学生删除同步消息失败 studentId={}: {}",
                    event.studentId(), e.getMessage());
        }
    }
}
