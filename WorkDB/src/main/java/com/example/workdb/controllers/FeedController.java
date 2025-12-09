package com.example.workdb.controllers;

import com.example.workdb.DTOs.FeedsDTO;
import com.example.workdb.services.impl.FeedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.Optional;

@Controller
@RequestMapping("/feed")
public class FeedController {

    @Autowired
    private FeedService feedService;

    @GetMapping
    public String getAllFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Authentication authentication,
            Model model) {

        Page<FeedsDTO> feedsPage = feedService.getAllFeedPaginated(page, size);
        model.addAttribute("feeds", feedsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", feedsPage.getTotalPages());
        model.addAttribute("totalItems", feedsPage.getTotalElements());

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

        return "flowers/sborkaLent";
    }

    @GetMapping("/search")
    public String searchFeed(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Authentication authentication,
            Model model) {

        Page<FeedsDTO> feedsPage = feedService.searchFeedPaginated(query, page, size);
        model.addAttribute("feeds", feedsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", feedsPage.getTotalPages());
        model.addAttribute("totalItems", feedsPage.getTotalElements());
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

        return "flowers/sborkaLent";
    }

    @GetMapping("/{id}")
    public String getFeedById(@PathVariable Long id, Authentication authentication, Model model) {
        Optional<FeedsDTO> feedOptional = feedService.getFeedDTOById(id);
        if (feedOptional.isPresent()) {
            model.addAttribute("selectedFeed", feedOptional.get());
            model.addAttribute("feeds", feedService.getAllFeedDTO());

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

            return "flowers/sborkaLent";
        }
        return "redirect:/feed";
    }
}
