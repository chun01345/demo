package com.example.demo.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String STUDENT_SYNC_QUEUE = "student.sync.queue";

    // 配置队列
    @Bean
    public Queue studentSyncQueue() {
        return QueueBuilder.durable(STUDENT_SYNC_QUEUE).build();
    }

    // 配置消息转换器
    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter("com.example.demo");
    }
}
