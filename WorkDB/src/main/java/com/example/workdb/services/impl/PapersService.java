package com.example.workdb.services.impl;

import com.example.workdb.DTOs.PapersDTO;
import com.example.workdb.entity.Papers;
import com.example.workdb.repository.PaperRepository;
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
public class PapersService {

    @Autowired
    private PaperRepository paperRepository;

    public List<Papers> getAllPapers() {
        return paperRepository.findAll();
    }

    public Optional<Papers> getPaperById(Long id) {
        return paperRepository.findById(id);
    }


public List<PapersDTO> getAllPapersDTO() {
    try {
        List<Papers> papers = paperRepository.findAll();
        System.out.println("=== DEBUG PAPERS SERVICE ===");
        System.out.println("Found papers: " + papers.size());

        for (Papers paper : papers) {
            System.out.println("=== Бумага: " + paper.getId() +
                    " | Название: '" + paper.getPaper() + "'" +
                    " | Фото: " + (paper.getPhoto() != null ?
                    "есть (" + paper.getPhoto().length() + " chars)" : "NULL") + " ===");
        }

        return papers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    } catch (Exception e) {
        System.out.println("=== Ошибка: " + e.getMessage() + " ===");
        e.printStackTrace();
        return new ArrayList<>();
    }
}

    public Optional<PapersDTO> getPaperDTOById(Long id) {
        return paperRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<PapersDTO> searchPapers(String query) {
        try {
            List<Papers> papers = paperRepository.findByPaperContainingIgnoreCase(query);
            System.out.println("=== Поиск бумаги: '" + query + "', найдено: " + papers.size() + " ===");

            return papers.stream()
                    .map(paper -> convertToDTO(paper))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("=== Ошибка поиска бумаги: " + e.getMessage() + " ===");
            return new ArrayList<>();
        }
    }

    public List<PapersDTO> findByPaperContainingDTO(String paper) {
        return paperRepository.findByPaperContainingIgnoreCase(paper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Papers savePaper(Papers paper) {
        return paperRepository.save(paper);
    }

    public PapersDTO createPaper(PapersDTO paperDTO) {
        Papers paper = new Papers();
        paper.setPaper(paperDTO.getPaper());
        paper.setPrice(paperDTO.getPrice());
        paper.setPhoto(paperDTO.getPhoto());

        Papers savedPaper = paperRepository.save(paper);
        return convertToDTO(savedPaper);
    }

    public PapersDTO updatePaper(Long id, PapersDTO paperDTO) {
        Papers paper = paperRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Бумага не найдена"));

        paper.setPaper(paperDTO.getPaper());
        paper.setPrice(paperDTO.getPrice());

        if (paperDTO.getPhoto() != null && !paperDTO.getPhoto().isEmpty()) {
            paper.setPhoto(paperDTO.getPhoto());
        }

        Papers updatedPaper = paperRepository.save(paper);
        return convertToDTO(updatedPaper);
    }

    public void deletePaper(Long id) {
        if (!paperRepository.existsById(id)) {
            throw new RuntimeException("Бумага не найдена");
        }
        paperRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return paperRepository.existsById(id);
    }

    public List<PapersDTO> getPapersByPriceRange(Double minPrice, Double maxPrice) {
        return paperRepository.findAll().stream()
                .filter(paper -> {
                    Double price = paper.getPrice();
                    return price != null && price >= minPrice && price <= maxPrice;
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PapersDTO> getPopularPapers() {
        return paperRepository.findAll().stream()
                .limit(6)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private PapersDTO convertToDTO(Papers paper) {
        PapersDTO dto = new PapersDTO();
        dto.setId(paper.getId());
        dto.setPaper(paper.getPaper());
        dto.setPrice(paper.getPrice());
        dto.setPhoto(paper.getPhoto());
        dto.setDescription("Упаковочная бумага для букетов"); // Добавьте описание

        return dto;
    }

    public Page<PapersDTO> getAllPapersPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Papers> papersPage = paperRepository.findAll(pageable);
        return papersPage.map(paper -> convertToDTO(paper)); // lambda
    }

    public long getTotalPapersCount() {
        return paperRepository.count();
    }
    public Page<PapersDTO> searchPapersPaginated(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Papers> papersPage = paperRepository.findByPaperContainingIgnoreCase(query, pageable);
        return papersPage.map(this::convertToDTO);
    }
}