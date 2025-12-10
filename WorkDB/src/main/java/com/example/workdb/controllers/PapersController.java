package com.example.workdb.controllers;

import com.example.workdb.DTOs.PapersDTO;
import com.example.workdb.services.impl.PapersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/papers")
public class PapersController {

    @Autowired
    private PapersService papersService;

    @GetMapping
    public String getAllPapers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Authentication authentication,
            Model model) {

        Page<PapersDTO> papersPage = papersService.getAllPapersPaginated(page, size);
        model.addAttribute("papers", papersPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", papersPage.getTotalPages());
        model.addAttribute("totalItems", papersPage.getTotalElements());

        if (authentication != null && authentication.isAuthenticated() &&
                !authentication.getName().equals("anonymousUser")) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("isAuthenticated", true);
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
            model.addAttribute("isAdmin", isAdmin);
        } else {
            model.addAttribute("isAuthenticated", false);
            model.addAttribute("isAdmin", false);
        }

        return "flowers/sborkaPakage";
    }

    @GetMapping("/search")
    public String searchPapers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Authentication authentication,
            Model model) {

        Page<PapersDTO> papersPage = papersService.searchPapersPaginated(query, page, size);
        model.addAttribute("papers", papersPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", papersPage.getTotalPages());
        model.addAttribute("totalItems", papersPage.getTotalElements());
        model.addAttribute("searchQuery", query);

        if (authentication != null && authentication.isAuthenticated() &&
                !authentication.getName().equals("anonymousUser")) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("isAuthenticated", true);
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
            model.addAttribute("isAdmin", isAdmin);
        } else {
            model.addAttribute("isAuthenticated", false);
            model.addAttribute("isAdmin", false);
        }

        return "flowers/sborkaPakage";
    }
}