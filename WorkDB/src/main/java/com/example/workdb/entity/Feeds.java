package com.example.workdb.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "feeds")
public class Feeds {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "feed",length = 1000)
    private String feed;

    @Column(name = "price",length = 50)
    private Double price;

    @Lob
    @Column(name = "photo",columnDefinition = "NVARCHAR(MAX)")
    private String photo;

    public Feeds() {
    }

    public Feeds(String feed, Double price, String photo) {
        this.feed = feed;
        this.price = price;
        this.photo = photo;
    }

    public Feeds(Long id, String feed, Double price, String photo) {
        this.id = id;
        this.feed = feed;
        this.price = price;
        this.photo = photo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFeed() {
        return feed;
    }

    public void setFeed(String feed) {
        this.feed = feed;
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