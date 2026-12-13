package com.example.demo.es;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface StudentSearchRepository extends ElasticsearchRepository<StudentDoc, Long> {
}
