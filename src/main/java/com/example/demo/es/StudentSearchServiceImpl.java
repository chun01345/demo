package com.example.demo.es;

import com.example.demo.entity.Student;
import com.example.demo.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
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
@Service
public class StudentSearchServiceImpl implements StudentSearchService {

    @Autowired
    private ElasticsearchOperations operations;

    @Autowired
    private StudentSearchRepository repository;

    @Autowired
    private StudentMapper studentMapper;

    @Override
    public SearchHits<StudentDoc> search(String keyword, int pageNum, int pageSize) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.multiMatch(m -> m
                        .fields("studentName", "studentSno", "studentMajor")
                        .query(keyword)))
                .withPageable(PageRequest.of(Math.max(pageNum - 1, 0), pageSize))
                .withHighlightQuery(new HighlightQuery(
                        new Highlight(List.of(new HighlightField("studentName"))),
                        StudentDoc.class))
                .build();

        return operations.search(query, StudentDoc.class);
    }

    @Override
    public int rebuildIndex() {
        // 索引不存在时先创建，否则 deleteAll 会报 index_not_found
        IndexOperations indexOps = operations.indexOps(StudentDoc.class);
        if (indexOps.exists()) {
            indexOps.delete();
        }
        indexOps.create();
        indexOps.putMapping(indexOps.createMapping());

        List<StudentDoc> docs = studentMapper.findAll().stream()
                .map(this::toDoc)
                .toList();
        repository.saveAll(docs);
        return docs.size();
    }

    private StudentDoc toDoc(Student s) {
        return new StudentDoc(
                s.getStudentId(),
                s.getStudentName(),
                s.getStudentSno(),
                s.getStudentMajor(),
                s.getStudentAge());
    }
}
