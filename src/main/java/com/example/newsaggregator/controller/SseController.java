package com.example.newsaggregator.controller;

import com.example.newsaggregator.model.Article;
import com.example.newsaggregator.repository.ArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/stream")
public class SseController {

  private final List<SseEmitter> clients = new CopyOnWriteArrayList<>();

  @Autowired ArticleRepository articleRepo;

  @GetMapping("/updates")
  public SseEmitter stream(){
    SseEmitter emitter = new SseEmitter(0L); // no timeout
    clients.add(emitter);
    emitter.onCompletion(() -> clients.remove(emitter));
    emitter.onTimeout(() -> clients.remove(emitter));
    return emitter;
  }

  // Simple method to broadcast new article — called by fetcher optionally
  public void broadcastNewArticle(Article a) {
    Map<String,Object> payload = new HashMap<>();
    payload.put("id", a.getId());
    payload.put("title", a.getTitle());
    payload.put("description", a.getDescription());
    payload.put("url", a.getUrl());
    payload.put("imageUrl", a.getImageUrl());
    payload.put("publishedAt", a.getPublishedAt());
    payload.put("sourceName", a.getSourceName());

    List<SseEmitter> dead = new ArrayList<>();
    clients.forEach(em -> {
      try {
        em.send(SseEmitter.event().name("article").data(payload, MediaType.APPLICATION_JSON));
      } catch (IOException e) { dead.add(em); }
    });
    clients.removeAll(dead);
  }
}
