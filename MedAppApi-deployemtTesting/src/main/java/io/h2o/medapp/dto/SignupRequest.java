package io.h2o.medapp.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String phoneNo;
//    private String email;
    private String fullName;
    private String password;
}
