package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import com.example.secondhand.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {
    @Autowired private UserMapper userMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;

    private boolean isAdmin(HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        return u != null && "2".equals(u.getJueS());
    }

    @GetMapping("/admin")
    public String adminIndex(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        model.addAttribute("userCount", userMapper.selectCount(null));
        model.addAttribute("productCount", productMapper.selectCount(null));
        model.addAttribute("orderCount", orderMapper.selectCount(null));
        return "admin";
    }

    @GetMapping("/admin/users")
    public String adminUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        model.addAttribute("users", userMapper.selectList(null));
        return "admin_users";
    }

    @GetMapping("/admin/products")
    public String adminProducts(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        model.addAttribute("products", productMapper.selectList(null));
        return "admin_products";
    }

    @GetMapping("/admin/reports")
    public String adminReports(HttpSession session) {
        if (!isAdmin(session)) return "redirect:/index";
        return "admin_reports"; 
    }
}