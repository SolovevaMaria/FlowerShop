package com.example.workdb.DTOs;

public class BouquetsDTO {
    private Long id;
    private String bouquetName;
    private String descriptionBouquet;
    private Double price;
    private String photo;

    public BouquetsDTO() {}

    public BouquetsDTO(Long id, String bouquetName, String descriptionBouquet, Double price, String photo) {
        this.id = id;
        this.bouquetName = bouquetName;
        this.descriptionBouquet = descriptionBouquet;
        this.price = price;
        this.photo = photo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBouquetName() { return bouquetName; }
    public void setBouquetName(String bouquetName) { this.bouquetName = bouquetName; }

    public String getDescriptionBouquet() { return descriptionBouquet; }
    public void setDescriptionBouquet(String descriptionBouquet) { this.descriptionBouquet = descriptionBouquet; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
}