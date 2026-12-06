package com.example.demo.object.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "可选课程（含是否已选）")
public class CourseOptionVO {

    @Schema(description = "课程ID", example = "1")
    private Long courseId;

    @Schema(description = "课程名称", example = "Java程序设计")
    private String courseName;

    @Schema(description = "授课教师", example = "张三")
    private String courseTeacher;

    @Schema(description = "学时", example = "160")
    private Integer courseTime;

    @Schema(description = "当前学生是否已选", example = "false")
    private Boolean selected;
}
