package com.example.demo.es;

/**
 * 学生删除事件：事务提交后再从 ES 删除。
 */
public record StudentDeletedEvent(Long studentId) {
}
