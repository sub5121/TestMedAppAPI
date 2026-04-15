package io.h2o.medapp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.h2o.medapp.enums.ContentType;
import io.h2o.medapp.enums.UserType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString(exclude = "order")
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @ManyToOne()
    @JsonIgnore
    @JoinColumn(name="orderId")
    private Order order;

    private String productName;
    private String quantity;
//    private String productType;
//    private String packSizeLabel;
//    private Long price;




    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
