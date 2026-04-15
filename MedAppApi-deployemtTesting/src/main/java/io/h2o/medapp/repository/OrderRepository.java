package io.h2o.medapp.repository;

import io.h2o.medapp.dto.OrderDTO;

import io.h2o.medapp.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
//    @Query("SELECT o FROM Order o WHERE o.userId = :userId")
//    List<Order> findAllByUserId(@Param("userId") Long userId);
//
//    @NativeQuery("select * from orders")
//    List<Order> findAllForAdmin();

    @Query(name = "getOrderList", nativeQuery = true)
    List<OrderDTO> getOrderList();

    @Query(name = "getOrderListByUserId", nativeQuery = true)
    List<OrderDTO> getOrderListByUserId(Long userId);

    @NativeQuery("update orders set customer_full_name = :customerFullName, customer_phone_no= :customerPhoneNo, is_adv_type= :isAdvType, order_status = :status, advance_amount =:advAmount,order_amount =:orderAmount, is_adv_paid =:isAdvPaid, updated_by = :userId, updated_at = :updatedAt where order_id = :orderId")
    @Modifying
    Integer updateStatus(String status, String customerFullName, String customerPhoneNo, Boolean isAdvType, Long advAmount, Long orderAmount, Boolean isAdvPaid, Long userId, Long orderId, LocalDateTime updatedAt);


//    @NativeQuery("update orders set advance_amount = :advAmt, updated_by = :userId where order_id = :orderId")
//    @Modifying
//    Integer updateOrderAdvance(Long advAmt, Long userId, Long orderId);



//    @Query("SELECT o FROM Order o WHERE o.orderId = :orderId")
//    same as findById. default implementation provided by jpa
//    public Order findByOrderId(@Param("orderId") Long orderId);


}
