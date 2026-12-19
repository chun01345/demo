package com.example.demo.object.dto.student;

import com.example.demo.annotation.Phone;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Schema(description = "后台新增学生入参（只创建学生数据，不创建登录账号）")
public class StudentSaveDTO {

    @Schema(description = "学号", example = "2024098")
    @NotBlank(message = "学号不能为空")
    @Size(max = 20, message = "学号长度不能超过 20")
    private String studentSno;

    @Schema(description = "姓名", example = "新同学")
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过 50")
    private String studentName;

    @Schema(description = "年龄", example = "18")
    @NotNull(message = "年龄不能为空")
    @Min(value = 1, message = "年龄必须大于 0")
    @Max(value = 150, message = "年龄不能超过 150")
    private Integer studentAge;

    @Schema(description = "专业", example = "软件工程")
    @Size(max = 50, message = "专业长度不能超过 50")
    private String studentMajor;

    @Schema(description = "入学日期", example = "2024-09-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate studentEnrollDate;

    @Schema(description = "手机号（选填）", example = "13800138000")
    @Phone
    private String studentTelephone;
}
