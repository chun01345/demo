package com.example.demo.es;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface StudentSearchRepository extends ElasticsearchRepository<StudentDoc, Long> {

    List<StudentDoc> findByStudentNameContaining(String name);

}
