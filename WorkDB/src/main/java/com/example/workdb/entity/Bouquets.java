package com.example.workdb.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bouquets")
public class Bouquets {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "bouquet_name",length = 1000)
    private String bouquetName;

    @Column(name = "description_bouquet",length = 4000)
    private String descriptionBouquet;

    @Column(name = "price",length = 50)
    private Double price;

    @Lob
    @Column(name = "photo",columnDefinition = "NVARCHAR(MAX)")
    private String photo;

    public Bouquets() {

    }
    @Override
    public String toString() {
        return "Bouquets{" +
                "id=" + id +
                ", bouquetName='" + bouquetName + '\'' +
                ", descriptionBouquet='" + descriptionBouquet + '\'' +
                ", price=" + price +
                ", photo=" + (photo != null ? "Base64(" + photo.length() + " chars)" : "null") +
                '}';
    }
    @PostLoad
    public void afterLoad() {
        System.out.println("=== ENTITY POSTLOAD DEBUG ===");
        System.out.println("ID: " + this.id);
        System.out.println("bouquetName field value: '" + this.bouquetName + "'");
        System.out.println("descriptionBouquet field value: '" + this.descriptionBouquet + "'");
        System.out.println("price field value: " + this.price);
    }

    public Bouquets(String bouquetName, String descriptionBouquet, Double price, String photo) {
        this.bouquetName = bouquetName;
        this.descriptionBouquet = descriptionBouquet;
        this.price = price;
        this.photo = photo;
    }

    public Bouquets(Long id, String bouquetName, String descriptionBouquet, Double price, String photo) {
        this.id = id;
        this.bouquetName = bouquetName;
        this.descriptionBouquet = descriptionBouquet;
        this.price = price;
        this.photo = photo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBouquetName() {
        return bouquetName;
    }

    public void setBouquetName(String bouquetName) {
        this.bouquetName = bouquetName;
    }

    public String getDescriptionBouquet() {
        return descriptionBouquet;
    }

    public void setDescriptionBouquet(String descriptionBouquet) {
        this.descriptionBouquet = descriptionBouquet;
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