package com.example.demo.entity;


import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "课程实体类")
public class Course {
    @Schema(description = "课程ID", example = "1")
    private Long courseId;
    @Schema(description = "课程名称", example = "数据结构")
    private String courseName;
    @Schema(description = "课程教师", example = "张三")
    private String courseTeacher;
    @Schema(description = "课程时间", example = "3")
    private int courseTime;
    @Schema(description = "课程描述", example = "这是一门关于数据结构的课程")
    private String courseDescription;

    @Override
    public String toString() {
        return "Course{" +
                "courseId=" + courseId +
                ", courseName='" + courseName + '\'' +
                ", courseTeacher='" + courseTeacher + '\'' +
                ", courseTime=" + courseTime +
                ", courseDescription='" + courseDescription + '\'' +
                '}';
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseTeacher() {
        return courseTeacher;
    }

    public void setCourseTeacher(String courseTeacher) {
        this.courseTeacher = courseTeacher;
    }

    public int getCourseTime() {
        return courseTime;
    }

    public void setCourseTime(int courseTime) {
        this.courseTime = courseTime;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }
}
