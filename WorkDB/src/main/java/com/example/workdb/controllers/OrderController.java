package com.example.workdb.controllers;

import com.example.workdb.DTOs.BascketDTO;
import com.example.workdb.DTOs.OrderDTO;
import com.example.workdb.services.impl.BasketService;
import com.example.workdb.services.impl.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private BasketService basketService;

    @GetMapping("/checkout")
    public String showCheckoutForm(Model model) {
        try {
            BascketDTO basket = basketService.getCurrentBasket();
            model.addAttribute("basket", basket);
        } catch (Exception e) {
            model.addAttribute("basket", new BascketDTO());
        }
        model.addAttribute("orderDTO", new OrderDTO());
        return "flowers/oformlenie";
    }

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> orderData) {
        System.out.println("=== CREATE ORDER CALLED ===");
        System.out.println("Received data: " + orderData);

        try {
            System.out.println("Customer name: " + orderData.get("firstName") + " " + orderData.get("lastName"));
            System.out.println("Phone: " + orderData.get("phone"));
            System.out.println("Email: " + orderData.get("email"));
            System.out.println("Total amount: " + orderData.get("totalAmount"));

            // Просто возвращаем успех
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "orderId", "TEST_" + System.currentTimeMillis(),
                    "message", "Заказ успешно создан!"
            ));

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Ошибка: " + e.getMessage()
            ));
        }
    }
}
