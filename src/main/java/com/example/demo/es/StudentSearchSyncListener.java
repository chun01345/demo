package com.example.demo.es;

import com.example.demo.entity.Student;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 学生数据变更 → 同步到 ES。
 * <p>
 * 用 @TransactionalEventListener(AFTER_COMMIT)：事务提交成功后才同步，
 * 避免“数据库回滚了、ES 却写进去了”。
 * 同步失败只记日志，不影响主流程（ES 是旁路，MySQL 才是主库）。
 */
@Slf4j
@Component
public class StudentSearchSyncListener {

    @Autowired
    private StudentSearchRepository repository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSaved(StudentSavedEvent event) {
        Student s = event.student();
        try {
            repository.save(new StudentDoc(
                    s.getStudentId(),
                    s.getStudentName(),
                    s.getStudentSno(),
                    s.getStudentMajor(),
                    s.getStudentAge()));
            log.info("学生已同步到 ES studentId={}", s.getStudentId());
        } catch (Exception e) {
            log.warn("同步学生到 ES 失败 studentId={}: {}", s.getStudentId(), e.getMessage());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDeleted(StudentDeletedEvent event) {
        try {
            repository.deleteById(event.studentId());
            log.info("学生已从 ES 删除 studentId={}", event.studentId());
        } catch (Exception e) {
            log.warn("从 ES 删除学生失败 studentId={}: {}", event.studentId(), e.getMessage());
        }
    }
}
