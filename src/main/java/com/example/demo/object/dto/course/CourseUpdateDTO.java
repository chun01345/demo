package com.example.demo.object.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "修改课程入参")
public class CourseUpdateDTO extends CourseSaveDTO {

    @Schema(description = "课程ID", example = "1")
    @NotNull(message = "课程ID不能为空")
    private Long courseId;
}
