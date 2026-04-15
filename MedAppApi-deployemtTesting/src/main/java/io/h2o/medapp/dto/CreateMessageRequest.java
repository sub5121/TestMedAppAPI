package io.h2o.medapp.dto;

import io.h2o.medapp.enums.ContentType;
import io.h2o.medapp.enums.UserType;
import lombok.Data;

@Data
public class CreateMessageRequest {

    //get via path variable
//    private Long orderId;


    //private Long userId;
    //userId will be updated from jwt
//    private UserType senderType;
    private String content;
    private ContentType contentType;
}
