package com.example.demo.es;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 学生数据变更 → 同步到 ES
 * 用 @TransactionalEventListener(AFTER_COMMIT)：事务提交成功后才同步，
 * 避免“数据库回滚了、ES 却写进去了”。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StudentSearchSyncListener {

    private final StudentSearchRepository repository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSaved(StudentSavedEvent event) {
        try {
            repository.save(StudentDoc.from(event.student()));
            log.info("学生已同步到 ES studentId={}", event.student().getStudentId());
        } catch (Exception e) {
            log.warn("同步学生到 ES 失败 studentId={}: {}", event.student().getStudentId(), e.getMessage());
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
