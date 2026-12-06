package com.example.demo.mapper;

import com.example.demo.object.vo.CourseOptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EnrollmentMapper {

    int insert(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    int delete(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    /** 全部课程 + 当前学生是否已选 */
    List<CourseOptionVO> listWithSelected(@Param("studentId") Long studentId);

    int countByStudent(@Param("studentId") Long studentId);
}
