package com.example.newsaggregator.repository;
import com.example.newsaggregator.model.Bookmark;
import com.example.newsaggregator.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookmarkRepository extends JpaRepository<Bookmark,Long> {
  List<Bookmark> findByUser(User user);
  Bookmark findByUserAndArticleId(User user, Long articleId);
}

