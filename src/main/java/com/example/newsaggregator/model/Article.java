package com.example.newsaggregator.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="articles", indexes = {@Index(name="idx_published", columnList = "publishedAt")})
public class Article {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(length=2048) private String title;
  @Column(length=4096) private String description;
  @Column(length=1024) private String url;
  @Column(length=1024) private String imageUrl;
  private Instant publishedAt;
  private String sourceName;
  private String category;
  @ManyToOne
  private Source source;
  // additional fields like isProcessed, language, tags etc.

  // getters/setters...
  public Long getId(){return id;}
  public void setId(Long id){this.id=id;}
  public String getTitle(){return title;}
  public void setTitle(String title){this.title=title;}
  public String getDescription(){return description;}
  public void setDescription(String description){this.description=description;}
  public String getUrl(){return url;}
  public void setUrl(String url){this.url=url;}
  public String getImageUrl(){return imageUrl;}
  public void setImageUrl(String imageUrl){this.imageUrl=imageUrl;}
  public Instant getPublishedAt(){return publishedAt;}
  public void setPublishedAt(Instant publishedAt){this.publishedAt=publishedAt;}
  public String getSourceName(){return sourceName;}
  public void setSourceName(String sourceName){this.sourceName=sourceName;}
  public String getCategory(){return category;}
  public void setCategory(String category){this.category=category;}
  public Source getSource(){return source;}
  public void setSource(Source source){this.source = source;}
}
