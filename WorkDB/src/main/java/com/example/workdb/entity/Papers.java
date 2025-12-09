package com.example.workdb.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "papers")
public class Papers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paper", length = 1000,columnDefinition = "text")
    private String paper;

    @Column(name = "price", length = 50,columnDefinition = "text")
    private Double price;

    @Lob
    @Column(name = "photo", columnDefinition = "NVARCHAR(MAX)")
    private String photo;


    public Papers() {}

    public Papers(String paper, Double price, String photo) {
        this.paper = paper;
        this.price = price;
        this.photo = photo;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPaper() {
        return paper;
    }

    public void setPaper(String paper) {
        this.paper = paper;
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