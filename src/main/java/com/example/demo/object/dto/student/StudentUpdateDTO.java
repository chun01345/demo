package com.example.demo.object.dto.student;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 修改学生入参：比新增多了 studentId，其余字段和校验复用 {@link StudentSaveDTO}。
 */
@Getter
@Setter
@Schema(description = "修改学生入参")
public class StudentUpdateDTO extends StudentSaveDTO {

    @Schema(description = "学生ID", example = "1")
    @NotNull(message = "学生ID不能为空")
    private Long studentId;
}
