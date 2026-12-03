package com.example.HelloWorld.controller;

import com.example.HelloWorld.models.User;
import com.example.HelloWorld.repository.UserRepository;
import com.example.HelloWorld.service.UserService;
import com.example.HelloWorld.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody Map<String, String> body){
        String email = body.get("email");
        String password = body.get("password");
        password = passwordEncoder.encode(password);

        if(userRepository.findByEmail(email).isPresent()){
            return new ResponseEntity<>("Email already exist", HttpStatus.CONFLICT);
        }
        userService.createUser(User.builder().email(email).password(password).build());
        return new ResponseEntity<>("Successfully Registered", HttpStatus.CREATED);
    }

    @PostMapping("/login")
     public ResponseEntity<?> loginUser(@RequestBody Map<String, String> body){
            String email = body.get("email");
            String password = body.get("password");

            if(userRepository.findByEmail(email).isEmpty()){
                return new ResponseEntity<>("User not registered", HttpStatus.UNAUTHORIZED);
            }
            User user = userRepository.findByEmail(email).get();
            if(!passwordEncoder.matches(password, user.getPassword())){
                return new ResponseEntity<>("Invalid User", HttpStatus.UNAUTHORIZED);
            }
            String token = jwtUtils.generateToken(email);
            return ResponseEntity.ok(Map.of("token", token));
    }

}
