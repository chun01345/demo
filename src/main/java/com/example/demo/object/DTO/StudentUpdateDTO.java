package com.example.demo.object.DTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "修改学生入参")
public class StudentUpdateDTO extends StudentSaveDTO {

    @Schema(description = "学生ID", example = "1")
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
}
