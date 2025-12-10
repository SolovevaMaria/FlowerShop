
package com.example.workdb.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import com.example.workdb.DTOs.BouquetsDTO;
import com.example.workdb.services.impl.BouquetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private BouquetService bouquetService;

    @GetMapping({"/", "/index"})
    public String home(Authentication authentication, Model model) {
        try {
            List<BouquetsDTO> allBouquets = bouquetService.getAllBouquetsDTO();
            List<BouquetsDTO> featuredBouquets = allBouquets.stream()
                    .limit(3)
                    .collect(Collectors.toList());

            model.addAttribute("bouquets", featuredBouquets);

            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("username", authentication.getName());
                model.addAttribute("isAuthenticated", true);
                boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
                model.addAttribute("isAdmin", isAdmin);
            } else {
                model.addAttribute("isAuthenticated", false);
                model.addAttribute("isAdmin", false);
            }

            return "flowers/index";
        } catch (Exception e) {
            model.addAttribute("bouquets", List.of());
            return "flowers/index";
        }
    }

    @GetMapping("/buy-now")
    public String buyNowFromHome() {
        return "redirect:/bouquets";
    }
}