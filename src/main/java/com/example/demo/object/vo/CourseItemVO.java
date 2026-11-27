package com.example.demo.object.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "学生选课明细")
public class CourseItemVO {

    @Schema(description = "课程ID", example = "1")
    private Long courseId;

    @Schema(description = "课程名称", example = "Java程序设计")
    private String courseName;

    @Schema(description = "授课教师", example = "张三")
    private String courseTeacher;

    @Schema(description = "成绩", example = "95.5")
    private BigDecimal score;
}
