package com.example.demo.mq;

import com.example.demo.entity.Student;
import com.example.demo.es.StudentDoc;

public record StudentSyncMessage(Action action, Long studentId, StudentDoc doc) {

    public enum Action {
        SAVE, DELETE
    }

    public static StudentSyncMessage save(Student student) {
        return new StudentSyncMessage(Action.SAVE, student.getStudentId(), StudentDoc.from(student));
    }

    public static StudentSyncMessage delete(Long studentId) {
        return new StudentSyncMessage(Action.DELETE, studentId, null);
    }
}
