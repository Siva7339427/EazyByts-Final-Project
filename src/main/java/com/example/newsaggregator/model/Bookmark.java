package com.example.newsaggregator.model;

import jakarta.persistence.*;

@Entity
@Table(name="bookmarks")
public class Bookmark {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @ManyToOne private User user;
  private Long articleId;
  private String title;
  private String url;
  // getters/setters
  public Long getId(){return id;}
  public void setId(Long id){this.id=id;}
  public User getUser(){return user;}
  public void setUser(User user){this.user=user;}
  public Long getArticleId(){return articleId;}
  public void setArticleId(Long articleId){this.articleId=articleId;}
  public String getTitle(){return title;}
  public void setTitle(String title){this.title=title;}
  public String getUrl(){return url;}
  public void setUrl(String url){this.url=url;}
}
