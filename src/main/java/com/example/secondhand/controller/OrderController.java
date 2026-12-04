package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    // 1. 生成订单
    @PostMapping("/createOrder")
    public String createOrder(@RequestParam("shangPH") Long shangPH, 
                              @RequestParam("xiaoSXH") String xiaoSXH,
                              HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";
        if (buyer.getXueH().equals(xiaoSXH)) {
            return "redirect:/index"; // 不能买自己的东西
        }

        Product product = productMapper.selectById(shangPH);
        if (product == null) return "redirect:/index";

        // 生成订单号：DD + 时间戳
        String dingDH = "DD" + System.currentTimeMillis();

        Order order = new Order();
        order.setDingDH(dingDH);
        order.setShangPH(shangPH);
        order.setGouMXH(buyer.getXueH());
        order.setXiaoSXH(xiaoSXH);
        order.setJiaoYFS(product.getJiaoYFS());
        order.setChengJJ(product.getShouJ());
        order.setDingDT("0"); // 0：待付款
        order.setChuangJSJ(new Date());

        orderMapper.insert(order);

        // 更新商品状态为已成交 (3)
        product.setShangPT("3");
        productMapper.updateById(product);

        return "redirect:/myOrders";
    }

    // 2. 订单列表与确认收货
    @GetMapping("/myOrders")
    public String myOrders(HttpSession session, Model model) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";

        // 只查我买的订单
        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("GouMXH", buyer.getXueH()).orderByDesc("ChuangJSJ");
        List<Order> orders = orderMapper.selectList(query);
        
        model.addAttribute("orders", orders);
        return "myOrders";
    }

    // 3. 确认收货（流转到已完成）
    @PostMapping("/confirmReceive")
    public String confirmReceive(@RequestParam("dingDH") String dingDH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null) {
            order.setDingDT("3"); // 3：已完成
            orderMapper.updateById(order);
        }
        return "redirect:/myOrders";
    }

    // 4. 模拟支付
    @PostMapping("/payOrder")
    public String payOrder(@RequestParam("dingDH") String dingDH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null) {
            order.setDingDT("1"); // 1代表已付款，待发货
            orderMapper.updateById(order);
        }
        return "redirect:/myOrders";
    }
}