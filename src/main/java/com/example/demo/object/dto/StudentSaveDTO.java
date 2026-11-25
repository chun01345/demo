package com.example.demo.object.dto;

import com.example.demo.annotation.Phone;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "新增学生入参")
public class StudentSaveDTO {

    @Schema(description = "学号", example = "2024001")
    @NotBlank(message = "学号不能为空")
    @Size(max = 20, message = "学号长度不能超过 20")
    private String studentSno;

    @Schema(description = "姓名", example = "张三")
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过 50")
    private String studentName;

    @Schema(description = "密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6~20 位之间")
    private String password;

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

    @Schema(description = "手机号", example = "13800138000")
    @Phone
    private String studentTelephone;

    @Override
    public String toString() {
        return "StudentSaveDTO{" +
                "studentSno='" + studentSno + '\'' +
                ", studentName='" + studentName + '\'' +
                ", studentAge=" + studentAge +
                ", studentMajor='" + studentMajor + '\'' +
                ", studentEnrollDate=" + studentEnrollDate +
                ", studentTelephone='" + studentTelephone + '\'' +
                '}';
    }

    public String getStudentSno() {
        return studentSno;
    }

    public void setStudentSno(String studentSno) {
        this.studentSno = studentSno;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Integer getStudentAge() {
        return studentAge;
    }

    public void setStudentAge(Integer studentAge) {
        this.studentAge = studentAge;
    }

    public String getStudentMajor() {
        return studentMajor;
    }

    public void setStudentMajor(String studentMajor) {
        this.studentMajor = studentMajor;
    }

    public LocalDate getStudentEnrollDate() {
        return studentEnrollDate;
    }

    public void setStudentEnrollDate(LocalDate studentEnrollDate) {
        this.studentEnrollDate = studentEnrollDate;
    }

    public String getStudentTelephone() {
        return studentTelephone;
    }

    public void setStudentTelephone(String studentTelephone) {
        this.studentTelephone = studentTelephone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
