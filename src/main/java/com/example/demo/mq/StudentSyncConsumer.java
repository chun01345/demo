package com.example.demo.mq;

import com.example.demo.config.RabbitMqConfig;
import com.example.demo.es.StudentSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StudentSyncConsumer {

    private final StudentSearchRepository repository;

    // 消费学生数据变更消息
    //@RabbitListener创建监听当有消息传来的时候调用
    @RabbitListener(queues = RabbitMqConfig.STUDENT_SYNC_QUEUE)
    public void consume(StudentSyncMessage message) {
        if (message.action() == StudentSyncMessage.Action.DELETE) {
            repository.deleteById(message.studentId());
            log.info("学生已从 ES 删除 studentId={}", message.studentId());
            return;
        }
        // 保存学生数据到 ES
        repository.save(message.doc());
        log.info("学生已同步到 ES studentId={}", message.studentId());
    }
}
