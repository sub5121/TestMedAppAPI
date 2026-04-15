package io.h2o.medapp.controller;

import io.h2o.medapp.dto.LoginRequest;
import io.h2o.medapp.dto.LoginResponse;
import io.h2o.medapp.dto.SignupRequest;
import io.h2o.medapp.entity.User;
import io.h2o.medapp.security.UserRepository;
import io.h2o.medapp.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
//@Slf4j
//@CrossOrigin(
//        origins = "http://localhost:8100",
//        allowedHeaders = "*",
//        methods = {RequestMethod.GET, RequestMethod.POST}
//)
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
//        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getPhoneNo(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtil.generateToken(authentication);
            //log.debug("loginRequest: "+loginRequest);
            return ResponseEntity.ok(new LoginResponse(jwt, "Bearer"));
//        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
//            return ResponseEntity.status(401)
//                    .body(new ErrorResponse("User not found"));
//        } catch (org.springframework.security.authentication.BadCredentialsException e) {
//            return ResponseEntity.status(401)
//                    .body(new ErrorResponse("Invalid username or password"));
//        } catch (Exception e) {
//            return ResponseEntity.status(401)
//                    .body(new ErrorResponse("Authentication failed: " + e.getMessage()));
//        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        if (userRepository.existsByUserPhoneNo(signupRequest.getPhoneNo())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = new User();
        user.setUserPhoneNo(signupRequest.getPhoneNo());
//        user.setEmail(signupRequest.getEmail());
        user.setUserFullName(signupRequest.getFullName());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setRole("ROLE_USER"); // Default role

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }
}
