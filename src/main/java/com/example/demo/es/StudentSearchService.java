package com.example.demo.es;

import org.springframework.data.elasticsearch.core.SearchHits;

/**
 * 学生搜索服务。
 */
public interface StudentSearchService {

    /** 按关键字搜索（姓名 / 学号 / 专业），返回高亮结果 */
    SearchHits<StudentDoc> search(String keyword, int pageNum, int pageSize);

    /** 全量重建索引：清空后从 MySQL 导入，返回导入条数 */
    int rebuildIndex();
}
