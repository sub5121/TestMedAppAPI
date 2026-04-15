package io.h2o.medapp.dto;

import io.h2o.medapp.entity.Product;
import io.h2o.medapp.enums.ContentType;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private String customerFullName;
    private String customerPhoneNo;
    private Long advanceAmount;
    private Long orderAmount;
    private Boolean isAdvPaid;
    private Boolean isAdvType;
    private List<Product> products;
}
