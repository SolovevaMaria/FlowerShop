package com.example.workdb.services.impl;

import com.example.workdb.entity.Flowers;
import com.example.workdb.DTOs.FlowersDTO;
import com.example.workdb.repository.FlowerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class FlowersService {

    @Autowired
    private FlowerRepository flowerRepository;

public List<FlowersDTO> getAllFlowersDTO() {
    try {
        List<Flowers> flowers = flowerRepository.findAll();
        System.out.println("=== DEBUG FLOWERS SERVICE ===");
        System.out.println("Found flowers: " + flowers.size());

        for (Flowers flower : flowers) {
            System.out.println("=== Цветок: " + flower.getId() +
                    " | Название: '" + flower.getFlower() + "'" +
                    " | Цена: " + flower.getPrice() +
                    " | Описание: '" + flower.getDescription() + "'" +
                    " | Фото: " + (flower.getPhoto() != null ? "есть (" + flower.getPhoto().length() + " chars)" : "нет") + " ===");
        }

        return flowers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    } catch (Exception e) {
        System.out.println("=== Ошибка: " + e.getMessage() + " ===");
        e.printStackTrace();
        return new ArrayList<>();
    }
}

    public Optional<Flowers> getFlowerById(Long id) {
        return flowerRepository.findById(id);
    }

    public Optional<FlowersDTO> getFlowerDTOById(Long id) {
        return flowerRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<Flowers> getFlowersByType(String type) {
        return flowerRepository.findByFlowerContainingIgnoreCase(type);
    }

    public List<FlowersDTO> getFlowersByTypeDTO(String type) {
        return flowerRepository.findByFlowerContainingIgnoreCase(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FlowersDTO> searchFlowers(String query) {
        try {
            List<Flowers> flowers = flowerRepository.findByFlowerContainingIgnoreCase(query);
            System.out.println("=== Поиск цветов: '" + query + "', найдено: " + flowers.size() + " ===");

            return flowers.stream()
                    .map(flower -> convertToDTO(flower))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("=== Ошибка поиска цветов: " + e.getMessage() + " ===");
            return new ArrayList<>();
        }
    }
    public List<FlowersDTO> searchFlowersDTO(String query) {
        return flowerRepository.findByFlowerContainingIgnoreCase(query).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public FlowersDTO createFlower(FlowersDTO flowerDTO) {
        Flowers flower = new Flowers();
        flower.setFlower(flowerDTO.getFlower());
        flower.setDescription(flowerDTO.getDescription());
        flower.setPrice(flowerDTO.getPrice());
        flower.setPhoto(flowerDTO.getPhoto());

        Flowers savedFlower = flowerRepository.save(flower);
        return convertToDTO(savedFlower);
    }

    public FlowersDTO updateFlower(Long id, FlowersDTO flowerDTO) {
        Flowers flower = flowerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Цветок не найден"));

        flower.setFlower(flowerDTO.getFlower());
        flower.setDescription(flowerDTO.getDescription());
        flower.setPrice(flowerDTO.getPrice());

        if (flowerDTO.getPhoto() != null && !flowerDTO.getPhoto().isEmpty()) {
            flower.setPhoto(flowerDTO.getPhoto());
        }

        Flowers updatedFlower = flowerRepository.save(flower);
        return convertToDTO(updatedFlower);
    }

    public void deleteFlower(Long id) {
        flowerRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return flowerRepository.existsById(id);
    }

    public List<FlowersDTO> getFlowersByPriceRange(Double minPrice, Double maxPrice) {
        return flowerRepository.findAll().stream()
                .filter(flower -> {
                    Double price = flower.getPrice(); // Получаем Double напрямую
                    return price != null && price >= minPrice && price <= maxPrice;
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FlowersDTO> getPopularFlowers() {
        return flowerRepository.findAll().stream()
                .limit(8)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private FlowersDTO convertToDTO(Flowers flower) {
        FlowersDTO dto = new FlowersDTO();
        dto.setId(flower.getId());
        dto.setFlower(flower.getFlower());
        dto.setDescription(flower.getDescription());
        dto.setPrice(flower.getPrice());

        System.out.println("=== Конвертация цветка: " + flower.getFlower() +
                ", фото: " + (flower.getPhoto() != null ?
                "длина: " + flower.getPhoto().length() + " chars" : "null") + " ===");

        dto.setPhoto(flower.getPhoto());

        return dto;
    }

    public Page<FlowersDTO> getAllFlowersPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Flowers> flowersPage = flowerRepository.findAll(pageable);
        return flowersPage.map(this::convertToDTO);
    }
    public Page<FlowersDTO> searchFlowersPaginated(String query, int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);

            List<Flowers> allFlowers = flowerRepository.findByFlowerContainingIgnoreCase(query);

            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), allFlowers.size());

            if (start > allFlowers.size()) {
                return Page.empty();
            }

            List<FlowersDTO> content = allFlowers.subList(start, end)
                    .stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            System.out.println("=== Поиск цветов: '" + query + "', страница: " + page +
                    ", показано: " + content.size() + " из " + allFlowers.size() + " ===");

            return new PageImpl<>(content, pageable, allFlowers.size());

        } catch (Exception e) {
            System.out.println("=== Ошибка поиска цветов с пагинацией: " + e.getMessage() + " ===");
            return Page.empty();
        }
    }
    public long getTotalFlowersCount() {
        return flowerRepository.count();
    }



    }
