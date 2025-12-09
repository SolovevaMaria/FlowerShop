package com.example.workdb.services.impl;

import com.example.workdb.DTOs.UserDTO;

import com.example.workdb.entity.User;
import com.example.workdb.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void register(UserDTO userDTO) {
        System.out.println("=== USER SERVICE REGISTER ===");
        System.out.println("DTO Username: " + userDTO.getUsername());
        System.out.println("DTO Email: " + userDTO.getEmail());

        if (userRepository.existsByUsername(userDTO.getUsername())) {
            System.out.println("=== USERNAME ALREADY EXISTS ===");
            throw new RuntimeException("Имя пользователя уже существует");
        }
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            System.out.println("=== EMAIL ALREADY EXISTS ===");
            throw new RuntimeException("Email уже используется");
        }

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setRole("USER");

        System.out.println("=== SAVING USER TO DATABASE ===");
        User savedUser = userRepository.save(user);
        System.out.println("=== USER SAVED WITH ID: " + savedUser.getId() + " ===");
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }


    public void makeAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole("ROLE_ADMIN");
        userRepository.save(user);
    }

    public void makeUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole("ROLE_USER");
        userRepository.save(user);
    }

public UserDTO convertToDTO(User user) {
    UserDTO userDTO = new UserDTO();
    userDTO.setId(user.getId());
    userDTO.setUsername(user.getUsername());
    userDTO.setEmail(user.getEmail());

    if (user.getRole() != null) {
        userDTO.setRole(user.getRole());
    } else {
        userDTO.setRole("ROLE_USER");
    }

    return userDTO;
}

}