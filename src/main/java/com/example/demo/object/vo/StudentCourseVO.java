package com.example.demo.object.vo;


import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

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


    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }
}
