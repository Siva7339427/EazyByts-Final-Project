package com.example.newsaggregator.service;

import com.example.newsaggregator.model.User;
import com.example.newsaggregator.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

  @Autowired private UserRepository userRepository;

  public Optional<User> findByUsername(String username){ return userRepository.findByUsername(username); }

  public User register(String username, String password){
    User u = new User();
    u.setUsername(username);
    String hash = BCrypt.hashpw(password, BCrypt.gensalt());
    u.setPasswordHash(hash);
    u.setRoles("ROLE_USER");
    return userRepository.save(u);
  }

  public boolean checkPassword(User user, String raw){
    return BCrypt.checkpw(raw, user.getPasswordHash());
  }

  public User savePrefs(User user, Set<String> prefs){
    user.setPreferences(prefs);
    return userRepository.save(user);
  }
}
