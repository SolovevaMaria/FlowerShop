package com.example.workdb.repository;

import com.example.workdb.entity.Feeds;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FeedRepository extends JpaRepository<Feeds, Long> {
    List<Feeds> findByFeedContainingIgnoreCase(String name);

    Page<Feeds> findByFeedContainingIgnoreCase(String feed, Pageable pageable);
}