package com.example.newsaggregator.model;

import jakarta.persistence.*;

@Entity
@Table(name="sources")
public class Source {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  private String feedUrl; // RSS URL or API endpoint
  private String category;
  // getters/setters
  public Long getId(){return id;}
  public void setId(Long id){this.id=id;}
  public String getName(){return name;}
  public void setName(String name){this.name=name;}
  public String getFeedUrl(){return feedUrl;}
  public void setFeedUrl(String feedUrl){this.feedUrl = feedUrl;}
  public String getCategory(){return category;}
  public void setCategory(String category){this.category = category;}
}
