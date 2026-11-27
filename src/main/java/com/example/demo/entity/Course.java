package com.example.demo.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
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

}
