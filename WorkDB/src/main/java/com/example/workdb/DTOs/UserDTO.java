package com.example.workdb.DTOs;

public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String password;
    private String confirmPassword;

    private String role;

    public UserDTO() {
    }

    public UserDTO(String username,  String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;

    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    @Override
    public String toString() {
        return "UserDTO{" +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRole() { // Добавьте этот геттер
        return role;
    }

    public void setRole(String role) { // И этот сеттер
        this.role = role;
    }
}