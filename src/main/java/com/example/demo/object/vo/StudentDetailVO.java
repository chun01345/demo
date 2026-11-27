package com.example.demo.object.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "学生详情（含选课列表）")
public class StudentDetailVO {

    @Schema(description = "学生ID", example = "1")
    private Long studentId;

    @Schema(description = "学号", example = "2024001")
    private String studentSno;

    @Schema(description = "姓名", example = "张三")
    private String studentName;

    @Schema(description = "年龄", example = "19")
    private Integer studentAge;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String studentMajor;

    @Schema(description = "手机号", example = "12345678901")
    private String studentTelephone;

    @Schema(description = "所选课程列表")
    private List<CourseItemVO> courses;
}
