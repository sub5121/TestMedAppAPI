package io.h2o.medapp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.h2o.medapp.dto.OrderDTO;
import io.h2o.medapp.dto.OrderResponse;
import io.h2o.medapp.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Collection;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "orders")

@NamedNativeQuery(
    name = "getOrderList",
    query = """
        select o.order_id as orderId,
        o.created_by as createdBy,
        u.user_full_name as userFullName,
        u.user_phone_no as userPhoneNo,
        o.customer_full_name as customerFullName,
        o.customer_phone_no as customerPhoneNo,
        o.is_adv_type as isAdvType,
        o.is_self_type as isSelfType,
        o.is_adv_paid as isAdvPaid,
        o.advance_amount as advanceAmount,
        o.order_amount as orderAmount,
        o.order_status as orderStatus,
        o.created_at as createdAt,
        o.updated_at as updatedAt
        from orders as o
        join users as u
        on o.created_by = u.id;
    """,
    resultSetMapping = "result"
)
@NamedNativeQuery(
    name = "getOrderListByUserId",
    query = """
        select o.order_id as orderId,
        o.created_by as createdBy,
        u.user_full_name as userFullName,
        u.user_phone_no as userPhoneNo,
        o.customer_full_name as customerFullName,
        o.customer_phone_no as customerPhoneNo,
        o.is_adv_type as isAdvType,
        o.is_self_type as isSelfType,
        o.is_adv_paid as isAdvPaid,
        o.advance_amount as advanceAmount,
        o.order_amount as orderAmount,
        o.order_status as orderStatus,
        o.created_at as createdAt,
        o.updated_at as updatedAt
        from orders as o
        join users as u
        on o.created_by = u.id
        where o.created_by = :userId;
    """,
    resultSetMapping = "result"
)
@SqlResultSetMapping(
        name = "result",
        classes = @ConstructorResult(
                targetClass = OrderDTO.class,
                columns = {
                        @ColumnResult(name = "orderId", type = Long.class),
                        @ColumnResult(name = "createdBy", type = Long.class),
                        @ColumnResult(name = "userFullName", type = String.class),
                        @ColumnResult(name = "userPhoneNo", type = String.class),
                        @ColumnResult(name = "customerFullName", type = String.class),
                        @ColumnResult(name = "customerPhoneNo", type = String.class),
                        @ColumnResult(name = "advanceAmount", type = String.class),
                        @ColumnResult(name = "orderAmount", type = String.class),
                        @ColumnResult(name = "isAdvType", type = Boolean.class),
                        @ColumnResult(name = "isSelfType", type = Boolean.class),
                        @ColumnResult(name = "isAdvPaid", type = Boolean.class),
                        @ColumnResult(name = "orderStatus", type = String.class),
                        @ColumnResult(name = "createdAt", type = LocalDateTime.class),
                        @ColumnResult(name = "updatedAt", type = LocalDateTime.class),
                }
        )
)
public class Order {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    //to be generated manually
    private String orderNo;

    private String customerFullName;
    private String customerPhoneNo;

//    @Enumerated(EnumType.STRING)
    private String orderStatus;

    private Long advanceAmount;

    private Boolean isAdvPaid;
    private Boolean isAdvType;
    private Boolean isSelfType;

    private Long orderAmount;

    @OneToMany(mappedBy="order",cascade=CascadeType.ALL,fetch = FetchType.LAZY)
    //@JsonIgnore
    private Collection<Message> messages;

    @OneToMany(mappedBy="order", orphanRemoval = true, cascade=CascadeType.ALL,fetch = FetchType.LAZY)
    //@JsonIgnore
    private Collection<Product> products;



    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

//    @JsonIgnore
    private Long createdBy;
//    @JsonIgnore
    private Long updatedBy;

    @Transient
    private String createdByName;
    @Transient
    private String updatedByName;

    @PrePersist
    protected void onCreate() {
//        userId = ;
//        SecurityContextHolder.getContext().getAuthentication().getDetails()
//        customerFullName = "User Name";
//        customerPhoneNo = "0000000000";
//        advanceAmount = 0L;
//        isAdvType = false;
//        isAdvPaid = false;
        isSelfType = SecurityContextHolder.getContext().getAuthentication().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        orderStatus = String.valueOf(OrderStatus.NEW);
        createdAt  = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

//    @PreUpdate
//    protected void onUpdate() {
//        updatedAt = LocalDateTime.now();
//    }

}
