package com.example.newsaggregator.controller;

import com.example.newsaggregator.model.Article;
import com.example.newsaggregator.model.Bookmark;
import com.example.newsaggregator.model.User;
import com.example.newsaggregator.repository.ArticleRepository;
import com.example.newsaggregator.repository.BookmarkRepository;
import com.example.newsaggregator.repository.SourceRepository;
import com.example.newsaggregator.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ArticleController {

  @Autowired private ArticleRepository articleRepo;
  @Autowired private BookmarkRepository bookmarkRepo;
  @Autowired private UserRepository userRepo;
  @Autowired private SourceRepository sourceRepo;

  @GetMapping("/sources")
  public List<?> listSources(){ return sourceRepo.findAll(); }

  @GetMapping("/articles")
  public Map<String,Object> listArticles(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String category,
      @RequestParam(defaultValue = "new") String sort,
      HttpServletRequest req) {

    Pageable pg = PageRequest.of(page, size, sort.equals("old")?Sort.by("publishedAt").ascending():Sort.by("publishedAt").descending());

    Page<Article> p;
    if(q!=null && !q.isBlank()){
      p = articleRepo.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(q,q, pg);
    } else if (category!=null && !category.isBlank()){
      p = articleRepo.findByCategory(category, pg);
    } else {
      p = articleRepo.findAll(pg);
    }

    // Personalize if user present
    User user = (User) req.getAttribute("user");
    List<Article> content = p.getContent();
    if(user!=null && !user.getPreferences().isEmpty()){
      Set<String> prefs = user.getPreferences();
      content.sort((a,b)-> {
        int sa = prefs.contains(a.getCategory()) ? 1 : 0;
        int sb = prefs.contains(b.getCategory()) ? 1 : 0;
        return Integer.compare(sb, sa); // prefer matching pref
      });
    }

    // prepare minimal DTO
    List<Map<String,Object>> out = new ArrayList<>();
    for(Article a : content){
      Map<String,Object> m = new HashMap<>();
      m.put("id", a.getId());
      m.put("title", a.getTitle());
      m.put("description", a.getDescription());
      m.put("url", a.getUrl());
      m.put("imageUrl", a.getImageUrl());
      m.put("publishedAt", a.getPublishedAt());
      m.put("sourceName", a.getSourceName());
      m.put("category", a.getCategory());
      out.add(m);
    }
    Map<String,Object> resp = new HashMap<>();
    resp.put("content", out);
    resp.put("page", p.getNumber());
    resp.put("totalPages", p.getTotalPages());
    resp.put("totalElements", p.getTotalElements());
    return resp;
  }

  @PostMapping("/articles/{id}/bookmark")
  public void bookmark(@PathVariable Long id, HttpServletRequest req){
    User user = (User) req.getAttribute("user");
    if(user==null) throw new RuntimeException("Unauthorized");
    Article a = articleRepo.findById(id).orElseThrow(()->new RuntimeException("Not found"));
    Bookmark existing = bookmarkRepo.findByUserAndArticleId(user, id);
    if(existing == null){
      Bookmark b = new Bookmark();
      b.setUser(user);
      b.setArticleId(id);
      b.setTitle(a.getTitle());
      b.setUrl(a.getUrl());
      bookmarkRepo.save(b);
    } else {
      bookmarkRepo.delete(existing); // toggle behavior
    }
  }

  @GetMapping("/users/me/bookmarks")
  public List<Map<String,Object>> getBookmarks(HttpServletRequest req){
    User user = (User) req.getAttribute("user");
    if(user==null) throw new RuntimeException("Unauthorized");
    List<Bookmark> list = bookmarkRepo.findByUser(user);
    List<Map<String,Object>> out = new ArrayList<>();
    for(Bookmark b : list){
      Map<String,Object> m = new HashMap<>();
      m.put("articleId", b.getArticleId());
      m.put("title", b.getTitle());
      m.put("url", b.getUrl());
      out.add(m);
    }
    return out;
  }

  @PostMapping("/users/me/prefs")
  public void savePrefs(@RequestBody Map<String,Object> payload, HttpServletRequest req){
    User user = (User) req.getAttribute("user");
    Set<String> prefs = new HashSet<>();
    if(payload.containsKey("categories")){
      List<String> cats = (List<String>) payload.get("categories");
      if(cats!=null) prefs.addAll(cats);
    }
    if(user!=null){
      user.setPreferences(prefs);
      userRepo.save(user);
    } else {
      // For unauth users, ignore or set in cookie in frontend
    }
  }
}

