package com.example.workdb.controllers;

import com.example.workdb.DTOs.FlowersDTO;
import com.example.workdb.services.impl.FlowersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/flowers")
public class FlowersController {

    @Autowired
    private FlowersService flowersService;

@GetMapping
public String getAllFlowers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "9") int size,
        Authentication authentication,
        Model model) {

    Page<FlowersDTO> flowersPage = flowersService.getAllFlowersPaginated(page, size);
    model.addAttribute("flowers", flowersPage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", flowersPage.getTotalPages());
    model.addAttribute("totalItems", flowersPage.getTotalElements());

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

    return "flowers/sborkaFlowers";
}
    @GetMapping("/search")
    public String searchFlowers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Model model) {

        Page<FlowersDTO> flowersPage = flowersService.getAllFlowersPaginated(page, size);
        model.addAttribute("flowers", flowersPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", flowersPage.getTotalPages());
        model.addAttribute("totalItems", flowersPage.getTotalElements());

        return "flowers/sborkaFlowers";
    }
}