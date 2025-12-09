package com.example.workdb.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "baskets")
public class Bascket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "basket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BasketItem> items = new ArrayList<>();

    private Double totalAmount = 0.0;

    public Bascket() {}

    public Bascket(User user) {
        this.user = user;
        this.totalAmount = 0.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<BasketItem> getItems() { return items; }
    public void setItems(List<BasketItem> items) {
        this.items = items;
        recalculateTotalAmount();
    }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public void addItem(BasketItem item) {
        item.setBasket(this);
        this.items.add(item);
        recalculateTotalAmount();
    }

    public void removeItem(BasketItem item) {
        this.items.remove(item);
        item.setBasket(null);
        recalculateTotalAmount();
    }

    public void clear() {
        this.items.clear();
        this.totalAmount = 0.0;
    }

public void recalculateTotalAmount() {
        this.totalAmount = items.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public Integer getTotalItemsCount() {
        return items.stream()
                .mapToInt(BasketItem::getQuantity)
                .sum();
    }
}