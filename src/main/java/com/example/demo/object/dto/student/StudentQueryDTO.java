package com.example.demo.object.dto.student;

public class StudentQueryDTO {
        private String studentName;      // 姓名模糊
        private String studentMajor;     // 专业精确
        private Integer minAge;   // 年龄下限
        private Integer maxAge;   // 年龄上限
        private Integer pageNum = 1;
        private Integer pageSize = 10;


    public int getOffset() {
        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        return (num - 1) * size;
    }
    @Override
    public String toString() {
        return "StudentQueryDTO{" +
                "studentName='" + studentName + '\'' +
                ", studentMajor='" + studentMajor + '\'' +
                ", minAge=" + minAge +
                ", maxAge=" + maxAge +
                ", pageNum=" + pageNum +
                ", pageSize=" + pageSize +
                '}';
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentMajor() {
        return studentMajor;
    }

    public void setStudentMajor(String studentMajor) {
        this.studentMajor = studentMajor;
    }

    public Integer getMinAge() {
        return minAge;
    }

    public void setMinAge(Integer minAge) {
        this.minAge = minAge;
    }

    public Integer getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(Integer maxAge) {
        this.maxAge = maxAge;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}

