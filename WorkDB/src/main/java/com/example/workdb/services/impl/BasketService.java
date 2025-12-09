package com.example.workdb.services.impl;

import com.example.workdb.DTOs.BascketDTO;
import com.example.workdb.DTOs.BasketItemDTO;
import com.example.workdb.entity.Bascket;
import com.example.workdb.entity.BasketItem;
import com.example.workdb.entity.User;
import com.example.workdb.repository.BasketItemRepository;
import com.example.workdb.repository.BasketRepository;
import com.example.workdb.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BasketService {

    @Autowired
    private BasketRepository basketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BasketItemRepository basketItemRepository;

    @Transactional
    public void addToBasket(BasketItemDTO itemDTO) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new RuntimeException("Пользователь не аутентифицирован");
            }

            String username = authentication.getName();
            System.out.println("Adding to basket for user: " + username);
            System.out.println("Item DTO: " + itemDTO);

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден: " + username));

            Bascket basket = basketRepository.findByUser(user)
                    .orElseGet(() -> {
                        System.out.println("Creating new basket for user: " + username);
                        Bascket newBasket = new Bascket(user);
                        Bascket savedBasket = basketRepository.save(newBasket);
                        user.setBasket(savedBasket);
                        userRepository.save(user); // Сохраняем пользователя с корзиной
                        return savedBasket;
                    });

            System.out.println("Found basket with ID: " + basket.getId());

            Optional<BasketItem> existingItem = basket.getItems().stream()
                    .filter(item -> {
                        boolean sameType = item.getProductType() != null &&
                                item.getProductType().equals(itemDTO.getProductType());
                        boolean sameId = item.getProductId() != null &&
                                itemDTO.getProductId() != null &&
                                item.getProductId().equals(itemDTO.getProductId());
                        return sameType && sameId;
                    })
                    .findFirst();

            if (existingItem.isPresent()) {
                BasketItem item = existingItem.get();
                item.setQuantity(item.getQuantity() + itemDTO.getQuantity());
                System.out.println("Updated quantity for existing item: " + item.getProductName());
                basketItemRepository.save(item);
            } else {
                BasketItem basketItem = new BasketItem();
                basketItem.setBasket(basket);
                basketItem.setProductType(itemDTO.getProductType());
                basketItem.setProductId(itemDTO.getProductId());
                basketItem.setProductName(itemDTO.getProductName());
                basketItem.setPrice(itemDTO.getPrice());
                basketItem.setQuantity(itemDTO.getQuantity());

                if (itemDTO.getPhotoUrl() != null && !itemDTO.getPhotoUrl().isEmpty()) {
                    basketItem.setPhotoUrl(itemDTO.getPhotoUrl());
                } else {
                    basketItem.setPhotoUrl("/images/placeholder.jpg");
                }

                BasketItem savedItem = basketItemRepository.save(basketItem);
                basket.getItems().add(savedItem);
                System.out.println("Added new item: " + savedItem.getProductName());
            }

            basket.recalculateTotalAmount();
            basketRepository.save(basket);

            System.out.println("Basket updated successfully. Total items: " + basket.getItems().size());

        } catch (Exception e) {
            System.err.println("Error in addToBasket: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка при добавлении в корзину: " + e.getMessage());
        }
    }

    @Transactional
    public BascketDTO getCurrentBasket() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return new BascketDTO();
            }

            String username = authentication.getName();
            System.out.println("Getting basket for user: " + username);

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            Bascket basket = basketRepository.findByUser(user)
                    .orElseGet(() -> {
                        System.out.println("Creating empty basket for user: " + username);
                        Bascket newBasket = new Bascket(user);
                        Bascket savedBasket = basketRepository.save(newBasket);
                        user.setBasket(savedBasket);
                        userRepository.save(user);
                        return savedBasket;
                    });

            if (basket.getItems() != null) {
                System.out.println("Basket has " + basket.getItems().size() + " items");
            }

            return convertToDTO(basket);
        } catch (Exception e) {
            System.err.println("Error in getCurrentBasket: " + e.getMessage());
            e.printStackTrace();
            return new BascketDTO();
        }
    }

    @Transactional
    public void clearBasket() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new RuntimeException("Пользователь не аутентифицирован");
            }

            String username = authentication.getName();
            System.out.println("Clearing basket for user: " + username);

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            Bascket basket = basketRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Корзина не найдена"));

            basketItemRepository.deleteByBasketId(basket.getId());
            basket.getItems().clear();
            basket.setTotalAmount(0.0);
            basketRepository.save(basket);

            System.out.println("Basket cleared successfully");
        } catch (Exception e) {
            System.err.println("Error in clearBasket: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка очистки корзины: " + e.getMessage());
        }
    }

    private BascketDTO convertToDTO(Bascket basket) {
        try {
            BascketDTO dto = new BascketDTO();
            dto.setId(basket.getId());

            List<BasketItem> items = basket.getItems();
            if (items != null && !items.isEmpty()) {
                List<BasketItemDTO> itemDTOs = items.stream()
                        .map(this::convertItemToDTO)
                        .collect(Collectors.toList());
                dto.setItems(itemDTOs);
            }

            dto.setTotalAmount(basket.getTotalAmount() != null ? basket.getTotalAmount() : 0.0);
            dto.setTotalItems(basket.getTotalItemsCount() != null ? basket.getTotalItemsCount() : 0);

            System.out.println("Converted basket to DTO with " +
                    (dto.getItems() != null ? dto.getItems().size() : 0) + " items");

            return dto;
        } catch (Exception e) {
            System.err.println("Error converting basket to DTO: " + e.getMessage());
            BascketDTO dto = new BascketDTO();
            dto.setTotalAmount(0.0);
            dto.setTotalItems(0);
            return dto;
        }
    }

    private BasketItemDTO convertItemToDTO(BasketItem item) {
        try {
            BasketItemDTO dto = new BasketItemDTO();
            dto.setId(item.getId());
            dto.setProductType(item.getProductType());
            dto.setProductId(item.getProductId());
            dto.setProductName(item.getProductName());
            dto.setPrice(item.getPrice());
            dto.setQuantity(item.getQuantity());
            dto.setPhotoUrl(item.getPhotoUrl());
            return dto;
        } catch (Exception e) {
            System.err.println("Error converting item to DTO: " + e.getMessage());
            throw new RuntimeException("Ошибка преобразования элемента корзины");
        }
    }

    @Transactional
    public void syncBasket(List<BasketItemDTO> localItems) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new RuntimeException("Пользователь не аутентифицирован");
            }

            String username = authentication.getName();
            System.out.println("Syncing basket for user: " + username);

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            Bascket basket = basketRepository.findByUser(user)
                    .orElseGet(() -> {
                        Bascket newBasket = new Bascket(user);
                        Bascket savedBasket = basketRepository.save(newBasket);
                        user.setBasket(savedBasket);
                        userRepository.save(user);
                        return savedBasket;
                    });

            basketItemRepository.deleteByBasketId(basket.getId());
            basket.getItems().clear();

            if (localItems != null && !localItems.isEmpty()) {
                for (BasketItemDTO itemDTO : localItems) {
                    BasketItem basketItem = new BasketItem();
                    basketItem.setBasket(basket);
                    basketItem.setProductType(itemDTO.getProductType());
                    basketItem.setProductId(itemDTO.getProductId());
                    basketItem.setProductName(itemDTO.getProductName());
                    basketItem.setPrice(itemDTO.getPrice());
                    basketItem.setQuantity(itemDTO.getQuantity());

                    if (itemDTO.getPhotoUrl() != null && !itemDTO.getPhotoUrl().isEmpty()) {
                        basketItem.setPhotoUrl(itemDTO.getPhotoUrl());
                    } else {
                        basketItem.setPhotoUrl("/images/placeholder.jpg");
                    }

                    basket.getItems().add(basketItem);
                }
            }

            basket.recalculateTotalAmount();
            basketRepository.save(basket);

            System.out.println("Basket synced successfully");
        } catch (Exception e) {
            System.err.println("Error in syncBasket: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка синхронизации корзины: " + e.getMessage());
        }
    }
}