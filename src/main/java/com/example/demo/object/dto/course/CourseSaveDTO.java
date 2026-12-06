package com.example.demo.object.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "新增课程入参")
public class CourseSaveDTO {

    @Schema(description = "课程名称", example = "数据结构")
    @NotBlank(message = "课程名称不能为空")
    @Size(max = 20, message = "课程名称长度不能超过 20")
    private String courseName;

    @Schema(description = "授课教师", example = "王五")
    @NotBlank(message = "授课教师不能为空")
    @Size(max = 20, message = "教师姓名长度不能超过 20")
    private String courseTeacher;

    @Schema(description = "学时", example = "120")
    @NotNull(message = "学时不能为空")
    @Min(value = 1, message = "学时必须大于 0")
    @Max(value = 1000, message = "学时不能超过 1000")
    private Integer courseTime;

    @Schema(description = "课程描述", example = "这是一门关于数据结构的课程")
    @Size(max = 100, message = "课程描述长度不能超过 100")
    private String courseDescription;

    @Override
    public String toString() {
        return "CourseSaveDTO{" +
                "courseName='" + courseName + '\'' +
                ", courseTeacher='" + courseTeacher + '\'' +
                ", courseTime=" + courseTime +
                ", courseDescription='" + courseDescription + '\'' +
                '}';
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

    public Integer getCourseTime() {
        return courseTime;
    }

    public void setCourseTime(Integer courseTime) {
        this.courseTime = courseTime;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }
}
