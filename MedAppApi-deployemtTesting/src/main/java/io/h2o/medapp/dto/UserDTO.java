package io.h2o.medapp.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
//@Getter
//@Setter
public class UserDTO {
    private String userFullName;
    private String userPhoneNo;
}
