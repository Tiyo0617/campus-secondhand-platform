package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import com.example.secondhand.mapper.UserMapper;
import com.example.secondhand.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class UserCenterController {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderService orderService; // 注入 Service

    // 1. 我的发布
    @GetMapping("/myProducts")
    public String myProducts(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        QueryWrapper<Product> query = new QueryWrapper<>();
        query.eq("FaBXH", user.getXueH()).orderByDesc("FaBSJ");
        List<Product> products = productMapper.selectList(query);
        model.addAttribute("products", products);
        return "myProducts";
    }

    // 2. 下架商品（解决越权：只能下架自己的商品）
    @PostMapping("/offShelf")
    public String offShelf(@RequestParam("shangPH") Long shangPH, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        Product product = productMapper.selectById(shangPH);
        if (product != null && product.getFaBXH().equals(user.getXueH()) && "1".equals(product.getShangPT())) {
            product.setShangPT("2"); 
            productMapper.updateById(product);
        }
        return "redirect:/myProducts";
    }

    // 3. 我卖出的
    @GetMapping("/mySales")
    public String mySales(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("XiaoSXH", user.getXueH()).orderByDesc("ChuangJSJ");
        List<Order> orders = orderMapper.selectList(query);
        model.addAttribute("orders", orders);
        return "mySales";
    }

    // 4. 卖家发货（解决越权：交由 Service 校验）
    @PostMapping("/shipOrder")
    public String shipOrder(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user != null) {
            orderService.shipOrder(dingDH, user.getXueH());
        }
        return "redirect:/mySales";
    }

    // 5. 个人资料页面
    @GetMapping("/profile")
    public String profile(HttpSession session) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        return "profile";
    }

    // 6. 更新个人资料
    @PostMapping("/updateProfile")
    public String updateProfile(User userForm, HttpSession session) {
        User currentUser = (User) session.getAttribute("loginUser");
        if (currentUser == null) return "redirect:/";

        currentUser.setNiC(userForm.getNiC());
        currentUser.setShouJH(userForm.getShouJH());
        currentUser.setYouX(userForm.getYouX());
        currentUser.setXueY(userForm.getXueY());
        currentUser.setZhuanYBJ(userForm.getZhuanYBJ());
        
        userMapper.updateById(currentUser);
        session.setAttribute("loginUser", currentUser); 
        return "redirect:/profile?success=true";
    }
}