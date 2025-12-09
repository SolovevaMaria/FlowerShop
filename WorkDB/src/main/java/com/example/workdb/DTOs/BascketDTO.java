package com.example.workdb.DTOs;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BascketDTO {
    private Long id;
    private List<BasketItemDTO> items;
    private Double totalAmount;
    private Integer totalItems;

    public BascketDTO() {
        this.items = new ArrayList<>();
        this.totalAmount = 0.0;
        this.totalItems = 0;
    }

    public BascketDTO(Long id, List<BasketItemDTO> items, Double totalAmount, Integer totalItems) {
        this.id = id;
        this.items = items != null ? items : new ArrayList<>();
        this.totalAmount = totalAmount != null ? totalAmount : 0.0;
        this.totalItems = totalItems != null ? totalItems : 0;
    }

    public BascketDTO(Long id) {
        this();
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public List<BasketItemDTO> getItems() {
        return items;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setItems(List<BasketItemDTO> items) {
        this.items = items != null ? items : new ArrayList<>();
        recalculateTotals();
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount != null ? totalAmount : 0.0;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems != null ? totalItems : 0;
    }

    public void addItem(BasketItemDTO item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.add(item);
        recalculateTotals();
    }

    public void removeItem(BasketItemDTO item) {
        if (this.items != null) {
            this.items.remove(item);
            recalculateTotals();
        }
    }

    public void removeItemById(Long itemId) {
        if (this.items != null) {
            this.items.removeIf(item -> item.getId().equals(itemId));
            recalculateTotals();
        }
    }

    public BasketItemDTO findItemById(Long itemId) {
        if (this.items == null) return null;
        return this.items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    public BasketItemDTO findItemByProduct(Long productId, String productType) {
        if (this.items == null) return null;
        return this.items.stream()
                .filter(item -> item.getProductId().equals(productId) &&
                        item.getProductType().equals(productType))
                .findFirst()
                .orElse(null);
    }

    private void recalculateTotals() {
        if (this.items == null || this.items.isEmpty()) {
            this.totalAmount = 0.0;
            this.totalItems = 0;
            return;
        }

        this.totalAmount = this.items.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        this.totalItems = this.items.stream()
                .mapToInt(BasketItemDTO::getQuantity)
                .sum();
    }

    public boolean isEmpty() {
        return this.items == null || this.items.isEmpty();
    }

    public void clear() {
        if (this.items != null) {
            this.items.clear();
        }
        this.totalAmount = 0.0;
        this.totalItems = 0;
    }

    @Override
    public String toString() {
        return "BascketDTO{" +
                "id=" + id +
                ", items=" + (items != null ? items.size() : 0) +
                ", totalAmount=" + totalAmount +
                ", totalItems=" + totalItems +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BascketDTO that = (BascketDTO) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
