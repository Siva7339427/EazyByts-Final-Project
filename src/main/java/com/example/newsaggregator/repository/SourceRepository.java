package com.example.newsaggregator.repository;
import com.example.newsaggregator.model.Source;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceRepository extends JpaRepository<Source,Long> {}
