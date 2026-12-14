package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import com.example.secondhand.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Controller
public class OrderController {

    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderService orderService;
    @Autowired private ProductMapper productMapper;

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

    @PostMapping("/exchangeApply")
    @Transactional(rollbackFor = Exception.class)
    public String exchangeApply(@RequestParam("shangPH") Long shangPH, @RequestParam("huanRSH") Long huanRSH, HttpSession session) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";

        Product target = productMapper.selectById(shangPH);
        Product mine = productMapper.selectById(huanRSH);

        if (target == null || mine == null) return "redirect:/index";
        // 越权校验：不能换自己的商品；换出的商品必须是自己的
        if (target.getFaBXH().equals(buyer.getXueH())) return "redirect:/index";
        if (!mine.getFaBXH().equals(buyer.getXueH())) return "redirect:/index";
        if (!"1".equals(target.getShangPT()) || !"1".equals(mine.getShangPT())) return "redirect:/index";

        Order order = new Order();
        order.setDingDH("DD" + System.currentTimeMillis() + (int)(Math.random()*900+100));
        order.setShangPH(shangPH);
        order.setHuanRSH(huanRSH);
        order.setGouMXH(buyer.getXueH());
        order.setXiaoSXH(target.getFaBXH());
        order.setJiaoYFS("2");
        order.setChengJJ(new BigDecimal("0.00"));
        order.setDingDT("7");
        order.setChuangJSJ(new Date());
        orderMapper.insert(order);

        target.setShangPT("3"); productMapper.updateById(target);
        mine.setShangPT("3"); productMapper.updateById(mine);
        return "redirect:/myOrders";
    }

    @PostMapping("/exchangeAgree")
    @Transactional(rollbackFor = Exception.class)
    public String exchangeAgree(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User seller = (User) session.getAttribute("loginUser");
        Order order = orderMapper.selectById(dingDH);
        if (seller != null && order != null && order.getXiaoSXH().equals(seller.getXueH()) && "7".equals(order.getDingDT())) {
            order.setDingDT("3");
            order.setShouHSJ(new Date());
            orderMapper.updateById(order);
        }
        return "redirect:/mySales";
    }

    @PostMapping("/exchangeReject")
    @Transactional(rollbackFor = Exception.class)
    public String exchangeReject(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User seller = (User) session.getAttribute("loginUser");
        Order order = orderMapper.selectById(dingDH);
        if (seller != null && order != null && order.getXiaoSXH().equals(seller.getXueH()) && "7".equals(order.getDingDT())) {
            order.setDingDT("4");
            orderMapper.updateById(order);

            Product target = productMapper.selectById(order.getShangPH());
            if (target != null) { target.setShangPT("1"); productMapper.updateById(target); }
            if (order.getHuanRSH() != null) {
                Product mine = productMapper.selectById(order.getHuanRSH());
                if (mine != null) { mine.setShangPT("1"); productMapper.updateById(mine); }
            }
        }
        return "redirect:/mySales";
    }

    @GetMapping("/myOrders")
    public String myOrders(HttpSession session, Model model, @RequestParam(value = "status", required = false) String status) {
        User buyer = (User) session.getAttribute("loginUser");
        if (buyer == null) return "redirect:/";
        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("GouMXH", buyer.getXueH());
        if (status != null && !status.trim().isEmpty()) query.eq("DingDT", status);
        query.orderByDesc("ChuangJSJ");
        model.addAttribute("orders", orderMapper.selectList(query));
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