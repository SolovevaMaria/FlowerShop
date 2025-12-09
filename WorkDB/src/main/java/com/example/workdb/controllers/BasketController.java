package com.example.workdb.controllers;

import com.example.workdb.DTOs.BascketDTO;
import com.example.workdb.DTOs.BasketItemDTO;
import com.example.workdb.services.impl.BasketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/basket")
public class BasketController {

    @Autowired
    private BasketService basketService;

@PostMapping("/add")
@ResponseBody
public ResponseEntity<String> addToBasket(@RequestBody BasketItemDTO itemDTO) {
    try {
        System.out.println("Adding item to basket: " + itemDTO);
        basketService.addToBasket(itemDTO);
        return ResponseEntity.ok("Товар добавлен в корзину");
    } catch (Exception e) {
        System.out.println("Error adding to basket: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
    }
}
    @GetMapping
    public String getBasket(Model model) {
        try {
            BascketDTO basket = basketService.getCurrentBasket();
            model.addAttribute("basket", basket);

            System.out.println("=== BASKET CONTROLLER ===");
            System.out.println("Basket items: " + (basket.getItems() != null ? basket.getItems().size() : 0));
            System.out.println("Total amount: " + basket.getTotalAmount());
            System.out.println("Total items: " + basket.getTotalItems());

            return "flowers/basket";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки корзины: " + e.getMessage());
            return "flowers/basket";
        }
    }

@GetMapping("/count")
@ResponseBody
public ResponseEntity<Integer> getBasketCount() {
    try {
        BascketDTO basket = basketService.getCurrentBasket();
        return ResponseEntity.ok(basket.getTotalItems());
    } catch (Exception e) {
        System.out.println("Error getting basket count: " + e.getMessage());
        return ResponseEntity.ok(0);
    }
}

    @PostMapping("/clear")
    @ResponseBody
    public ResponseEntity<String> clearBasket() {
        try {
            basketService.clearBasket();
            return ResponseEntity.ok("Корзина очищена");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка очистки: " + e.getMessage());
        }
    }

    @PostMapping("/sync")
    @ResponseBody
    public ResponseEntity<String> syncBasket(@RequestBody List<BasketItemDTO> localItems) {
        try {
            basketService.syncBasket(localItems);
            return ResponseEntity.ok("Корзина синхронизирована");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка синхронизации: " + e.getMessage());
        }
    }
}

