package com.example.workdb.controllers;

import com.example.workdb.DTOs.UserDTO;
import com.example.workdb.services.impl.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;


@GetMapping("/login")
public String login(@RequestParam(value = "error", required = false) String error,
                    @RequestParam(value = "logout", required = false) String logout,
                    Model model) {
    if (error != null) {
        model.addAttribute("error", "Неверное имя пользователя или пароль");
    }
    if (logout != null) {
        model.addAttribute("message", "Вы успешно вышли из системы");
    }
    return "auth/login";
}

    @GetMapping("/registration")
    public String registration() {
        return "auth/registration";
    }

@GetMapping("/profile")
public String userProfile(Authentication authentication, Model model) {
    if (authentication != null && authentication.isAuthenticated()) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("username", authentication.getName());
        model.addAttribute("authorities", authentication.getAuthorities());

        return "auth/user-profile";
    }
    return "redirect:/auth/login";
}

    @PostMapping("/login-process")
    public String processLogin() {
        return "redirect:/";
    }

    @PostMapping("/registration")
    public String register(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String confirmPassword,
            Model model) {

        try {
            System.out.println("=== REGISTRATION DEBUG ===");
            System.out.println("Username: " + username);
            System.out.println("Email: " + email);
            System.out.println("Password: " + password);
            System.out.println("ConfirmPassword: " + confirmPassword);

            if (username == null || username.trim().isEmpty() ||
                    email == null || email.trim().isEmpty() ||
                    password == null || password.trim().isEmpty() ||
                    confirmPassword == null || confirmPassword.trim().isEmpty()) {
                model.addAttribute("error", "Все поля обязательны для заполнения");
                return "auth/registration";
            }
            if (!password.equals(confirmPassword)) {
                model.addAttribute("error", "Пароли не совпадают");
                System.out.println("=== PASSWORDS DO NOT MATCH ===");
                return "auth/registration";
            }

            UserDTO userDTO = new UserDTO();
            userDTO.setUsername(username);
            userDTO.setEmail(email);
            userDTO.setPassword(password);
            userDTO.setConfirmPassword(confirmPassword);

            userService.register(userDTO);
            System.out.println("=== REGISTRATION SUCCESS ===");
            return "redirect:/auth/login?success";
        } catch (Exception e) {
            System.out.println("=== REGISTRATION ERROR: " + e.getMessage() + " ===");
            model.addAttribute("error", e.getMessage());
            return "auth/registration";
        }
    }

    @GetMapping("/check-role")
    public String checkRoleAfterLogin(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                return "redirect:/admin";
            } else {
                return "redirect:/auth/profile";
            }
        }
        return "redirect:/auth/login";
    }


}


