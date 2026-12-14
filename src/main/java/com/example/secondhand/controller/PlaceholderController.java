package com.example.secondhand.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PlaceholderController {
    @GetMapping("/messages")
    public String messages() { return "placeholder"; }
    
    @GetMapping("/report")
    public String report() { return "placeholder"; }
    
    @GetMapping("/court")
    public String court() { return "placeholder"; }
}