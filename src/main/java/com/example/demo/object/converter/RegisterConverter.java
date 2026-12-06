package com.example.demo.object.converter;

import com.example.demo.entity.Student;
import com.example.demo.object.dto.login.RegisterDTO;

public final class RegisterConverter {

    private RegisterConverter() {
    }
    public static Student toEntity(RegisterDTO dto) {
        Student s = new Student();
        s.setStudentSno(dto.getStudentSno());
        s.setStudentName(dto.getStudentName());
        s.setStudentAge(dto.getStudentAge());
        s.setStudentMajor(dto.getStudentMajor());
        s.setStudentEnrollDate(dto.getStudentEnrollDate());
        s.setStudentTelephone(dto.getStudentTelephone());
        return s;
    }

}
