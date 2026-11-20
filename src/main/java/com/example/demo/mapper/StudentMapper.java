package com.example.demo.mapper;


import com.example.demo.entity.Student;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudentMapper {


        int update(Student book);

        int deleteById(int id);

        int save(Student book);

        Student findById(int id);

        List<Student> findAll();


}
