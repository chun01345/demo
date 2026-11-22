package com.example.demo.entity;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "课程实体类")
public class Course {
    @Schema(description = "课程ID", example = "1")
    private Long id;
    @Schema(description = "课程名称", example = "数据结构")
    private String name;
    @Schema(description = "课程教师", example = "张三")
    private String teacher;
    @Schema(description = "课程时间", example = "3")
    private int time;
    @Schema(description = "课程描述", example = "这是一门关于数据结构的课程")
    private String description;
    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", teacher='" + teacher + '\'' +
                ", time=" + time +
                ", description='" + description + '\'' +
                '}';
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
