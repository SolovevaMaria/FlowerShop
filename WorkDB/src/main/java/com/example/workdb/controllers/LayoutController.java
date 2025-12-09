package com.example.workdb.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LayoutController {


    @GetMapping("/layout/header")
    public String getHeader() {
        return "layout/header :: header";
    }


    @GetMapping("/layout/footer")
    public String getFooter() {
        return "layout/footer :: footer";
    }


    @GetMapping("/layout/navigation")
    public String getNavigation() {
        return "layout/navigation :: navigation";
    }


    @GetMapping("/layout/sidebar")
    public String getSidebar() {
        return "layout/sidebar :: sidebar";
    }


}