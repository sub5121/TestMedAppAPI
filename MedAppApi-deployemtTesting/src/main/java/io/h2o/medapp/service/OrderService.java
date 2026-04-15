package io.h2o.medapp.service;


import io.h2o.medapp.dto.*;
import io.h2o.medapp.entity.Message;
import io.h2o.medapp.entity.Order;
import io.h2o.medapp.entity.Product;
import io.h2o.medapp.entity.User;
import io.h2o.medapp.enums.ContentType;
import io.h2o.medapp.enums.UserType;
import io.h2o.medapp.repository.MessageRepository;
import io.h2o.medapp.repository.OrderRepository;
import io.h2o.medapp.repository.ProductRepository;
import io.h2o.medapp.security.MyUserDetails;
import io.h2o.medapp.security.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final MessageRepository messageRepository;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public List<OrderDTO> getAllOrders(Authentication authentication) {
//        System.err.println("get all orders");
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            if(userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))){
                return orderRepository.getOrderList();
            }else if(userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER"))){
                return orderRepository.getOrderListByUserId(userDetails.getUserId());
            }
        }
        return null;
    }

    public Order getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId).get();
        log.debug("getOrderById:",order.getOrderId());
//        if(order!=null){
            if(!order.getIsSelfType()){
                UserDTO userByUserId = userRepository.getUserInfoById(order.getCreatedBy());
                order.setCustomerFullName(userByUserId.getUserFullName());
                order.setCustomerPhoneNo(userByUserId.getUserPhoneNo());
            }

            order.getMessages().stream().map(msg -> {
                // Create a new Product or modify the existing one and return it
                // Generally better to create a new instance to maintain immutability
//                System.err.println(msg.getContent());
                if(msg.getContentType().equals(ContentType.IMG)){
                    try {
                        msg.setContent(fileStorageService.getImageAsBase64(msg.getContent()));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                return msg;
            })
            .collect(Collectors.toList());
//        }
        if(order.getUpdatedBy()!=null) order.setUpdatedByName(userRepository.findById(order.getUpdatedBy()).get().getUserFullName());
        if(order.getCreatedBy()!=null) order.setCreatedByName(userRepository.findById(order.getCreatedBy()).get().getUserFullName());
        return order;
    }
//    @Transactional
    public ApiResponse<Long> createOrder(CreateOrderRequest request, Authentication authentication) {

        Order order = new Order();
        List<Product> products =  request.getProducts();


        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails)
            order.setCreatedBy(userDetails.getUserId());

        order.setCustomerFullName(request.getCustomerFullName());
        order.setCustomerPhoneNo(request.getCustomerPhoneNo());
        order.setAdvanceAmount(request.getAdvanceAmount());
        order.setOrderAmount(request.getOrderAmount());
        order.setIsAdvPaid(request.getIsAdvPaid());
        order.setIsAdvType(request.getIsAdvType());
        products.forEach(product -> product.setOrder(order));
        order.setProducts(products);
        Order saved = orderRepository.save(order);
        log.debug("getProducts :",products);
        //productRepository.saveAll(request.getProducts());

        return new ApiResponse<Long>(true, "order saved", saved.getOrderId(), 200);

        //return new ApiResponse<Long>(false,"invalid resource",0L,301);
    }

    @Transactional
    public ApiResponse<Long> createOrderWithMessage(CreateOrderWithMessageRequest request, Authentication authentication) {

        try {
            Order order = new Order();
            Message message = new Message();
//            System.err.println("create order with message");
            if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
                order.setCreatedBy(userDetails.getUserId());
                GrantedAuthority grantedAuthority = userDetails.getAuthorities().stream().findAny().get();
                message.setSenderType(UserType.valueOf(grantedAuthority.getAuthority()));
//                System.err.println("sender type in create order: "+message.getSenderType());
//                System.err.println("user id : "+userDetails.getUserId());
            }

            if(request.getContentType()!=null && request.getContent()!=null){
                // Save image to file system
                if(request.getContentType().equals(ContentType.IMG)) {
                    String imagePath = fileStorageService.saveImage(request.getContent());
                    message.setContent(imagePath);
                    message.setContentType(request.getContentType());
                }
                // or message as text
                if(request.getContentType().equals(ContentType.TEXT)){
                    message.setContent(request.getContent());
                    message.setContentType(request.getContentType());
                }
            }
//            else return "data: content and type missing";
            else return new ApiResponse<Long>(false,"input error",0L,301);

            Order savedOrder = orderRepository.save(order);
            message.setSenderId(order.getCreatedBy());
            message.setOrder(order);

            Message savedmessage = messageRepository.save(message);

//            System.err.println("savedmessage:: "+savedmessage);
//            return savedOrder.getOrderId();
//            return toResponse(saved);
            return new ApiResponse<Long>(true,"success",savedOrder.getOrderId(),200);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }

    @Transactional
    public ApiResponse<String> updateStatus(UpdateOrderRequest request, Authentication authentication){
        ApiResponse<String> response;
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Integer i = orderRepository.updateStatus(request.getOrderStatus(),request.getCustomerFullName(),request.getCustomerPhoneNo(),request.getIsAdvType(), request.getAdvanceAmount(), request.getOrderAmount(), request.getIsAdvPaid(), userDetails.getUserId(), request.getOrderId(), LocalDateTime.now());
            Order order = orderRepository.findById(request.getOrderId()).orElse(null);
            List<Product> products =  request.getProducts();
            products.stream().forEach(product -> product.setOrder(order));
            assert order != null;
            //productRepository.deleteAll(order.getProducts());
            List<Product> products1 = productRepository.saveAll(products);
            log.debug("getProducts :",products1);
            if(i==1)  response = new ApiResponse<>(true,"success","order updated successfully", 200);
            else response = new ApiResponse<>(false,"failure","something went wrong", 300);
        }
        else response = new ApiResponse<>(false,"failure","something went wrong", 300);
        return response;
    }



//    @Transactional
//    public ApiResponse<String> updateAdvance(UpdateAdvanceAmountRequest request, Authentication authentication){
//        ApiResponse<String> response;
//        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
//            Integer i = orderRepository.updateOrderAdvance(request.getAdvanceAmount(), userDetails.getUserId(), request.getOrderId());
//            if(i==1)  response = new ApiResponse<>(true,"success","order updated successfully", 200);
//            else response = new ApiResponse<>(false,"failure","something went wrong", 300);
//        }
//        else response = new ApiResponse<>(false,"failure","something went wrong", 300);
//        return response;
//    }


//    private OrderResponse toResponse(Order order) {
//        OrderResponse response = new OrderResponse();
//        response.setId(order.getId());
//        response.setDescription(order.getDescription());
//        response.setCreatedAt(order.getCreatedAt().toString());
//        response.setUpdatedAt(order.getUpdatedAt().toString());
//
//        // Option 1: Return base64 encoded image
//        try {
//            response.setImage(fileStorageService.getImageAsBase64(order.getImagePath()));
//        } catch (IOException e) {
//            response.setImage(null);
//        }
//
//        // Option 2: Return URL (more efficient, frontend loads image separately)
//        //response.setImage(fileStorageService.getImageUrl(order.getImagePath()));
//
//        return response;
//    }
}