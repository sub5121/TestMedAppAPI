package io.h2o.medapp.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderDTO {
    private Long orderId;
    private Long createdBy;
    private String userFullName;
    private String userPhoneNo;
    private String customerFullName;
    private String customerPhoneNo;
    private Boolean isAdvType;
    private Boolean isSelfType;
    private Boolean isAdvPaid;
    private String advanceAmount;
    private String orderAmount;
    private String orderStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
