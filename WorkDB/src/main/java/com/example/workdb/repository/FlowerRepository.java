package com.example.workdb.repository;

import com.example.workdb.entity.Flowers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FlowerRepository extends JpaRepository<Flowers, Long> {
    List<Flowers> findByFlowerContainingIgnoreCase(String name);

    Page<Flowers> findByFlowerContainingIgnoreCase(String flower, Pageable pageable);


}
