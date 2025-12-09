package com.example.workdb.DTOs;

import java.util.Objects;

public class BasketItemDTO {
    private Long id;
    private String productType;
    private Long productId;
    private String productName;
    private Double price;
    private Integer quantity;
    private String photoUrl;

    public BasketItemDTO() {
        this.quantity = 1;
    }

    public BasketItemDTO(Long id, String productType, Long productId, String productName,
                         Double price, Integer quantity, String photoUrl) {
        this.id = id;
        this.productType = productType;
        this.productId = productId;
        this.productName = productName;
        this.price = price != null ? price : 0.0;
        this.quantity = quantity != null ? quantity : 1;
        this.photoUrl = photoUrl;
    }

    public BasketItemDTO(String productType, Long productId, String productName,
                         Double price, Integer quantity, String photoUrl) {
        this(null, productType, productId, productName, price, quantity, photoUrl);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price != null ? price : 0.0; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity != null ? quantity : 1; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public Double getTotalPrice() {
        return this.price * this.quantity;
    }

    public void increaseQuantity() { this.quantity++; }

    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
        }
    }

    @Override
    public String toString() {
        return "BasketItemDTO{" + "id=" + id + ", productType='" + productType + '\'' +
                ", productId=" + productId + ", productName='" + productName + '\'' +
                ", price=" + price + ", quantity=" + quantity + ", photoUrl='" + photoUrl + '\'' + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BasketItemDTO that = (BasketItemDTO) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}