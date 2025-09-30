package com.example.newsaggregator.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name="users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(unique=true) private String username;
  private String passwordHash;
  private String roles; // e.g. ROLE_USER,ROLE_ADMIN
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name="user_prefs")
  @Column(name="pref")
  private Set<String> preferences = new HashSet<>();

  // getters/setters
  public Long getId(){return id;}
  public void setId(Long id){this.id = id;}
  public String getUsername(){return username;}
  public void setUsername(String username){this.username = username;}
  public String getPasswordHash(){return passwordHash;}
  public void setPasswordHash(String passwordHash){this.passwordHash = passwordHash;}
  public String getRoles(){return roles;}
  public void setRoles(String roles){this.roles = roles;}
  public Set<String> getPreferences(){return preferences;}
  public void setPreferences(Set<String> preferences){this.preferences = preferences;}
}

