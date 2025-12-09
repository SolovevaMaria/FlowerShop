
package com.example.workdb.controllers;

import com.example.workdb.DTOs.BasketItemDTO;
import com.example.workdb.DTOs.BouquetsDTO;
import com.example.workdb.services.impl.BasketService;
import com.example.workdb.services.impl.BouquetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/bouquets")
public class BouquetsController {

    @Autowired
    private BouquetService bouquetService;

    @Autowired
    private BasketService basketService;

@GetMapping
public String getAllBouquets(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "9") int size,
        Authentication authentication,
        Model model) {

    System.out.println("=== CONTROLLER DEBUG START ===");

    Page<BouquetsDTO> bouquetsPage = bouquetService.getAllBouquetsPaginated(page, size);

    System.out.println("=== PAGINATION DEBUG ===");
    System.out.println("Page: " + page + ", Size: " + size);
    System.out.println("Total pages: " + bouquetsPage.getTotalPages());
    System.out.println("Total items: " + bouquetsPage.getTotalElements());
    System.out.println("Items on page: " + bouquetsPage.getContent().size());

    model.addAttribute("bouquets", bouquetsPage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", bouquetsPage.getTotalPages());
    model.addAttribute("totalItems", bouquetsPage.getTotalElements());

    // Аутентификация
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

    return "flowers/flowers";
}

    @GetMapping("/search")
    public String searchBouquets(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Authentication authentication,
            Model model) {

        Page<BouquetsDTO> bouquetsPage = bouquetService.searchBouquetsPaginated(query, page, size);
        model.addAttribute("bouquets", bouquetsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bouquetsPage.getTotalPages());
        model.addAttribute("totalItems", bouquetsPage.getTotalElements());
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

        return "flowers/flowers";
    }

    @GetMapping("/{id}")
    public String getBouquetById(@PathVariable Long id, Authentication authentication, Model model) {
        Optional<BouquetsDTO> bouquetOptional = bouquetService.getBouquetDTOById(id);

        if (bouquetOptional.isPresent()) {
            model.addAttribute("bouquet", bouquetOptional.get());
        }

        model.addAttribute("bouquets", bouquetService.getAllBouquets());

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

        return "flowers/flowers";
    }

    @GetMapping("/category/{category}")
    public String getBouquetsByCategory(@PathVariable String category, Authentication authentication, Model model) {
        List<BouquetsDTO> bouquets = bouquetService.getBouquetsByCategory(category);
        model.addAttribute("bouquets", bouquets);
        model.addAttribute("category", category);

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

        return "flowers/flowers";
    }

    @PostMapping("/buy-now/{id}")
    public String buyNow(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<BouquetsDTO> bouquetOptional = bouquetService.getBouquetDTOById(id);

            if (bouquetOptional.isPresent()) {
                BouquetsDTO bouquet = bouquetOptional.get();

                BasketItemDTO item = new BasketItemDTO();
                item.setProductType("BOUQUET");
                item.setProductId(id);
                item.setProductName(bouquet.getBouquetName());
                item.setPrice(bouquet.getPrice());
                item.setQuantity(1);
                item.setPhotoUrl(bouquet.getPhoto());

                basketService.addToBasket(item);
                redirectAttributes.addFlashAttribute("success", "Букет добавлен в корзину!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Букет не найден");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка добавления в корзину: " + e.getMessage());
        }
        return "redirect:/bouquets";
    }

}