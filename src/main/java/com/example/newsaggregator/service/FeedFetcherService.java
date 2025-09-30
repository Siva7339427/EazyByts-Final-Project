package com.example.newsaggregator.service;

import com.example.newsaggregator.model.Article;
import com.example.newsaggregator.model.Source;
import com.example.newsaggregator.repository.ArticleRepository;
import com.example.newsaggregator.repository.SourceRepository;
import com.rometools.rome.feed.synd.*;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class FeedFetcherService {

  @Autowired private SourceRepository sourceRepo;
  @Autowired private ArticleRepository articleRepo;

  @Value("${app.fetch.intervalMs:300000}")
  private long intervalMs;

  // Run periodically to fetch RSS feeds
  @Scheduled(fixedDelayString = "${app.fetch.intervalMs:300000}")
  public void fetchAllFeeds(){
    List<Source> sources = sourceRepo.findAll();
    for (Source s : sources) {
      try {
        fetchFeed(s);
      } catch (Exception ex) {
        // log and continue
        System.err.println("Failed to fetch " + s.getFeedUrl() + " -> " + ex.getMessage());
      }
    }
  }

  public void fetchFeed(Source source) throws Exception{
    URL feedUrl = new URL(source.getFeedUrl());
    SyndFeedInput input = new SyndFeedInput();
    SyndFeed feed = input.build(new XmlReader(feedUrl));
    for (SyndEntry entry : feed.getEntries()) {
      // dedupe by link
      Optional<Article> existing = articleRepo.findAll().stream().filter(a -> a.getUrl() != null && a.getUrl().equals(entry.getLink())).findFirst();
      if (existing.isPresent()) continue;
      Article a = new Article();
      a.setTitle(entry.getTitle());
      a.setUrl(entry.getLink());
      a.setDescription(entry.getDescription()!=null?entry.getDescription().getValue():null);
      if (!entry.getEnclosures().isEmpty()) {
        a.setImageUrl(entry.getEnclosures().get(0).getUrl());
      }
      a.setPublishedAt(entry.getPublishedDate()!=null?entry.getPublishedDate().toInstant():Instant.now());
      a.setSource(source);
      a.setSourceName(source.getName());
      a.setCategory(source.getCategory());
      articleRepo.save(a);
    }
  }
}

