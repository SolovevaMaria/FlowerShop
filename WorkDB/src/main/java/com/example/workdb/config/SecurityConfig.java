package com.example.workdb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/admin/flowers/add-ajax",
                                "/admin/flowers/edit-ajax/**",
                                "/admin/flowers/delete-ajax/**"
                        )
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/admin/flowers/add-ajax",
                                "/admin/flowers/edit-ajax/**",
                                "/admin/flowers/delete-ajax/**"
                        ).permitAll()

                        // ПУБЛИЧНЫЕ маршруты
                        .requestMatchers(
                                "/", "/index", "/buy-now",
                                "/bouquets", "/bouquets/**",
                                "/papers", "/papers/**",
                                "/flowers", "/flowers/**",
                                "/feed", "/feed/**",
                                "/auth/login", "/auth/registration", "/auth/profile",
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/layout/**"
                        ).permitAll()

                        // АДМИН маршруты
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")

                        // ЗАЩИЩЕННЫЕ маршруты
                        .requestMatchers("/basket/**", "/order/**").authenticated()

                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login-process")
                        .defaultSuccessUrl("/auth/check-role", true)
                        .failureUrl("/auth/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/auth/access-denied")
                )
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession()
                        .maximumSessions(1)
                );

        return http.build();
    }
}