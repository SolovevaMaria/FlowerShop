package com.example.workdb.repository;

import com.example.workdb.entity.Bouquets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface BouquetRepository extends JpaRepository<Bouquets, Long> {
    List<Bouquets> findByBouquetNameContainingIgnoreCase(String name);

   Page<Bouquets> findByBouquetNameContainingIgnoreCase(String bouquetName, Pageable pageable);

    @Query(value = "SELECT COUNT(*) FROM bouquets", nativeQuery = true)
    Long countAllBouquets();
}
