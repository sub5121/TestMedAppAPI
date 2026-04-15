package io.h2o.medapp.dto;

import io.h2o.medapp.enums.ContentType;
import lombok.Data;

@Data
public class CreateOrderWithMessageRequest {
    //private Long userId;
    //userId will be updated from jwt
    private String content;
    private ContentType contentType;

}
