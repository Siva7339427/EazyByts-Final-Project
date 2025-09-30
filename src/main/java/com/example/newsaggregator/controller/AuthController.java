package com.example.newsaggregator.controller;

import com.example.newsaggregator.dto.AuthRequest;
import com.example.newsaggregator.dto.AuthResponse;
import com.example.newsaggregator.model.User;
import com.example.newsaggregator.repository.UserRepository;
import com.example.newsaggregator.security.JwtUtil;
import com.example.newsaggregator.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired private UserService userService;
  @Autowired private JwtUtil jwtUtil;
  @Autowired private UserRepository userRepository;

  @PostMapping("/register")
  public AuthResponse register(@RequestBody AuthRequest req){
    Optional<User> exist = userRepository.findByUsername(req.username);
    if(exist.isPresent()) throw new RuntimeException("User exists");
    User u = userService.register(req.username, req.password);
    String token = jwtUtil.generateToken(u.getUsername());
    return new AuthResponse(token);
  }

  @PostMapping("/login")
  public AuthResponse login(@RequestBody AuthRequest req){
    Optional<User> uo = userRepository.findByUsername(req.username);
    if(uo.isEmpty()) throw new RuntimeException("Invalid creds");
    User u = uo.get();
    if(!userService.checkPassword(u, req.password)) throw new RuntimeException("Invalid creds");
    return new AuthResponse(jwtUtil.generateToken(u.getUsername()));
  }
}
