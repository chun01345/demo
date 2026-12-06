package com.example.demo.object.dto.student;
import com.example.demo.annotation.Phone;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Schema(description = "修改学生入参")
public class StudentUpdateDTO {

    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    @NotBlank(message = "学号不能为空") @Size(max = 20)
    private String studentSno;

    @NotBlank(message = "姓名不能为空") @Size(max = 50)
    private String studentName;

    @NotNull @Min(1) @Max(150)
    private Integer studentAge;

    @Size(max = 50) private String studentMajor;
    @JsonFormat(pattern = "yyyy-MM-dd") private LocalDate studentEnrollDate;
    @Phone
    private String studentTelephone;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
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

    @Override
    public String toString() {
        return "StudentUpdateDTO{" +
                "studentId=" + studentId +
                ", studentSno='" + studentSno + '\'' +
                ", studentName='" + studentName + '\'' +
                ", studentAge=" + studentAge +
                ", studentMajor='" + studentMajor + '\'' +
                ", studentEnrollDate=" + studentEnrollDate +
                ", studentTelephone='" + studentTelephone + '\'' +
                '}';
    }
}
