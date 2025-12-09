package com.example.workdb.DTOs;

public class PapersDTO {
    private Long id;
    private String paper;
    private Double price;
    private String photo;

    private String description;

    public PapersDTO() {}

    public PapersDTO(Long id, String paper, Double price, String photo, String description) {
        this.id = id;
        this.paper = paper;
        this.price = price;
        this.photo = photo;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}