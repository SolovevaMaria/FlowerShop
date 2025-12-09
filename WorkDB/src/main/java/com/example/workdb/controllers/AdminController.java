package com.example.workdb.controllers;

import com.example.workdb.DTOs.*;
import com.example.workdb.entity.*;
import com.example.workdb.repository.FlowerRepository;
import com.example.workdb.repository.UserRepository;
import com.example.workdb.services.impl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private BouquetService bouquetService;
    @Autowired private PapersService papersService;
    @Autowired private FlowersService flowersService;
    @Autowired private FeedService feedService;
    @Autowired private OrderService orderService; // Добавлен сервис заказов
    @Autowired private UserRepository userRepository;
    @Autowired private FlowerRepository flowerRepository;

    @GetMapping
public String adminPanel(Authentication authentication, Model model) {
    if (authentication == null || !authentication.isAuthenticated()) {
        return "redirect:/auth/login";
    }
    // Проверка на роль администратора
    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

    if (!isAdmin) {
        return "redirect:/auth/profile";
    }

    try {
        System.out.println("=== ADMIN PANEL ACCESSED ===");

        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalBouquets", bouquetService.getAllBouquets().size());
        model.addAttribute("totalFlowers", flowersService.getAllFlowersDTO().size());
        model.addAttribute("totalOrders", orderService.getAllOrders().size());

        model.addAttribute("username", authentication.getName());

        return "admin/panel";
    } catch (Exception e) {
        System.out.println("=== ERROR IN ADMIN PANEL: " + e.getMessage() + " ===");
        e.printStackTrace();

        model.addAttribute("totalUsers", 0);
        model.addAttribute("totalBouquets", 0);
        model.addAttribute("totalFlowers", 0);
        model.addAttribute("totalOrders", 0);
        model.addAttribute("username", authentication.getName());

        return "admin/panel";
    }
}

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Пользователь успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка удаления: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/orders/update-status/{id}")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Статус заказа #" + id + " обновлен на: " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка обновления статуса: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/orders/{id}/details")
    public String getOrderDetails(@PathVariable Long id, Model model) {
        try {
            Optional<OrderDTO> orderDTO = orderService.getOrderById(id);
            if (orderDTO.isPresent()) {
                model.addAttribute("order", orderDTO.get());
                return "admin/order-details";
            } else {
                model.addAttribute("error", "Заказ с ID " + id + " не найден");
                return "redirect:/admin/orders";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки деталей заказа: " + e.getMessage());
            return "redirect:/admin/orders";
        }
    }

    @GetMapping("/users")
    public String userManagement(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @GetMapping("/orders")
    public String orderManagement(Model model) {
        try {
            // Получаем DTO вместо сущностей
            List<OrderDTO> orders = orderService.getAllOrders();
            System.out.println("=== LOADED ORDERS: " + orders.size() + " ===");

            for (OrderDTO order : orders) {
                System.out.println("Order ID: " + order.getId() +
                        ", Customer: " + order.getCustomerName() +
                        ", Total: " + order.getTotalAmount() +
                        ", Status: " + order.getStatus());
            }

            model.addAttribute("orders", orders);
            return "admin/orders";
        } catch (Exception e) {
            System.out.println("=== ERROR IN ORDER MANAGEMENT: " + e.getMessage() + " ===");
            e.printStackTrace();
            model.addAttribute("orders", Collections.emptyList());
            return "admin/orders";
        }
    }

@PostMapping("/users/make-admin/{id}")
public String makeAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
        System.out.println("=== MAKING USER ADMIN: " + id + " ===");
        userService.makeAdmin(id);
        redirectAttributes.addFlashAttribute("success", "Пользователь назначен администратором");
        System.out.println("=== USER MADE ADMIN SUCCESSFULLY ===");
    } catch (Exception e) {
        System.out.println("=== ERROR MAKING ADMIN: " + e.getMessage() + " ===");
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
    }
    return "redirect:/admin/users";
}

    @PostMapping("/users/make-user/{id}")
    public String makeUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== MAKING ADMIN USER: " + id + " ===");
            userService.makeUser(id); // Этот метод нужно добавить в UserService
            redirectAttributes.addFlashAttribute("success", "Пользователь снят с роли администратора");
            System.out.println("=== ADMIN MADE USER SUCCESSFULLY ===");
        } catch (Exception e) {
            System.out.println("=== ERROR MAKING USER: " + e.getMessage() + " ===");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

@GetMapping("/bouquets")
public String bouquetManagement(Model model) {
    try {
        List<BouquetsDTO> bouquets = bouquetService.getAllBouquetsDTO();
        System.out.println("=== LOADED BOUQUETS: " + bouquets.size() + " ===");

        for (BouquetsDTO bouquet : bouquets) {
            System.out.println("Bouquet: " + bouquet.getBouquetName() +
                    ", Price: " + bouquet.getPrice() +
                    ", Description: " + bouquet.getDescriptionBouquet());
        }

        model.addAttribute("bouquets", bouquets);
        return "admin/bouquets";
    } catch (Exception e) {
        System.out.println("=== ERROR IN BOUQUET MANAGEMENT: " + e.getMessage() + " ===");
        e.printStackTrace();
        model.addAttribute("bouquets", Collections.emptyList());
        return "admin/bouquets";
    }
}

@GetMapping("/bouquets/{id}")
@ResponseBody
public ResponseEntity<Map<String, Object>> getBouquetForEdit(@PathVariable Long id) {
    Optional<BouquetsDTO> bouquet = bouquetService.getBouquetDTOById(id);
    if (bouquet.isPresent()) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", bouquet.get().getId());
        response.put("bouquetName", bouquet.get().getBouquetName());
        response.put("descriptionBouquet", bouquet.get().getDescriptionBouquet());
        response.put("price", bouquet.get().getPrice());
        // Добавьте photo если нужно
        if (bouquet.get().getPhoto() != null) {
            response.put("photo", bouquet.get().getPhoto());
        }
        return ResponseEntity.ok(response);
    }
    return ResponseEntity.notFound().build();
}

    @GetMapping("/bouquets/add")
    public String showAddBouquetForm(Model model) {
        model.addAttribute("bouquetDTO", new BouquetsDTO());
        return "admin/add-bouquet";
    }

@PostMapping("/bouquets/add")
public String addBouquet(@ModelAttribute BouquetsDTO bouquetDTO,
                         @RequestParam("photoFile") MultipartFile photoFile,
                         RedirectAttributes redirectAttributes) throws IOException {
    try {
        if (!photoFile.isEmpty()) {

            bouquetDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
        }
        bouquetService.createBouquet(bouquetDTO);
        redirectAttributes.addFlashAttribute("success", "Букет успешно создан");
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Ошибка создания: " + e.getMessage());
    }
    return "redirect:/admin/bouquets";
}

    @GetMapping("/bouquets/edit/{id}")
    public String showEditBouquetForm(@PathVariable Long id, Model model) {
        Optional<BouquetsDTO> bouquet = bouquetService.getBouquetDTOById(id);
        if (bouquet.isPresent()) {
            model.addAttribute("bouquetDTO", bouquet.get());
            return "admin/edit-bouquet";
        }
        return "redirect:/admin/bouquets";
    }

@PostMapping("/bouquets/edit/{id}")
public String updateBouquet(@PathVariable Long id,
                            @ModelAttribute BouquetsDTO bouquetDTO,
                            @RequestParam("photoFile") MultipartFile photoFile,
                            RedirectAttributes redirectAttributes) throws IOException {
    try {
        if (!photoFile.isEmpty()) {

            bouquetDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
        }
        bouquetService.updateBouquet(id, bouquetDTO);
        redirectAttributes.addFlashAttribute("success", "Букет успешно обновлен");
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Ошибка обновления: " + e.getMessage());
    }
    return "redirect:/admin/bouquets";
}
    @PostMapping("/bouquets/delete/{id}")
    public String deleteBouquet(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bouquetService.deleteBouquet(id);
            redirectAttributes.addFlashAttribute("success", "Букет успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка удаления: " + e.getMessage());
        }
        return "redirect:/admin/bouquets";
    }

@GetMapping("/flowers")
public String flowerManagement(Model model) {
    try {
        List<FlowersDTO> flowers = flowersService.getAllFlowersDTO();
        System.out.println("=== LOADED FLOWERS: " + flowers.size() + " ===");
        model.addAttribute("flowers", flowers);
        return "admin/flowers";
    } catch (Exception e) {
        System.out.println("=== ERROR IN FLOWER MANAGEMENT: " + e.getMessage() + " ===");
        e.printStackTrace();
        model.addAttribute("flowers", Collections.emptyList());
        model.addAttribute("error", "Ошибка загрузки данных: " + e.getMessage());

        return "admin/flowers";
    }
}
    @GetMapping("/flowers/add")
    public String showAddFlowerForm(Model model) {
        model.addAttribute("flowerDTO", new FlowersDTO());
        return "admin/add-flower";
    }

    @PostMapping("/flowers/add")
    public String addFlower(@ModelAttribute FlowersDTO flowerDTO,
                            @RequestParam("photoFile") MultipartFile photoFile,
                            RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== ADDING NEW FLOWER ===");
            System.out.println("Name: " + flowerDTO.getFlower());
            System.out.println("Description: " + flowerDTO.getDescription());
            System.out.println("Price: " + flowerDTO.getPrice());
            System.out.println("Photo file: " + (photoFile != null && !photoFile.isEmpty()));

            // Обработка фото
            if (photoFile != null && !photoFile.isEmpty()) {
                if (photoFile.getSize() > 5 * 1024 * 1024) { // 5MB limit
                    redirectAttributes.addFlashAttribute("error", "Файл слишком большой (максимум 5MB)");
                    return "redirect:/admin/flowers";
                }

                String contentType = photoFile.getContentType();
                if (contentType != null &&
                        (contentType.equals("image/jpeg") ||
                                contentType.equals("image/png") ||
                                contentType.equals("image/gif"))) {
                    flowerDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
                } else {
                    redirectAttributes.addFlashAttribute("error", "Неверный формат файла. Разрешены только JPG, PNG, GIF");
                    return "redirect:/admin/flowers";
                }
            }

            flowersService.createFlower(flowerDTO);
            redirectAttributes.addFlashAttribute("success", "Цветок успешно добавлен");

        } catch (IOException e) {
            System.out.println("=== ERROR PROCESSING PHOTO: " + e.getMessage() + " ===");
            redirectAttributes.addFlashAttribute("error", "Ошибка обработки фото: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("=== ERROR ADDING FLOWER: " + e.getMessage() + " ===");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Ошибка добавления: " + e.getMessage());
        }
        return "redirect:/admin/flowers";
    }

    @PostMapping("/flowers/delete/{id}")
    public String deleteFlower(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== DELETING FLOWER ID: " + id + " ===");

            Optional<FlowersDTO> flower = flowersService.getFlowerDTOById(id);
            if (flower.isPresent()) {
                flowersService.deleteFlower(id);
                redirectAttributes.addFlashAttribute("success", "Цветок успешно удален");
            } else {
                redirectAttributes.addFlashAttribute("error", "Цветок не найден");
            }

        } catch (Exception e) {
            System.out.println("=== ERROR DELETING FLOWER: " + e.getMessage() + " ===");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Ошибка удаления: " + e.getMessage());
        }
        return "redirect:/admin/flowers";
    }

    @GetMapping("/flowers/edit/{id}")
    public String showEditFlowerForm(@PathVariable Long id, Model model) {
        try {
            Optional<FlowersDTO> flowerOptional = flowersService.getFlowerDTOById(id);
            if (flowerOptional.isPresent()) {
                model.addAttribute("flowerDTO", flowerOptional.get());
                return "admin/edit-flower";
            } else {
                model.addAttribute("error", "Цветок не найден");
                return "redirect:/admin/flowers";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки: " + e.getMessage());
            return "redirect:/admin/flowers";
        }
    }

    @PostMapping("/flowers/edit/{id}")
    public String updateFlower(@PathVariable Long id,
                               @ModelAttribute FlowersDTO flowerDTO,
                               @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                               RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== UPDATING FLOWER ID: " + id + " ===");
            System.out.println("Name: " + flowerDTO.getFlower());
            System.out.println("Description: " + flowerDTO.getDescription());
            System.out.println("Price: " + flowerDTO.getPrice());

            Optional<FlowersDTO> existingFlower = flowersService.getFlowerDTOById(id);

            if (existingFlower.isPresent()) {
                if (photoFile == null || photoFile.isEmpty()) {
                    flowerDTO.setPhoto(existingFlower.get().getPhoto());
                    System.out.println("Keeping existing photo");
                } else {
                    if (photoFile.getSize() > 5 * 1024 * 1024) {
                        redirectAttributes.addFlashAttribute("error", "Файл слишком большой (максимум 5MB)");
                        return "redirect:/admin/flowers/edit/" + id;
                    }

                    String contentType = photoFile.getContentType();
                    if (contentType != null &&
                            (contentType.equals("image/jpeg") ||
                                    contentType.equals("image/png") ||
                                    contentType.equals("image/gif"))) {
                        flowerDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
                        System.out.println("Updating photo");
                    } else {
                        redirectAttributes.addFlashAttribute("error", "Неверный формат файла. Разрешены только JPG, PNG, GIF");
                        return "redirect:/admin/flowers/edit/" + id;
                    }
                }

                flowersService.updateFlower(id, flowerDTO);
                redirectAttributes.addFlashAttribute("success", "Цветок успешно обновлен");
                return "redirect:/admin/flowers";
            } else {
                redirectAttributes.addFlashAttribute("error", "Цветок не найден");
                return "redirect:/admin/flowers";
            }

        } catch (IOException e) {
            System.out.println("=== ERROR PROCESSING PHOTO: " + e.getMessage() + " ===");
            redirectAttributes.addFlashAttribute("error", "Ошибка обработки фото: " + e.getMessage());
            return "redirect:/admin/flowers/edit/" + id;
        } catch (Exception e) {
            System.out.println("=== ERROR UPDATING FLOWER: " + e.getMessage() + " ===");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Ошибка обновления: " + e.getMessage());
            return "redirect:/admin/flowers/edit/" + id;
        }
    }

    @GetMapping("/flowers/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getFlowerForEdit(@PathVariable Long id) {
        Optional<FlowersDTO> flower = flowersService.getFlowerDTOById(id);
        if (flower.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("id", flower.get().getId());
            response.put("flower", flower.get().getFlower());
            response.put("description", flower.get().getDescription());
            response.put("price", flower.get().getPrice());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/feed")
    public String feedManagement(Model model) {
        try {
            List<FeedsDTO> feeds = feedService.getAllFeedDTO();
            System.out.println("=== LOADED FEEDS: " + feeds.size() + " ===");

            for (FeedsDTO feed : feeds) {
                System.out.println("Feed: " + feed.getFeed() +
                        ", Price: " + feed.getPrice());
            }

            model.addAttribute("feeds", feeds);
            return "admin/feed";
        } catch (Exception e) {
            System.out.println("=== ERROR IN FEED MANAGEMENT: " + e.getMessage() + " ===");
            e.printStackTrace();
            model.addAttribute("feeds", Collections.emptyList());
            return "admin/feed";
        }
    }

    @GetMapping("/feed/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getFeedForEdit(@PathVariable Long id) {
        Optional<FeedsDTO> feedOptional = feedService.getFeedDTOById(id);
        if (feedOptional.isPresent()) {
            FeedsDTO feed = feedOptional.get();
            Map<String, Object> response = new HashMap<>();
            response.put("id", feed.getId());
            response.put("feed", feed.getFeed());
            response.put("price", feed.getPrice());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/feed/add")
    public String showAddFeedForm(Model model) {
        model.addAttribute("feedDTO", new FeedsDTO()); // Исправлено: используем DTO
        return "admin/add-feed";
    }

    @PostMapping("/feed/add")
    public String addFeed(@ModelAttribute FeedsDTO feedDTO,
                          @RequestParam("photoFile") MultipartFile photoFile,
                          RedirectAttributes redirectAttributes) throws IOException {
        try {
            if (!photoFile.isEmpty()) {
                feedDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
            }
            feedService.createFeed(feedDTO);
            redirectAttributes.addFlashAttribute("success", "Лента успешно добавлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка добавления: " + e.getMessage());
        }
        return "redirect:/admin/feed";
    }
    @GetMapping("/feed/edit/{id}")
    public String showEditFeedForm(@PathVariable Long id, Model model) {
        Optional<FeedsDTO> feedOptional = feedService.getFeedDTOById(id);
        if (feedOptional.isPresent()) {
            model.addAttribute("feedDTO", feedOptional.get());
            return "admin/edit-feed";
        }
        return "redirect:/admin/feed";
    }

    @PostMapping("/feed/edit/{id}")
    public String updateFeed(@PathVariable Long id,
                             @ModelAttribute FeedsDTO feedDTO,
                             @RequestParam("photoFile") MultipartFile photoFile,
                             RedirectAttributes redirectAttributes) throws IOException {
        try {
            if (!photoFile.isEmpty()) {
                feedDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
            }
            feedService.updateFeed(id, feedDTO);
            redirectAttributes.addFlashAttribute("success", "Лента успешно обновлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка обновления: " + e.getMessage());
        }
        return "redirect:/admin/feed";
    }

    @PostMapping("/feed/delete/{id}")
    public String deleteFeed(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            feedService.deleteFeed(id);
            redirectAttributes.addFlashAttribute("success", "Лента успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка удаления: " + e.getMessage());
        }
        return "redirect:/admin/feed";
    }

    @GetMapping("/papers")
    public String paperManagement(Model model) {
        try {
            List<PapersDTO> papers = papersService.getAllPapersDTO();
            System.out.println("=== LOADED PAPERS: " + papers.size() + " ===");

            for (PapersDTO paper : papers) {
                System.out.println("Paper: " + paper.getPaper() +
                        ", Price: " + paper.getPrice());
            }

            model.addAttribute("papers", papers);
            return "admin/papers";
        } catch (Exception e) {
            System.out.println("=== ERROR IN PAPER MANAGEMENT: " + e.getMessage() + " ===");
            e.printStackTrace();
            model.addAttribute("papers", Collections.emptyList());
            return "admin/papers";
        }
    }


    @GetMapping("/papers/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPaperForEdit(@PathVariable Long id) {
        Optional<PapersDTO> paper = papersService.getPaperDTOById(id);
        if (paper.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("id", paper.get().getId());
            response.put("paper", paper.get().getPaper());
            response.put("price", paper.get().getPrice());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/papers/add")
    public String showAddPaperForm(Model model) {
        model.addAttribute("paperDTO", new PapersDTO()); // Исправлено: используем DTO
        return "admin/add-paper";
    }

    @PostMapping("/papers/add")
    public String addPaper(@ModelAttribute PapersDTO paperDTO,
                           @RequestParam("photoFile") MultipartFile photoFile,
                           RedirectAttributes redirectAttributes) throws IOException {
        try {
            if (!photoFile.isEmpty()) {
                paperDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
            }
            papersService.createPaper(paperDTO);
            redirectAttributes.addFlashAttribute("success", "Бумага успешно добавлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка добавления: " + e.getMessage());
        }
        return "redirect:/admin/papers";
    }

    @GetMapping("/papers/edit/{id}")
    public String showEditPaperForm(@PathVariable Long id, Model model) {
        Optional<PapersDTO> paper = papersService.getPaperDTOById(id);
        if (paper.isPresent()) {
            model.addAttribute("paperDTO", paper.get()); // Исправлено: используем DTO
            return "admin/edit-paper";
        }
        return "redirect:/admin/papers";
    }

    @PostMapping("/papers/edit/{id}")
    public String updatePaper(@PathVariable Long id,
                              @ModelAttribute PapersDTO paperDTO,
                              @RequestParam("photoFile") MultipartFile photoFile,
                              RedirectAttributes redirectAttributes) throws IOException {
        try {
            if (!photoFile.isEmpty()) {
                paperDTO.setPhoto(Base64.getEncoder().encodeToString(photoFile.getBytes()));
            }
            papersService.updatePaper(id, paperDTO);
            redirectAttributes.addFlashAttribute("success", "Бумага успешно обновлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка обновления: " + e.getMessage());
        }
        return "redirect:/admin/papers";
    }

    @PostMapping("/papers/delete/{id}")
    public String deletePaper(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            papersService.deletePaper(id);
            redirectAttributes.addFlashAttribute("success", "Бумага успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка удаления: " + e.getMessage());
        }
        return "redirect:/admin/papers";
    }

@PostMapping("/users/edit/{id}")
public String updateUserRole(@PathVariable Long id,
                             @RequestParam String role,
                             RedirectAttributes redirectAttributes) {
    try {
        System.out.println("=== UPDATING USER ROLE: ID=" + id + ", Role=" + role + " ===");

        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            System.out.println("Current role: " + user.getRole());
            System.out.println("New role: " + role);

            String normalizedRole = role;
            if (!role.startsWith("ROLE_") && !role.equals("ADMIN") && !role.equals("USER")) {
                normalizedRole = "ROLE_" + role;
            }

            user.setRole(normalizedRole);
            userRepository.save(user);

            redirectAttributes.addFlashAttribute("success",
                    "Роль пользователя " + user.getUsername() + " успешно изменена на " + normalizedRole);
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден");
        }

    } catch (Exception e) {
        System.out.println("=== ERROR UPDATING USER ROLE: " + e.getMessage() + " ===");
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("error", "Ошибка обновления роли: " + e.getMessage());
    }
    return "redirect:/admin/users";
}

    @PostMapping("/flowers/edit-ajax/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateFlowerAjax(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new HashMap<>();

        try {
            Optional<FlowersDTO> existingFlower = flowersService.getFlowerDTOById(id);
            if (!existingFlower.isPresent()) {
                response.put("success", false);
                response.put("error", "Цветок не найден");
                return ResponseEntity.status(404).body(response);
            }

            FlowersDTO flowerDTO = existingFlower.get();
            flowerDTO.setFlower((String) request.get("flower"));
            flowerDTO.setDescription((String) request.get("description"));

            BigDecimal price = new BigDecimal(request.get("price").toString());
            flowerDTO.setPrice(price.doubleValue());

            flowersService.updateFlower(id, flowerDTO);

            response.put("success", true);
            response.put("message", "Цветок успешно обновлен");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/flowers/delete-ajax/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteFlowerAjax(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            flowersService.deleteFlower(id);

            response.put("success", true);
            response.put("message", "Цветок успешно удален");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/flowers/add-ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addFlowerAjax(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            FlowersDTO flowerDTO = new FlowersDTO();
            flowerDTO.setFlower((String) request.get("flower"));
            flowerDTO.setDescription((String) request.get("description"));

            BigDecimal price = new BigDecimal(request.get("price").toString());
            flowerDTO.setPrice(price.doubleValue());

            flowersService.createFlower(flowerDTO);

            response.put("success", true);
            response.put("message", "Цветок успешно добавлен");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }


    private Flowers convertToFlowerEntity(FlowersDTO dto) {
        Flowers flower = new Flowers();
        flower.setId(dto.getId());
        flower.setFlower(dto.getFlower());
        flower.setDescription(dto.getDescription());
        flower.setPrice(dto.getPrice());
        flower.setPhoto(dto.getPhoto());
        return flower;
    }

    private Feeds convertToFeedEntity(FeedsDTO dto) {
        Feeds feed = new Feeds();
        feed.setId(dto.getId());
        feed.setFeed(dto.getFeed());
        feed.setPrice(dto.getPrice());
        feed.setPhoto(dto.getPhoto());
        return feed;
    }

    private Papers convertToPaperEntity(PapersDTO dto) {
        Papers paper = new Papers();
        paper.setId(dto.getId());
        paper.setPaper(dto.getPaper());
        paper.setPrice(dto.getPrice());
        paper.setPhoto(dto.getPhoto());
        return paper;
    }

    private FlowersDTO convertToFlowerDTO(Flowers flower) {
        FlowersDTO dto = new FlowersDTO();
        dto.setId(flower.getId());
        dto.setFlower(flower.getFlower());
        dto.setDescription(flower.getDescription());
        dto.setPrice(flower.getPrice());
        dto.setPhoto(flower.getPhoto());
        return dto;
    }

    private FeedsDTO convertToFeedDTO(Feeds feed) {
        FeedsDTO dto = new FeedsDTO();
        dto.setId(feed.getId());
        dto.setFeed(feed.getFeed());
        dto.setPrice(feed.getPrice());
        dto.setPhoto(feed.getPhoto());
        return dto;
    }

    private PapersDTO convertToPaperDTO(Papers paper) {
        PapersDTO dto = new PapersDTO();
        dto.setId(paper.getId());
        dto.setPaper(paper.getPaper());
        dto.setPrice(paper.getPrice());
        dto.setPhoto(paper.getPhoto());
        return dto;
    }
}