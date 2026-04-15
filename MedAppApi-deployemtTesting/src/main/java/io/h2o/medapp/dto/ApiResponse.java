package io.h2o.medapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T>{
    boolean success;
    String message;
    T data;
    Integer code;
}

