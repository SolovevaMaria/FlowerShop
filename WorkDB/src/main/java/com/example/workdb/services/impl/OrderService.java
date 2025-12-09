package com.example.workdb.services.impl;

import com.example.workdb.DTOs.BasketItemDTO;
import com.example.workdb.DTOs.OrderDTO;
import com.example.workdb.entity.Order;
import com.example.workdb.entity.OrderItem;
import com.example.workdb.entity.User;
import com.example.workdb.repository.OrderRepository;
import com.example.workdb.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BasketService basketService;

    public OrderDTO createOrder(OrderDTO orderDTO) {
        logger.info("Creating order for customer: {}", orderDTO.getCustomerName());
        logger.info("Customer phone: {}", orderDTO.getCustomerPhone());
        logger.info("Customer email: {}", orderDTO.getCustomerEmail());
        logger.info("Delivery address: {}", orderDTO.getDeliveryAddress());
        logger.info("Payment method: {}", orderDTO.getPaymentMethod());
        logger.info("Order items count: {}",
                orderDTO.getItems() != null ? orderDTO.getItems().size() : 0);

        if (orderDTO.getItems() != null) {
            for (int i = 0; i < orderDTO.getItems().size(); i++) {
                BasketItemDTO item = orderDTO.getItems().get(i);
                logger.info("Item {}: {} x {} (ID: {}, Type: {})",
                        i + 1,
                        item.getProductName(),
                        item.getQuantity(),
                        item.getProductId(),
                        item.getProductType());
            }
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Creating order for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("User not found: {}", username);
                    return new RuntimeException("Пользователь не найден");
                });

        Order order = new Order();
        order.setUser(user);
        order.setCustomerName(orderDTO.getCustomerName());
        order.setCustomerPhone(orderDTO.getCustomerPhone());
        order.setCustomerEmail(orderDTO.getCustomerEmail());
        order.setDeliveryAddress(orderDTO.getDeliveryAddress());
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        order.setStatus("NEW");

        if (orderDTO.getItems() != null && !orderDTO.getItems().isEmpty()) {
            for (BasketItemDTO itemDTO : orderDTO.getItems()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setProductType(itemDTO.getProductType());
                orderItem.setProductId(itemDTO.getProductId());
                orderItem.setProductName(itemDTO.getProductName());
                orderItem.setPrice(itemDTO.getPrice());
                orderItem.setQuantity(itemDTO.getQuantity());

                order.addItem(orderItem);
            }
        }

        order.calculateTotalAmount();
        logger.info("Order total amount calculated: {}", order.getTotalAmount());

        Order savedOrder = orderRepository.save(order);
        logger.info("Order saved with ID: {}", savedOrder.getId());

        try {
            basketService.clearBasket();
            logger.info("Basket cleared after order creation");
        } catch (Exception e) {
            logger.warn("Failed to clear basket: {}", e.getMessage());
        }

        return convertToDTO(savedOrder);
    }

    public Optional<OrderDTO> getOrderById(Long id) {
        logger.info("Fetching order by ID: {}", id);
        return orderRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<OrderDTO> getUserOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        List<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user);
        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public void updateOrderStatus(Long orderId, String status) {
        logger.info("Updating order {} status to: {}", orderId, status);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));

        if (!isValidStatus(status)) {
            throw new RuntimeException("Неверный статус заказа: " + status);
        }

        order.setStatus(status);
        orderRepository.save(order);
        logger.info("Order {} status updated to: {}", orderId, status);
    }

    public OrderDTO cancelOrder(Long orderId) {
        logger.info("Cancelling order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));

        if (!"NEW".equals(order.getStatus())) {
            throw new RuntimeException("Можно отменять только новые заказы");
        }

        order.setStatus("CANCELLED");
        Order cancelledOrder = orderRepository.save(order);
        logger.info("Order {} cancelled successfully", orderId);

        return convertToDTO(cancelledOrder);
    }

    public void deleteOrder(Long id) {
        logger.info("Deleting order: {}", id);

        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Заказ не найден");
        }
        orderRepository.deleteById(id);
        logger.info("Order {} deleted", id);
    }

    public List<OrderDTO> getOrdersByStatus(String status) {
        logger.info("Fetching orders by status: {}", status);

        if (!isValidStatus(status)) {
            throw new RuntimeException("Неверный статус заказа: " + status);
        }

        List<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(status);
        logger.info("Found {} orders with status: {}", orders.size(), status);

        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public OrderStatistics getOrderStatistics() {
        logger.info("Fetching order statistics");

        List<Order> allOrders = orderRepository.findAll();

        OrderStatistics stats = new OrderStatistics();
        stats.setTotalOrders(allOrders.size());
        stats.setNewOrders(allOrders.stream().filter(o -> "NEW".equals(o.getStatus())).count());
        stats.setCompletedOrders(allOrders.stream().filter(o -> "COMPLETED".equals(o.getStatus())).count());
        stats.setTotalRevenue(allOrders.stream()
                .filter(o -> "COMPLETED".equals(o.getStatus()))
                .mapToDouble(Order::getTotalAmount)
                .sum());

        logger.info("Order statistics: total={}, new={}, completed={}, revenue={}",
                stats.getTotalOrders(), stats.getNewOrders(), stats.getCompletedOrders(), stats.getTotalRevenue());

        return stats;
    }

    private boolean isValidStatus(String status) {
        return List.of("NEW", "PROCESSING", "COMPLETED", "CANCELLED").contains(status);
    }

    private OrderDTO convertToDTO(Order order) {
        logger.debug("Converting Order to DTO, order ID: {}", order.getId());

        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerPhone(order.getCustomerPhone());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setTotalAmount(order.getTotalAmount());

        if (order.getItems() != null) {
            List<BasketItemDTO> itemDTOs = order.getItems().stream()
                    .map(item -> {
                        BasketItemDTO itemDTO = new BasketItemDTO();
                        itemDTO.setProductType(item.getProductType());
                        itemDTO.setProductId(item.getProductId());
                        itemDTO.setProductName(item.getProductName());
                        itemDTO.setPrice(item.getPrice());
                        itemDTO.setQuantity(item.getQuantity());
                        return itemDTO;
                    })
                    .collect(Collectors.toList());
            dto.setItems(itemDTOs);
            logger.debug("Converted {} items to DTO", itemDTOs.size());
        }

        return dto;
    }

    public static class OrderStatistics {
        private int totalOrders;
        private long newOrders;
        private long completedOrders;
        private double totalRevenue;

        public int getTotalOrders() { return totalOrders; }
        public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

        public long getNewOrders() { return newOrders; }
        public void setNewOrders(long newOrders) { this.newOrders = newOrders; }

        public long getCompletedOrders() { return completedOrders; }
        public void setCompletedOrders(long completedOrders) { this.completedOrders = completedOrders; }

        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
    }
}