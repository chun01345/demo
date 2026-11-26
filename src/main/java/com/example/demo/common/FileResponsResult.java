package com.example.demo.common;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileResponsResult<T> implements Serializable {
    private Integer code;
    private String mes;
    private T data;


}
