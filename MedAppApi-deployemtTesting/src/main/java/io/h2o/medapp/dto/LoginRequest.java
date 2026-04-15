package io.h2o.medapp.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String phoneNo;
    private String password;
}
