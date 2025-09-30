package com.example.newsaggregator.controller;

import com.example.newsaggregator.repository.ArticleRepository;
import com.example.newsaggregator.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

  @Autowired private ArticleRepository articleRepo;
  @Autowired private UserRepository userRepo;

  @GetMapping("/analytics")
  public Map<String,Object> analytics(){
    Map<String,Object> m = new HashMap<>();
    m.put("totalArticles", articleRepo.count());
    m.put("totalUsers", userRepo.count());
    // Could add more—top categories etc.
    return m;
  }
}

