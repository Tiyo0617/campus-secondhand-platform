package com.example.secondhand.controller;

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

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderMapper orderMapper;

    @GetMapping("/admin")
    public String adminIndex(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        
        // 必修3：严格角色校验（根据设计文档，2 是管理员，1 是小法官）
        if (!"2".equals(user.getJueS())) {
            return "redirect:/index";
        }

        // 建议4：统计三个数字
        model.addAttribute("userCount", userMapper.selectCount(null));
        model.addAttribute("productCount", productMapper.selectCount(null));
        model.addAttribute("orderCount", orderMapper.selectCount(null));

        return "admin";
    }
}