package io.h2o.medapp.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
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
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long msgId;

    @ManyToOne()
    @JsonIgnore
    @JoinColumn(name="orderId")
    private Order order;

    //private Long orderId;
    private Long senderId;

    @Enumerated(EnumType.STRING)
    private UserType senderType; // 'ROLE_USER' | 'ROLE_MANAGER'

    private String content; // text, message or imagePath
    @Enumerated(EnumType.STRING)
    private ContentType contentType; // TEXT or IMG

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
