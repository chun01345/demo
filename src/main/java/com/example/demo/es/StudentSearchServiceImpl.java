package com.example.demo.es;

import com.example.demo.common.Code;
import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.SystemException;
import com.example.demo.mapper.StudentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学生搜索：ES 负责搜，MySQL 负责存。
 */
@Slf4j
@Service
public class StudentSearchServiceImpl implements StudentSearchService {

    @Autowired
    private ElasticsearchOperations operations;

    @Autowired
    private StudentSearchRepository repository;

    @Autowired
    private StudentMapper studentMapper;

    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_RESULT_WINDOW = 10_000;


    @Override
    public SearchHits<StudentDoc> search(String keyword, int pageNum, int pageSize) {
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw BusinessException.param("每页最多 " + MAX_PAGE_SIZE + " 条");
        }
        long offset = (long) (pageNum - 1) * pageSize;
        if (offset + pageSize > MAX_RESULT_WINDOW) {
            throw BusinessException.param("最多只能翻到前 " + MAX_RESULT_WINDOW + " 条结果，请加关键词缩小范围");
        }
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.multiMatch(m -> m
                        .fields("studentName", "studentSno", "studentMajor")
                        .query(keyword)))//.query(keyword)
                .withPageable(PageRequest.of(Math.max(pageNum - 1, 0), pageSize))
                .withHighlightQuery(new HighlightQuery(
                        new Highlight(List.of(new HighlightField("studentName"))),
                        StudentDoc.class))
                .build();
        try {
            return operations.search(query, StudentDoc.class);
        } catch (DataAccessException e) {
            // 走到这里的一定是 ES 侧的问题：宕机、超时、索引不存在……
            log.warn("ES 查询失败 keyword={} pageNum={} pageSize={}", keyword, pageNum, pageSize, e);
            throw new SystemException(Code.SYSTEM_ERR, "搜索服务暂不可用");
        }
    }

    @Override
    public int rebuildIndex() {
        // 先把数据从 MySQL 读出来：这一步失败属于数据库问题，不该混进下面的 ES 兜底
        List<StudentDoc> docs = studentMapper.findAll().stream()
                .map(this::toDoc)
                .toList();

        try {
            // 索引不存在时先创建，否则 deleteAll 会报 index_not_found
            IndexOperations indexOps = operations.indexOps(StudentDoc.class);
            if (indexOps.exists()) {
                indexOps.delete();
            }
            indexOps.create();
            indexOps.putMapping(indexOps.createMapping());

            repository.saveAll(docs);
            return docs.size();
        } catch (DataAccessException e) {
            // 走到这里索引可能已经被删掉了，日志里要说清楚
            log.error("重建索引失败，索引可能处于已删除或半成品状态，请修复后重新执行 rebuild", e);
            throw new SystemException(Code.SYSTEM_ERR,
                    "索引重建失败，请确认 ES 与 analysis-ik 插件正常");
        }
    }

    private StudentDoc toDoc(Student s) {
        return StudentDoc.builder()
                .studentId(s.getStudentId())
                .studentName(s.getStudentName())
                .studentSno(s.getStudentSno())
                .studentMajor(s.getStudentMajor())
                .studentAge(s.getStudentAge())
                .build();
    }
}
