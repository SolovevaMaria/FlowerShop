package com.example.workdb.DTOs;

public class FeedsDTO {
    private Long id;
    private String feed;
    private Double price;
    private String photo;

    public FeedsDTO() {
    }

    public FeedsDTO(String feed, Double price, String photo) {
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