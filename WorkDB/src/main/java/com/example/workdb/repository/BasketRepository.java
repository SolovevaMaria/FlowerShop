package com.example.workdb.repository;

import com.example.workdb.entity.Bascket;
import com.example.workdb.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BasketRepository extends JpaRepository<Bascket, Long> {
    Optional<Bascket> findByUser(User user);
    Optional<Bascket> findByUserId(Long userId);
}