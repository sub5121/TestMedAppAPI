package io.h2o.medapp.security;

import io.h2o.medapp.dto.UserDTO;
import io.h2o.medapp.entity.User;
import jakarta.persistence.NamedQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.userPhoneNo = :username")
    public User getUserByUsername(@Param("username") String username);

//    @Query("SELECT u.userFullName FROM User u WHERE u.id = :userId")
//    public String getUserByUserId(@Param("userId") Long userId);


    @Query(name = "getUserInfoById",  nativeQuery = true)
    public UserDTO getUserInfoById(@Param("userId") Long userId);

    Boolean existsByUserPhoneNo(String phoneNo);
}