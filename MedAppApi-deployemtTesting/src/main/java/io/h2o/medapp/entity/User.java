package io.h2o.medapp.entity;

import io.h2o.medapp.dto.OrderDTO;
import io.h2o.medapp.dto.UserDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")

@NamedNativeQuery(
        name = "getUserInfoById",
//        query = "SELECT u.userFullName, u.userPhoneNo FROM User u WHERE u.id = :userId",
        query = "select user_full_name as userFullName, user_phone_no as userPhoneNo from users where id= :userId",
        resultSetMapping = "result1"
)
@SqlResultSetMapping(
        name = "result1",
        classes = @ConstructorResult(
                targetClass = UserDTO.class,
                columns = {
                        @ColumnResult(name = "userFullName", type = String.class),
                        @ColumnResult(name = "userPhoneNo", type = String.class),
                }
        )
)

public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String userPhoneNo; //username is mobile no for identity/login
//    private String email;
    private String userFullName;
    private String password;
    private String role; // Example: ROLE_USER or ROLE_ADMIN

}