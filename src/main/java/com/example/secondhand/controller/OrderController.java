package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.OrderMapper;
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
public class OrderController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderService orderService;

    @PostMapping("/createOrder")
    public String createOrder(@RequestParam("shangPH") Long shangPH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";

        String result = orderService.createOrder(shangPH, buyer);
        if (!"success".equals(result)) {
            // 如果有错，可以重定向带个错误信息，这里简单处理返回首页
            return "redirect:/index"; 
        }
        return "redirect:/myOrders";
    }

    @GetMapping("/myOrders")
    public String myOrders(HttpSession session, Model model) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";

        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("GouMXH", buyer.getXueH()).orderByDesc("ChuangJSJ");
        List<Order> orders = orderMapper.selectList(query);
        model.addAttribute("orders", orders);
        return "myOrders";
    }

    @PostMapping("/payOrder")
    public String payOrder(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer != null) {
            orderService.payOrder(dingDH, buyer.getXueH());
        }
        return "redirect:/myOrders";
    }

    @PostMapping("/confirmReceive")
    public String confirmReceive(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer != null) {
            orderService.confirmReceive(dingDH, buyer.getXueH());
        }
        return "redirect:/myOrders";
    }
}