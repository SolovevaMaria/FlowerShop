package com.example.workdb.services.impl;

import com.example.workdb.DTOs.BouquetsDTO;

import com.example.workdb.entity.Bouquets;
import com.example.workdb.repository.BouquetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class BouquetService {

    @Autowired
    private BouquetRepository bouquetRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

public List<BouquetsDTO> getAllBouquets() {
    try {
        List<BouquetsDTO> result = new ArrayList<>();

        System.out.println("=== ПРЯМОЙ SQL ЗАПРОС ===");
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, bouquetName, descriptionBouquet, Price, photo FROM bouquets"
        );

        for (Map<String, Object> row : rows) {
            System.out.println("Row: " + row);

            BouquetsDTO dto = new BouquetsDTO();
            dto.setId(((Number) row.get("id")).longValue());
            dto.setBouquetName((String) row.get("bouquetName"));
            dto.setDescriptionBouquet((String) row.get("descriptionBouquet"));
            dto.setPrice((Double) row.get("Price"));
            dto.setPhoto((String) row.get("photo"));

            result.add(dto);
        }

        System.out.println("\n=== JPA ЗАПРОС ===");
        List<Bouquets> bouquets = bouquetRepository.findAll();
        for (Bouquets bouquet : bouquets) {
            System.out.println("JPA Entity: " + bouquet);
            System.out.println("  ID: " + bouquet.getId());
            System.out.println("  Name from getter: '" + bouquet.getBouquetName() + "'");
            System.out.println("  Desc from getter: '" + bouquet.getDescriptionBouquet() + "'");
        }

        return result;

    } catch (Exception e) {
        System.err.println("Error in service: " + e.getMessage());
        e.printStackTrace();
        return new ArrayList<>();
    }
}

    public BouquetsDTO createBouquet(BouquetsDTO bouquetDTO) {
        Bouquets bouquet = new Bouquets();
        bouquet.setBouquetName(bouquetDTO.getBouquetName());
        bouquet.setDescriptionBouquet(bouquetDTO.getDescriptionBouquet());
        bouquet.setPrice(bouquetDTO.getPrice());

        if (bouquetDTO.getPhoto() != null && !bouquetDTO.getPhoto().isEmpty()) {
            bouquet.setPhoto(bouquetDTO.getPhoto()); // Просто сохраняем Base64 строку
        }

        Bouquets savedBouquet = bouquetRepository.save(bouquet);
        return convertToDTO(savedBouquet);
    }

    public BouquetsDTO updateBouquet(Long id, BouquetsDTO bouquetDTO) {
        Bouquets bouquet = bouquetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Букет не найден"));

        bouquet.setBouquetName(bouquetDTO.getBouquetName());
        bouquet.setDescriptionBouquet(bouquetDTO.getDescriptionBouquet());
        bouquet.setPrice(bouquetDTO.getPrice());

        if (bouquetDTO.getPhoto() != null && !bouquetDTO.getPhoto().isEmpty()) {
            bouquet.setPhoto(bouquetDTO.getPhoto()); // Просто сохраняем Base64 строку
        }

        Bouquets updatedBouquet = bouquetRepository.save(bouquet);
        return convertToDTO(updatedBouquet);
    }

    public void deleteBouquet(Long id) {
        if (!bouquetRepository.existsById(id)) {
            throw new RuntimeException("Букет не найден");
        }
        bouquetRepository.deleteById(id);
    }

    public long getTotalBouquetsCount() {
        return bouquetRepository.count();
    }


public List<BouquetsDTO> getAllBouquetsDTO() {
    try {
        Long count = bouquetRepository.countAllBouquets();
        System.out.println("=== DEBUG: COUNT запрос вернул: " + count + " записей ===");

        List<Bouquets> bouquets = bouquetRepository.findAll();
        System.out.println("=== DEBUG: findAll() вернул: " + bouquets.size() + " записей ===");

        if (bouquets.isEmpty()) {
            System.out.println("=== ВНИМАНИЕ: bouquets.isEmpty() == true ===");
            System.out.println("=== ПРОВЕРЬТЕ: ");
            System.out.println("=== 1. Существует ли таблица 'bouquets' в базе данных?");
            System.out.println("=== 2. Правильно ли настроено подключение к базе?");
            System.out.println("=== 3. Совпадают ли имена столбцов в Entity и базе?");
        } else {
            for (Bouquets bouquet : bouquets) {
                System.out.println("=== Букет: ID=" + bouquet.getId() +
                        ", Name='" + bouquet.getBouquetName() + "'" +
                        ", Desc='" + (bouquet.getDescriptionBouquet() != null ? bouquet.getDescriptionBouquet().substring(0, Math.min(20, bouquet.getDescriptionBouquet().length())) : "null") + "...'" +
                        ", Photo=" + (bouquet.getPhoto() != null ? "Base64(" + bouquet.getPhoto().length() + " chars)" : "null") + " ===");
            }
        }

        return bouquets.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

    } catch (Exception e) {
        System.out.println("=== ОШИБКА в getAllBouquetsDTO(): " + e.getMessage() + " ===");
        e.printStackTrace();
        return Collections.emptyList();
    }
}

    public List<BouquetsDTO> getPopularBouquets() {
        List<Bouquets> allBouquets = bouquetRepository.findAll();

        if (allBouquets.size() <= 3) {
            return allBouquets.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }

        Collections.shuffle(allBouquets);
        return allBouquets.subList(0, 3).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BouquetsDTO> searchBouquets(String query) {
        try {
            List<Bouquets> bouquets = bouquetRepository.findByBouquetNameContainingIgnoreCase(query);
            System.out.println("=== Поиск букетов: '" + query + "', найдено: " + bouquets.size() + " ===");

            return bouquets.stream()
                    .map(bouquet -> convertToDTO(bouquet))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("=== Ошибка поиска букетов: " + e.getMessage() + " ===");
            return new ArrayList<>();
        }
    }

    public List<BouquetsDTO> getBouquetsByCategory(String category) {
        List<Bouquets> bouquets = bouquetRepository.findByBouquetNameContainingIgnoreCase(category);
        return bouquets.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<BouquetsDTO> getBouquetDTOById(Long id) {
        Optional<Bouquets> bouquet = bouquetRepository.findById(id);
        return bouquet.map(this::convertToDTO);
    }

    public Optional<Bouquets> getBouquetEntityById(Long id) {
        return bouquetRepository.findById(id);
    }

    private BouquetsDTO convertToDTO(Bouquets bouquet) {
        BouquetsDTO dto = new BouquetsDTO();
        dto.setId(bouquet.getId());
        dto.setBouquetName(bouquet.getBouquetName()); // ✅ СЕТТЕР ЕСТЬ
        dto.setDescriptionBouquet(bouquet.getDescriptionBouquet()); // ✅ СЕТТЕР ЕСТЬ
        dto.setPrice(bouquet.getPrice());
        dto.setPhoto(bouquet.getPhoto());
        return dto;
    }

    public boolean existsById(Long id) {
        return bouquetRepository.existsById(id);
    }

    public long getBouquetsCount() {
        return bouquetRepository.count();
    }

    public Page<BouquetsDTO> getAllBouquetsPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Bouquets> bouquetsPage = bouquetRepository.findAll(pageable);
        return bouquetsPage.map(this::convertToDTO);
    }

    public Page<BouquetsDTO> searchBouquetsPaginated(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Bouquets> bouquetsPage = bouquetRepository.findByBouquetNameContainingIgnoreCase(query, pageable);
        return bouquetsPage.map(this::convertToDTO);
    }
}