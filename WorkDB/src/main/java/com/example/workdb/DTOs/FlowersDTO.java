package com.example.workdb.DTOs;

public class FlowersDTO {
    private Long id; // ДОБАВЛЕНО: поле id
    private String flower;
    private String description;
    private Double price;
    private String photo;

    public FlowersDTO() {
    }

    public FlowersDTO(Long id, String flower, String description, Double price, String photo) {
        this.id = id;
        this.flower = flower;
        this.description = description;
        this.price = price;
        this.photo = photo;
    }

    public FlowersDTO(String flower, String description, Double price, String photo) {
        this(null, flower, description, price, photo);
    }

    public Long getId() { return id; }
    public void setId(Long id) {
        this.id = id;
    }

    public String getFlower() { return flower; }
    public void setFlower(String flower) {
        this.flower = flower;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() { return price; }
    public void setPrice(Double price) {
        this.price = price;
    }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) {
        this.photo = photo;
    }

}