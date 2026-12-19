package com.example.demo.object.dto.student;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentQueryDTO {
    private String studentName;      // 姓名模糊
    private String studentMajor;     // 专业精确
    private Integer minAge;          // 年龄下限
    private Integer maxAge;          // 年龄上限
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    public int getOffset() {
        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        return (num - 1) * size;
    }
}
