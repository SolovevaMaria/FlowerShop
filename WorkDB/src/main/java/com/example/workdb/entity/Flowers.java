package com.example.workdb.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Flowers")
public class Flowers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "flower",length = 1000)
    private String flower;

    @Column(name = "description",length = 4000)
    private String description;

    @Column(name = "price",length = 50)
    private Double price;

    @Lob
    @Column(name = "photo",columnDefinition = "NVARCHAR(MAX)")
    private String photo;

    public Flowers() {
    }

    public Flowers(String flower, String description, Double price, String photo) {
        this.flower = flower;
        this.description = description;
        this.price = price;
        this.photo = photo;
    }

    public Flowers(Long id, String flower, String description, Double price, String photo) {
        this.id = id;
        this.flower = flower;
        this.description = description;
        this.price = price;
        this.photo = photo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFlower() {
        return flower;
    }

    public void setFlower(String flower) {
        this.flower = flower;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }
}
