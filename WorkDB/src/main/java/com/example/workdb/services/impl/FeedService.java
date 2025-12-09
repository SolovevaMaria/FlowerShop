package com.example.workdb.services.impl;

import com.example.workdb.DTOs.FeedsDTO;
import com.example.workdb.entity.Feeds;
import com.example.workdb.repository.FeedRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class FeedService {

    @Autowired
    private FeedRepository feedRepository;

    public List<Feeds> getAllFeed() {
        return feedRepository.findAll();
    }

    public List<FeedsDTO> getAllFeedDTO() {
        try {
            List<Feeds> feeds = feedRepository.findAll();
            System.out.println("=== DEBUG FEEDS SERVICE ===");
            System.out.println("Found feeds: " + feeds.size());

            for (Feeds feed : feeds) {
                System.out.println("=== Лента: " + feed.getId() +
                        " | Название: '" + feed.getFeed() + "'" +
                        " | Цена: " + feed.getPrice() +
                        " | Фото: " + (feed.getPhoto() != null ? "есть (" + feed.getPhoto().length() + " chars)" : "нет") + " ===");
            }

            return feeds.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("=== Ошибка: " + e.getMessage() + " ===");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Optional<Feeds> getFeedById(Long id) {
        return feedRepository.findById(id);
    }

    public Optional<FeedsDTO> getFeedDTOById(Long id) {
        return feedRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<FeedsDTO> searchFeed(String query) {
        try {
            List<Feeds> feeds = feedRepository.findByFeedContainingIgnoreCase(query);
            System.out.println("=== Поиск лент: '" + query + "', найдено: " + feeds.size() + " ===");

            return feeds.stream()
                    .map(feed -> convertToDTO(feed))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("=== Ошибка поиска лент: " + e.getMessage() + " ===");
            return new ArrayList<>();
        }
    }

    public List<FeedsDTO> searchFeedDTO(String query) {
        return feedRepository.findByFeedContainingIgnoreCase(query).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Feeds saveFeed(Feeds feed) {
        return feedRepository.save(feed);
    }

    public FeedsDTO createFeed(FeedsDTO feedDTO) {
        Feeds feed = new Feeds();
        feed.setFeed(feedDTO.getFeed());
        feed.setPrice(feedDTO.getPrice());
        feed.setPhoto(feedDTO.getPhoto());

        Feeds savedFeed = feedRepository.save(feed);
        return convertToDTO(savedFeed);
    }

    public FeedsDTO updateFeed(Long id, FeedsDTO feedDTO) {
        Feeds feed = feedRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Лента не найдена"));

        feed.setFeed(feedDTO.getFeed());
        feed.setPrice(feedDTO.getPrice());

        if (feedDTO.getPhoto() != null && !feedDTO.getPhoto().isEmpty()) {
            feed.setPhoto(feedDTO.getPhoto());
        }

        Feeds updatedFeed = feedRepository.save(feed);
        return convertToDTO(updatedFeed);
    }

    public void deleteFeed(Long id) {
        if (!feedRepository.existsById(id)) {
            throw new RuntimeException("Лента не найдена");
        }
        feedRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return feedRepository.existsById(id);
    }

    public List<FeedsDTO> getFeedByPriceRange(Double minPrice, Double maxPrice) {
        return feedRepository.findAll().stream()
                .filter(feed -> {
                    Double price = feed.getPrice(); // Получаем Double напрямую
                    return price != null && price >= minPrice && price <= maxPrice;
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FeedsDTO> getPopularFeeds() {
        return feedRepository.findAll().stream()
                .limit(6)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private FeedsDTO convertToDTO(Feeds feed) {
        FeedsDTO dto = new FeedsDTO();
        dto.setId(feed.getId());
        dto.setFeed(feed.getFeed());
        dto.setPrice(feed.getPrice());
        dto.setPhoto(feed.getPhoto());

        return dto;
    }

    public Page<FeedsDTO> getAllFeedPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Feeds> feedPage = feedRepository.findAll(pageable);
        return feedPage.map(this::convertToDTO);
    }

    public long getTotalFeedCount() {
        return feedRepository.count();
    }
    public Page<FeedsDTO> searchFeedPaginated(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Feeds> feedPage = feedRepository.findByFeedContainingIgnoreCase(query, pageable);
        return feedPage.map(this::convertToDTO);
    }
}