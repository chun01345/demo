package com.example.demo.es;

import lombok.AllArgsConstructor;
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
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "student_index", createIndex = false)
public class StudentDoc {

    @Id
    private Long studentId;

    /** 姓名：中文分词，支持“张”“张三”等搜索 */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String studentName;

    /** 学号：精确匹配 */
    @Field(type = FieldType.Keyword)
    private String studentSno;

    /** 专业：中文分词 */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String studentMajor;

    @Field(type = FieldType.Integer)
    private Integer studentAge;
}
