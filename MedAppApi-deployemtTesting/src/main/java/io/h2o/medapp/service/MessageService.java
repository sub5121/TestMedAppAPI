package io.h2o.medapp.service;

import io.h2o.medapp.dto.ApiResponse;
import io.h2o.medapp.dto.CreateMessageRequest;
import io.h2o.medapp.entity.Message;
import io.h2o.medapp.entity.Order;
import io.h2o.medapp.enums.ContentType;
import io.h2o.medapp.enums.UserType;
import io.h2o.medapp.repository.MessageRepository;
import io.h2o.medapp.repository.OrderRepository;
import io.h2o.medapp.security.MyUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.weaver.ast.Or;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final OrderRepository orderRepository;
    private final FileStorageService fileStorageService;
    @Transactional
    public ApiResponse<Long> createMessage(CreateMessageRequest request, Authentication authentication,Long orderId) {

        try {

            Optional<Order> order = orderRepository.findById(orderId);

            if(order.isPresent()){

                Message message = new Message();
//                System.err.println("create message");
                if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
                    message.setSenderId(userDetails.getUserId());
                    GrantedAuthority grantedAuthority = userDetails.getAuthorities().stream().findAny().get();
                    message.setSenderType(UserType.valueOf(grantedAuthority.getAuthority()));
//                    System.err.println("sender type in create messages: "+message.getSenderType());
//                    System.err.println("user id : "+userDetails.getUserId());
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
                else return new ApiResponse<Long>(false,"input error",0L,301);
                //message.setSenderType(request.getSenderType());
                message.setOrder(order.get());
                log.debug("order id : "+orderId);
                Message savedmessage = messageRepository.save(message);
                log.debug("new message created");
                return new ApiResponse<Long>(true,"success",order.get().getOrderId(), 200);
//            return toResponse(saved);
            }
            else return new ApiResponse<Long>(false,"invalid resource",0L,301);

        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }
}
