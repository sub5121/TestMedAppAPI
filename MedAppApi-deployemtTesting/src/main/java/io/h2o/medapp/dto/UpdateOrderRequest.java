package io.h2o.medapp.dto;

import io.h2o.medapp.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UpdateOrderRequest {
    private Long orderId;
//    private OrderStatus orderStatus;
    private String orderStatus;
    private String customerFullName;
    private String customerPhoneNo;
    private Long advanceAmount;
    private Long orderAmount;
    private Boolean isAdvType;
    private Boolean isAdvPaid;

    private List<Product> products;


}
