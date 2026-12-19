package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "学生实体类")
public class Student {
    @Schema(description = "学生ID", example = "1")
    private Long studentId;
    @Schema(description = "学号", example = "2024001")
    private String studentSno;
    @Schema(description = "姓名", example = "张三")
    private String studentName;

    @Schema(description = "年龄", example = "18")
    private Integer studentAge;
    @Schema(description = "专业", example = "计算机科学")
    private String studentMajor;
    
    @Schema(description = "入学日期", example = "2024-09-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate studentEnrollDate;

    @Schema(description = "手机号", example = "13800138000")
    private String studentTelephone;

    @Schema(description = "创建时间", example = "2026-11-23 10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-11-23 10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}
