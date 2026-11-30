package com.example.demo.es;

import com.example.demo.entity.Student;

/**
 * 学生新增/修改事件：事务提交后再同步到 ES。
 */
public record StudentSavedEvent(Student student) {
}
