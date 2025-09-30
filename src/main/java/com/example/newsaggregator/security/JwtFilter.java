package com.example.newsaggregator.security;

import com.example.newsaggregator.model.User;
import com.example.newsaggregator.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

@Component
public class JwtFilter extends OncePerRequestFilter {

  @Autowired
  JwtUtil jwtUtil;

  @Autowired
  UserRepository userRepository;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {

    String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (auth != null && auth.startsWith("Bearer ")) {
      String token = auth.substring(7);
      String username = jwtUtil.extractUsername(token);
      if (username != null) {
        // Attach user to request attribute for controllers/services
        Optional<User> u = userRepository.findByUsername(username);
        u.ifPresent(user -> request.setAttribute("user", user));
      }
    }

    chain.doFilter(request, response);
  }
}
