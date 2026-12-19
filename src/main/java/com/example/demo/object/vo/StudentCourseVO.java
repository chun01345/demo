package com.example.demo.object.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "学生选课与成绩")
public class StudentCourseVO {
    @Schema(description = "学生ID")
    private Long studentId;
    @Schema(description = "课程ID")
    private Long courseId;
    @Schema(description = "学生姓名")
    private String studentName;
    @Schema(description = "课程名称")
    private String courseName;
    @Schema(description = "成绩")
    private BigDecimal score;
}
