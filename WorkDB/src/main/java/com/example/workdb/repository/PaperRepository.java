package com.example.workdb.repository;

import com.example.workdb.entity.Papers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaperRepository extends JpaRepository<Papers, Long> {
    List<Papers> findByPaperContainingIgnoreCase(String paper);

  Page<Papers> findByPaperContainingIgnoreCase(String paper, Pageable pageable);
}