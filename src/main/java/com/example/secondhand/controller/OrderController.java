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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderService orderService;

    @PostMapping("/createOrder")
    public String createOrder(@RequestParam("shangPH") Long shangPH, HttpSession session, RedirectAttributes redirectAttributes) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";
        String result = orderService.createOrder(shangPH, buyer);
        if (!"success".equals(result)) {
            redirectAttributes.addFlashAttribute("errorMsg", result);
            return "redirect:/index"; 
        }
        return "redirect:/myOrders";
    }

    // 修改这里：增加 status 参数进行筛选
    @GetMapping("/myOrders")
    public String myOrders(HttpSession session, Model model, 
                           @RequestParam(value = "status", required = false) String status) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";

        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("GouMXH", buyer.getXueH());
        if (status != null && !status.trim().isEmpty()) {
            query.eq("DingDT", status); 
        }
        query.orderByDesc("ChuangJSJ");
        List<Order> orders = orderMapper.selectList(query);
        
        model.addAttribute("orders", orders);
        model.addAttribute("currentStatus", status);
        return "myOrders";
    }

    @PostMapping("/payOrder")
    public String payOrder(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer != null) orderService.payOrder(dingDH, buyer.getXueH());
        return "redirect:/myOrders";
    }

    @PostMapping("/cancelOrder")
    public String cancelOrder(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer != null) orderService.cancelOrder(dingDH, buyer.getXueH());
        return "redirect:/myOrders";
    }

    @PostMapping("/confirmReceive")
    public String confirmReceive(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer != null) orderService.confirmReceive(dingDH, buyer.getXueH());
        return "redirect:/myOrders";
    }
}