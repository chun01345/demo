package com.example.demo.es;

import com.example.demo.entity.Student;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

/**
 * 学生搜索文档，对应 ES 索引 student_index。
 * createIndex = false：不自动建索引，避免应用启动时因 ES 未启动而失败，
 * 需要时通过 POST /search/rebuild 初始化。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "student_index", createIndex = false)
public class StudentDoc {

    @Id
    private Long studentId;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String studentName;

    @Field(type = FieldType.Keyword)
    private String studentSno;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String studentMajor;

    @Field(type = FieldType.Integer)
    private Integer studentAge;

    /** 学生实体 → ES 文档，重建索引和事务提交后的增量同步共用这一份映射 */
    public static StudentDoc from(Student s) {
        return StudentDoc.builder()
                .studentId(s.getStudentId())
                .studentName(s.getStudentName())
                .studentSno(s.getStudentSno())
                .studentMajor(s.getStudentMajor())
                .studentAge(s.getStudentAge())
                .build();
    }
}
