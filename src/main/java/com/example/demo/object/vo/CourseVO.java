package com.example.demo.object.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "课程返回结果")
public class CourseVO {

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "授课教师")
    private String courseTeacher;

    @Schema(description = "学时")
    private Integer courseTime;

    @Schema(description = "课程描述")
    private String courseDescription;
}
