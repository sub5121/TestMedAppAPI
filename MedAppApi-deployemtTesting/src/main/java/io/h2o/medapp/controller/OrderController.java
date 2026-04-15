package io.h2o.medapp.controller;

import io.h2o.medapp.dto.*;
import io.h2o.medapp.entity.Order;
import io.h2o.medapp.repository.OrderRepository;
import io.h2o.medapp.service.MessageService;
import io.h2o.medapp.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private MessageService messageService;

//    @GetMapping
//    public ApiResponse<List<Order>> getOrders(){
//        ApiResponse<List<Order>> response = new ApiResponse<>();
//        List<Order> orderList = orderRepository.findAll();
//        response.setSuccess(true);
//        response.setCode(200);
//        response.setMessage("Here is your order list");
//        response.setData(orderList);
//        return response;
//    }

    @GetMapping
    public ResponseEntity<OrderResponse> getAllOrders(Authentication authentication) {
        log.debug("getAllOrders:");
        List<OrderDTO> list = orderService.getAllOrders(authentication);
        return ResponseEntity.ok(new OrderResponse(list, (long) list.size()));
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId) {
        log.debug("getOrderById:");
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createOrder(@RequestBody CreateOrderRequest request, Authentication authentication) {
        log.debug("CreateOrderRequest: "+request);
        return ResponseEntity.ok(orderService.createOrder(request,authentication));
    }

    @PostMapping("/messages")
    public ResponseEntity<ApiResponse<Long>> createOrderWithMessage(@RequestBody CreateOrderWithMessageRequest request, Authentication authentication) {
        log.debug("CreateOrderWithMessageRequest:");
        return ResponseEntity.ok(orderService.createOrderWithMessage(request,authentication));
    }
    @PostMapping("/{orderId}/messages")
    public ResponseEntity<ApiResponse<Long>> createMessage(@RequestBody CreateMessageRequest request, @PathVariable Long orderId, Authentication authentication) {
        log.debug("createMessageRequest:");
//        System.err.println("post message controller called");
//        System.err.println("request: "+request);
        return ResponseEntity.ok(messageService.createMessage(request,authentication,orderId));
    }



    @PostMapping("/update")
    public ApiResponse<String> updateOrderStatus(@RequestBody UpdateOrderRequest request, Authentication authentication){
//        System.err.println(request);
        log.debug("updateOrderStatus:  "+request);
        return orderService.updateStatus(request, authentication);
    }

}
